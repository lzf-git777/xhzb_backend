package com.xhzb.nursing.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.SecurityUtils;
import com.xhzb.nursing.domain.Bed;
import com.xhzb.nursing.domain.CheckIn;
import com.xhzb.nursing.domain.CheckInConfig;
import com.xhzb.nursing.domain.Contract;
import com.xhzb.nursing.domain.Elder;
import com.xhzb.nursing.domain.HealthAssessment;
import com.xhzb.nursing.domain.dto.CheckInApplyDto;
import com.xhzb.nursing.domain.dto.CheckInConfigDto;
import com.xhzb.nursing.domain.dto.CheckInContractDto;
import com.xhzb.nursing.domain.dto.ElderFamilyDto;
import com.xhzb.nursing.domain.vo.CheckInConfigVo;
import com.xhzb.nursing.domain.vo.CheckInDetailVo;
import com.xhzb.nursing.domain.vo.CheckInElderVo;
import com.xhzb.nursing.mapper.BedMapper;
import com.xhzb.nursing.mapper.CheckInConfigMapper;
import com.xhzb.nursing.mapper.CheckInMapper;
import com.xhzb.nursing.mapper.ContractMapper;
import com.xhzb.nursing.mapper.ElderMapper;
import com.xhzb.nursing.mapper.HealthAssessmentMapper;
import com.xhzb.nursing.mapper.HealthAssessmentReportMapper;
import com.xhzb.nursing.service.ICheckInService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 入住功能Service业务层处理
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Service
public class CheckInServiceImpl extends ServiceImpl<CheckInMapper, CheckIn> implements ICheckInService
{
    @Autowired
    private CheckInMapper checkInMapper;

    @Autowired
    private CheckInConfigMapper checkInConfigMapper;

    @Autowired
    private ElderMapper elderMapper;

    @Autowired
    private BedMapper bedMapper;

    @Autowired
    private ContractMapper contractMapper;

    @Autowired
    private HealthAssessmentMapper healthAssessmentMapper;

    @Autowired
    private HealthAssessmentReportMapper healthAssessmentReportMapper;

    /**
     * 查询入住功能
     *
     * @param id 入住功能主键
     * @return 入住功能
     */
    @Override
    public CheckIn selectCheckInById(Long id)
    {
        return checkInMapper.selectCheckInById(id);
    }

    /**
     * 查询入住功能列表
     *
     * @param checkIn 入住功能
     * @return 入住功能
     */
    @Override
    public List<CheckIn> selectCheckInList(CheckIn checkIn)
    {
        return checkInMapper.selectCheckInList(checkIn);
    }

    /**
     * 新增入住功能
     *
     * @param checkIn 入住功能
     * @return 结果
     */
    @Override
    public int insertCheckIn(CheckIn checkIn)
    {
        return save(checkIn)? 1 : 0;
    }

    /**
     * 修改入住功能
     *
     * @param checkIn 入住功能
     * @return 结果
     */
    @Override
    public int updateCheckIn(CheckIn checkIn)
    {
        return updateById(checkIn)? 1 : 0;
    }

    /**
     * 批量删除入住功能
     *
     * @param ids 需要删除的入住功能主键
     * @return 结果
     */
    @Override
    public int deleteCheckInByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids))? 1 : 0;
    }

    /**
     * 删除入住功能信息
     *
     * @param id 入住功能主键
     * @return 结果
     */
    @Override
    public int deleteCheckInById(Long id)
    {
        return removeById(id)? 1 : 0;
    }

    /**
     * 申请入住
     * <p>
     * 依次完成：评估完成校验、老人入住校验、床位占用校验、床位状态更新、老人新增或更新、
     * 合同新增、入住记录新增、入住配置新增、评估记录与评估报告入住状态回写。
     * </p>
     *
     * @param dto 申请入住参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyCheckIn(CheckInApplyDto dto)
    {
        Long assessmentId = dto.getHealthAssessmentId();
        // 1. 判断评估是否完成，未完成不能入住
        HealthAssessment healthAssessment = healthAssessmentMapper.selectById(assessmentId);
        if (healthAssessment == null) {
            throw new ServiceException("评估信息不存在");
        }
        if (healthAssessment.getEvaluationProgress() == null || healthAssessment.getEvaluationProgress() != 1) {
            throw new ServiceException("未完成评估不能入住");
        }

        Elder elderDto = dto.getCheckInElderDto();
        if (elderDto == null || elderDto.getIdCardNo() == null || elderDto.getIdCardNo().isEmpty()) {
            throw new ServiceException("老人身份证号不能为空");
        }
        if (elderDto.getName() == null || elderDto.getName().isEmpty()) {
            throw new ServiceException("老人姓名不能为空");
        }
        if (elderDto.getPhone() == null || elderDto.getPhone().isEmpty()) {
            throw new ServiceException("老人联系电话不能为空");
        }

        // 2. 基于 check_in 表校验老人是否已入住
        Long checkInCount = checkInMapper.selectCount(new LambdaQueryWrapper<CheckIn>()
                .eq(CheckIn::getIdCardNo, elderDto.getIdCardNo())
                .eq(CheckIn::getStatus, 0));
        if (checkInCount != null && checkInCount > 0) {
            throw new ServiceException("老人已入住");
        }

        CheckInConfigDto configDto = dto.getCheckInConfigDto();
        if (configDto.getStartDate() == null) {
            throw new ServiceException("入住开始时间不能为空");
        }

        // 3. 基于 bed 表校验床位是否已被其他老人占用
        Bed bed = bedMapper.selectBedById(configDto.getBedId());
        if (bed == null) {
            throw new ServiceException("床位不存在");
        }
        if (Integer.valueOf(1).equals(bed.getBedStatus())) {
            throw new ServiceException("有其他老人已入住");
        }

        String userId = SecurityUtils.getUserId().toString();
        Date now = DateUtils.getNowDate();

        // 4. 更新床位状态为已入住
        Bed bedUpdate = new Bed();
        bedUpdate.setId(bed.getId());
        bedUpdate.setBedStatus(1);
        bedUpdate.setUpdateBy(userId);
        bedUpdate.setUpdateTime(now);
        bedMapper.updateBed(bedUpdate);

        // 5. 新增或更新老人信息
        Elder elder = saveOrUpdateElder(elderDto, bed, userId, now);

        // 6. 新增签约合同，合同号规则：HT + yyyyMMddHHmmss + 4位递增值
        CheckInContractDto contractDto = dto.getCheckInContractDto();
        Contract contract = new Contract();
        contract.setElderId(elder.getId());
        contract.setElderName(elder.getName());
        contract.setContractName(contractDto.getContractName());
        contract.setContractNumber(generateContractNumber());
        contract.setAgreementPath(contractDto.getAgreementPath());
        contract.setThirdPartyName(contractDto.getThirdPartyName());
        contract.setThirdPartyPhone(contractDto.getThirdPartyPhone());
        contract.setSignDate(contractDto.getSignDate());
        contract.setStartDate(configDto.getStartDate());
        contract.setEndDate(configDto.getEndDate());
        // 签约日期小于等于当前时间则为已生效，否则未生效
        contract.setStatus(contractDto.getSignDate() != null && contractDto.getSignDate().isAfter(LocalDateTime.now()) ? 0 : 1);
        contract.setSortOrder(0);
        contract.setCreateBy(userId);
        contract.setCreateTime(now);
        contractMapper.insertContract(contract);

        // 7. 新增入住记录，家属信息以 JSON 形式保存到 remark 字段
        List<ElderFamilyDto> familyList = dto.getElderFamilyDtoList() == null
                ? new ArrayList<>() : dto.getElderFamilyDtoList();
        CheckIn checkIn = new CheckIn();
        checkIn.setElderName(elder.getName());
        checkIn.setElderId(elder.getId());
        checkIn.setIdCardNo(elder.getIdCardNo());
        checkIn.setStartDate(configDto.getStartDate());
        checkIn.setEndDate(configDto.getEndDate());
        checkIn.setNursingLevelName(configDto.getNursingLevelName());
        checkIn.setBedNumber(bed.getBedNumber());
        checkIn.setStatus(0);
        checkIn.setSortOrder(0);
        checkIn.setRemark(JSONUtil.toJsonStr(familyList));
        checkIn.setCreateBy(userId);
        checkIn.setCreateTime(now);
        checkInMapper.insertCheckIn(checkIn);

        // 8. 新增入住配置
        CheckInConfig checkInConfig = new CheckInConfig();
        checkInConfig.setCheckInId(checkIn.getId());
        checkInConfig.setNursingLevelId(configDto.getNursingLevelId());
        checkInConfig.setNursingLevelName(configDto.getNursingLevelName());
        checkInConfig.setFeeStartDate(configDto.getFeeStartDate());
        checkInConfig.setFeeEndDate(configDto.getFeeEndDate());
        checkInConfig.setDeposit(configDto.getDeposit());
        checkInConfig.setNursingFee(configDto.getNursingFee());
        checkInConfig.setBedFee(configDto.getBedFee());
        checkInConfig.setInsurancePayment(configDto.getInsurancePayment());
        checkInConfig.setGovernmentSubsidy(configDto.getGovernmentSubsidy());
        checkInConfig.setOtherFees(configDto.getOtherFees());
        checkInConfig.setSortOrder(0);
        checkInConfig.setCreateBy(userId);
        checkInConfig.setCreateTime(now);
        checkInConfigMapper.insertCheckInConfig(checkInConfig);

        // 9. 修改健康评估记录，关联老人并标记已入住
        HealthAssessment assessmentUpdate = new HealthAssessment();
        assessmentUpdate.setId(assessmentId);
        assessmentUpdate.setElderId(elder.getId());
        assessmentUpdate.setCheckInStatus(1);
        assessmentUpdate.setUpdateBy(userId);
        assessmentUpdate.setUpdateTime(now);
        healthAssessmentMapper.updateById(assessmentUpdate);

        // 10. 修改健康评估报告，标记已入住
        healthAssessmentReportMapper.updateCheckInStatusByHealthAssessmentId(assessmentId, 1, now);
    }

    /**
     * 查询入住详情
     *
     * @param id 入住ID
     * @return 入住详情
     */
    @Override
    public CheckInDetailVo selectCheckInDetail(Long id)
    {
        CheckIn checkIn = checkInMapper.selectCheckInById(id);
        if (checkIn == null) {
            throw new ServiceException("入住信息不存在");
        }
        CheckInDetailVo detailVo = new CheckInDetailVo();

        // 老人信息
        Elder elder = elderMapper.selectElderById(checkIn.getElderId());
        if (elder != null) {
            CheckInElderVo elderVo = new CheckInElderVo();
            BeanUtils.copyProperties(elder, elderVo);
            elderVo.setAge(getAge(elder.getBirthday()));
            detailVo.setCheckInElderVo(elderVo);
        }

        // 家属信息
        detailVo.setElderFamilyVoList(new ArrayList<>());
        if (checkIn.getRemark() != null && !checkIn.getRemark().isEmpty()) {
            try {
                detailVo.setElderFamilyVoList(JSONUtil.toList(checkIn.getRemark(), ElderFamilyDto.class));
            } catch (Exception e) {
                detailVo.setElderFamilyVoList(new ArrayList<>());
            }
        }

        // 入住配置
        CheckInConfig checkInConfig = checkInConfigMapper.selectOne(new LambdaQueryWrapper<CheckInConfig>()
                .eq(CheckInConfig::getCheckInId, id)
                .orderByDesc(CheckInConfig::getId)
                .last("limit 1"));
        if (checkInConfig != null) {
            CheckInConfigVo configVo = new CheckInConfigVo();
            BeanUtils.copyProperties(checkInConfig, configVo);
            configVo.setBedNumber(checkIn.getBedNumber());
            configVo.setStartDate(checkIn.getStartDate());
            configVo.setEndDate(checkIn.getEndDate());
            detailVo.setCheckInConfigVo(configVo);
        }

        // 合同信息
        detailVo.setContract(contractMapper.selectLatestByElderId(checkIn.getElderId()));
        return detailVo;
    }

    /**
     * 新增或更新老人信息
     * <p>
     * 老人以前入住过时，elder 表中已存在该身份证号对应的记录，此时更新老人信息并重新绑定床位。
     * </p>
     *
     * @param elderDto 老人信息
     * @param bed      床位信息
     * @param userId   当前用户ID
     * @param now      当前时间
     * @return 老人信息
     */
    private Elder saveOrUpdateElder(Elder elderDto, Bed bed, String userId, Date now)
    {
        Elder elder = elderMapper.selectElderByIdCardNo(elderDto.getIdCardNo());
        boolean exists = elder != null;
        if (exists) {
            // 保留原主键与创建信息，避免被入参覆盖
            Long elderId = elder.getId();
            String createBy = elder.getCreateBy();
            Date createTime = elder.getCreateTime();
            BeanUtils.copyProperties(elderDto, elder, "id", "createBy", "createTime", "updateBy", "updateTime");
            elder.setId(elderId);
            elder.setCreateBy(createBy);
            elder.setCreateTime(createTime);
        } else {
            elder = new Elder();
            BeanUtils.copyProperties(elderDto, elder, "id", "createBy", "createTime", "updateBy", "updateTime");
        }

        elder.setBedId(bed.getId());
        elder.setBedNumber(bed.getBedNumber());
        // 状态：1-已入住
        elder.setStatus(1);
        if (exists) {
            elder.setUpdateBy(userId);
            elder.setUpdateTime(now);
            elderMapper.updateElder(elder);
        } else {
            elder.setCreateBy(userId);
            elder.setCreateTime(now);
            elderMapper.insertElder(elder);
        }
        return elder;
    }

    /**
     * 生成合同编号：HT + yyyyMMddHHmmss + 4位递增值
     *
     * @return 合同编号
     */
    private String generateContractNumber()
    {
        String prefix = "HT" + DateUtils.parseDateToStr(DateUtils.YYYYMMDDHHMMSS, DateUtils.getNowDate());
        String maxContractNumber = contractMapper.selectMaxContractNumberByPrefix(prefix);
        int sequence = 1;
        if (maxContractNumber != null && maxContractNumber.length() > prefix.length()) {
            try {
                sequence = Integer.parseInt(maxContractNumber.substring(prefix.length())) + 1;
            } catch (NumberFormatException ignored) {
                sequence = 1;
            }
        }
        return prefix + String.format("%04d", sequence);
    }

    /**
     * 根据出生日期计算年龄
     *
     * @param birthday 出生日期（yyyy-MM-dd）
     * @return 年龄
     */
    private Integer getAge(String birthday)
    {
        if (birthday == null || birthday.length() < 10) {
            return null;
        }
        try {
            LocalDate birthDate = LocalDate.parse(birthday.substring(0, 10));
            return Period.between(birthDate, LocalDate.now()).getYears();
        } catch (Exception e) {
            return null;
        }
    }
}
