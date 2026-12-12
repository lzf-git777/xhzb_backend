package com.xhzb.nursing.service.impl;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.PDFUtil;
import com.xhzb.common.utils.SecurityUtils;
import com.xhzb.nursing.constants.SystemConstants;
import com.xhzb.nursing.domain.HealthAssessmentDataCollection;
import com.xhzb.nursing.domain.HealthAssessmentReport;
import com.xhzb.nursing.domain.dto.BasicInfo;
import com.xhzb.nursing.domain.dto.ElderAssessmentDto;
import com.xhzb.nursing.domain.vo.ElderCheckInInfoVo;
import com.xhzb.nursing.domain.vo.ElderLevelResultVO;
import com.xhzb.nursing.domain.vo.HealthReportResultVO;
import com.xhzb.nursing.mapper.HealthAssessmentDataCollectionMapper;
import com.xhzb.nursing.mapper.HealthAssessmentReportMapper;
import com.xhzb.nursing.service.IHealthAssessmentDataCollectionService;
import com.xhzb.oss.client.OSSAliyunFileStorageService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.HealthAssessmentMapper;
import com.xhzb.nursing.domain.HealthAssessment;
import com.xhzb.nursing.service.IHealthAssessmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 健康评估记录Service业务层处理
 *
 * @author jiangyifeng
 * @date 2026-12-11
 */
@Service
public class HealthAssessmentServiceImpl extends ServiceImpl<HealthAssessmentMapper, HealthAssessment> implements IHealthAssessmentService {
    @Autowired
    private HealthAssessmentMapper healthAssessmentMapper;
    @Autowired
    private HealthAssessmentDataCollectionMapper healthAssessmentDataCollectionMapper;
    @Autowired
    private IHealthAssessmentDataCollectionService collectionService;
    @Autowired
    private ChatClient chatClient;
    @Autowired
    private OSSAliyunFileStorageService ossAliyunFileStorageService;
    @Autowired
    private HealthAssessmentReportMapper healthAssessmentReportMapper;

    /**
     * 查询健康评估记录
     *
     * @param id 健康评估记录主键
     * @return 健康评估记录
     */
    @Override
    public HealthAssessmentDataCollection selectHealthAssessmentById(Long id) {
        return healthAssessmentDataCollectionMapper.selectById(id);
    }

    /**
     * 查询健康评估记录列表
     *
     * @param healthAssessment 健康评估记录
     * @return 健康评估记录
     */
    @Override
    public List<HealthAssessment> selectHealthAssessmentList(HealthAssessment healthAssessment) {
        return healthAssessmentMapper.selectHealthAssessmentList(healthAssessment);
    }

    /**
     * 新增或修改健康评估记录
     *
     * @param dto 健康评估记录
     * @return 结果
     */
    @Override
    public Long insertOrUpdateHealthAssessment(ElderAssessmentDto dto) {
        //1.1 封装健康评估主表对象
        HealthAssessment healthAssessment = new HealthAssessment();
        // 老人姓名
        healthAssessment.setElderName(dto.getBasicInfo().getElderName());
        // 身份证号
        healthAssessment.setIdCard(dto.getBasicInfo().getIdCard());

        //1.健康评估记录id无值处理逻辑
        if (dto.getId() == null) {
            // 入住状态,评估阶段为0未入住
            healthAssessment.setCheckInStatus(0);
            //评估进度
            healthAssessment.setEvaluationProgress(0);
            // 创建时间
            healthAssessment.setCreateTime(new Date());
            // 创建人
            healthAssessment.setCreateBy(SecurityUtils.getUserId().toString());

            //1.2 新增健康评估主表
            this.save(healthAssessment);
        } else { //2.健康评估记录id有值处理逻辑
            //2.1 根据id查询健康评估主表
            HealthAssessment healthAssessment1 = healthAssessmentMapper.selectById(dto.getId());
            //2.2 判断主表是否存在,如果存在进行接下来的操作,如果不存在则抛出异常
            if (healthAssessment1 == null) {
                throw new RuntimeException("健康评估表信息有误!");
            }
            //2.3 判断健康评估记录状态是否在评估中,如果是则进行接下来的操作,如果不是则抛出异常
            if (healthAssessment1.getEvaluationProgress() != 0) {
                throw new RuntimeException("当前健康评估表信息无法修改!");
            }
            //2.4 更新我两张表里面的数据
            // 创建时间
            healthAssessment.setUpdateTime(new Date());
            // 创建人
            healthAssessment.setUpdateBy(SecurityUtils.getUserId().toString());
            // 赋值id
            healthAssessment.setId(dto.getId());

            // 修改主表操作
            healthAssessmentMapper.updateById(healthAssessment);
        }

        //1.3 封装健康评估记录表对象
        HealthAssessmentDataCollection hadc = new HealthAssessmentDataCollection();
        //主键
        hadc.setId(healthAssessment.getId());
        // 基本信息
        hadc.setBasicInfo(JSONUtil.toJsonStr(dto.getBasicInfo()));
        // 健康评估
        hadc.setHealthAssessment(JSONUtil.toJsonStr(dto.getHealthAssessmentDto()));
        // 日常活动
        hadc.setDailyLivingActivities(JSONUtil.toJsonStr(dto.getDailyLivingActivities()));
        // 精神状态
        hadc.setMentalState(JSONUtil.toJsonStr(dto.getMentalState()));
        // 感知与沟通
        hadc.setPerceptionCommunication(JSONUtil.toJsonStr(dto.getPerceptionAndCommunication()));
        //社会参与
        hadc.setSocialParticipation(JSONUtil.toJsonStr(dto.getSocialParticipation()));
        // 基本字段填充
        hadc.setCreateTime(new Date());
        hadc.setUpdateTime(new Date());
        hadc.setCreateBy(SecurityUtils.getUserId().toString());
        //1.4 新增健康评估记录表
        collectionService.saveOrUpdate(hadc);
        return healthAssessment.getId();
    }

    /**
     * 修改健康评估记录
     *
     * @param healthAssessment 健康评估记录
     * @return 结果
     */
    @Override
    public int updateHealthAssessment(HealthAssessment healthAssessment) {
        return updateById(healthAssessment) ? 1 : 0;
    }

    /**
     * 批量删除健康评估记录
     *
     * @param ids 需要删除的健康评估记录主键
     * @return 结果
     */
    @Override
    public int deleteHealthAssessmentByIds(Long[] ids) {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }

    /**
     * 删除健康评估记录信息
     *
     * @param id 健康评估记录主键
     * @return 结果
     */
    @Override
    public int deleteHealthAssessmentById(Long id) {
        return removeById(id) ? 1 : 0;
    }

    /**
     * AI评估
     *
     * @param dto
     * @return
     */
    @Override
    public Long assessmentData(ElderAssessmentDto dto) {
        //1.更新保存评估数据
        this.insertOrUpdateHealthAssessment(dto);
        //2.提取各项能力数据
        // 日常生活活动等级
        String dailyLivingActivitiesLevel = this.getCurrentLevel(dto.getDailyLivingActivities().getAbilityRating());

        // 精神状态等级
        String mentalStateLevel = this.getCurrentLevel(dto.getMentalState().getAbilityRating());

        // 感知觉和沟通等级
        String perceptionAndCommunicationLevel = this.getCurrentLevel(dto.getPerceptionAndCommunication().getAbilityRating());

        // 社会参与等级
        String socialParticipationLevel = this.getCurrentLevel(dto.getSocialParticipation().getAbilityRating());

        // 跌倒次数
        Integer fallNum = dto.getHealthAssessmentDto().getRecent30Days().getFall();

        // 噎食次数
        Integer ChokingNum = dto.getHealthAssessmentDto().getRecent30Days().getChoking();

        // 自杀次数
        Integer suicideAttemptNum = dto.getHealthAssessmentDto().getRecent30Days().getSuicideAttempt();

        //走失次数
        Integer lostNum = dto.getHealthAssessmentDto().getRecent30Days().getLost();

        // 昏迷次数
        Integer comaNum = dto.getHealthAssessmentDto().getRecent30Days().getComa();

        // 痴呆疾病
        Integer dementia = dto.getHealthAssessmentDto().getDiseaseDiagnosis().getDementia().equals("无") ? 0 : 1;

        // 精神疾病
        Integer mentalIllness = dto.getHealthAssessmentDto().getDiseaseDiagnosis().getMentalIllness().equals("无") ? 0 : 1;

        //是否确证为认知障碍
        Integer known = dto.getMentalState().getClockDrawingTest().getResult() == 2 ? 1 : 0;


        //3.第一阶段 AI分析老人多维度能力评估
        //1）使用收集好的老人各项评估信息，拼接组装 AI 提示词 prompt，带上评估规则。
        String user_prompt1 = String.format(SystemConstants.user_prompt, dailyLivingActivitiesLevel, mentalStateLevel,
                perceptionAndCommunicationLevel, socialParticipationLevel, fallNum, ChokingNum,
                suicideAttemptNum, lostNum, comaNum, dementia, mentalIllness, known);
        //2）通过 ChatClient 调用大模型做能力分析。
        String content = chatClient.prompt()
                .user(user_prompt1)
                .call()
                .content();
        //3）处理大模型返回内容，剔除多余文字，只解析出 JSON 格式结果，拿到老人初始能力等级、最终能力等级、等级变化原因。
        String json = extractJson(content);
        ElderLevelResultVO elderLevelResultVO = JSONUtil.toBean(json, ElderLevelResultVO.class);
        //4）新建一条健康评估报告记录，把评估基础信息、第一阶段 AI 的分析结果先存入数据库。
        HealthAssessmentReport report = new HealthAssessmentReport();
        report.setHealthAssessmentId(dto.getId().toString());
        report.setAssessmentTime(LocalDateTime.now());
        report.setAssessorName(SecurityUtils.getUsername());
        report.setDailyActivityLevel(dailyLivingActivitiesLevel);
        report.setMentalStatusLevel(mentalStateLevel);
        report.setPerceptionCommunicationLevel(perceptionAndCommunicationLevel);
        report.setSocialParticipationLevel(socialParticipationLevel);
        report.setInitialAbilityLevel(elderLevelResultVO.getPreLevel());
        report.setFinalAbilityLevel(elderLevelResultVO.getFinalLevel());
        report.setLevelChangeReason(elderLevelResultVO.getReason());
        report.setCheckInStatus(0);

        //4.第二阶段 AI 分析：体检报告分析
        //1）从阿里云 OSS 文件存储下载老人上传的体检 PDF 报告文件。
        InputStream inputStream = ossAliyunFileStorageService.download(dto.getHealthAssessmentDto().getRecent30Days().getMedicalReport());
        //2）读取解析 PDF，提取出体检报告全部文本内容。
        String pdfContent = PDFUtil.pdfToString(inputStream);
        //3）将体检文本内容组装成第二套 AI 提示词 prompt。
        String userPrompt2 = String.format(SystemConstants.user_prompt2, pdfContent);
        //4）调用大模型对体检报告做专业分析。
        String content2 = chatClient.prompt()
                .user(userPrompt2)
                .call()
                .content();
        String json2 = extractJson(content2);
        HealthReportResultVO healthReportResultVO = JSONUtil.toBean(json2, HealthReportResultVO.class);

        //获取推荐护理等级
        Double healthScore = healthReportResultVO.getHealthScore();
        String careLevel = this.getCareLevel(healthScore);

        // 赋值表中剩余字段内容
        report.setRecommendedCareLevel(careLevel);
        report.setHealthScore(healthScore.toString());
        report.setRiskLevel(healthReportResultVO.getRiskLevel());
        report.setReportSummary(healthReportResultVO.getSummarize());
        report.setAbnormalAnalysis(JSONUtil.toJsonStr(healthReportResultVO.getAbnormalData()));
        report.setSystemScore(JSONUtil.toJsonStr(healthReportResultVO.getSystemScore()));
        report.setCoreSuggestion(healthScore >= 60 ? 1 : 0);
        healthAssessmentReportMapper.insert(report);

        //6.更新评估主记录的状态与入住建议，修改评估主表数据，写入是否建议入住的标记，把评估进度设置为【评估已完成】。
        HealthAssessment healthAssessment = new HealthAssessment();
        healthAssessment.setId(dto.getId());
        healthAssessment.setCoreSuggestion(report.getCoreSuggestion());
        healthAssessment.setEvaluationProgress(1);
        healthAssessmentMapper.updateById(healthAssessment);


        //7.返回评估 ID 整个业务流程结束，返回本次评估记录的唯一ID。
        return dto.getId();
    }

    @Override
    public HealthAssessmentReport findReportById(Long id) {
        LambdaQueryWrapper<HealthAssessmentReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthAssessmentReport::getHealthAssessmentId , id);
        return healthAssessmentReportMapper.selectOne(wrapper);
    }

    /**
     * 根据评估ID查询老人入住信息详情
     * <p>
     * 评估数据采集表与评估记录表共用同一个ID，基本信息以JSON形式存放在 basic_info 字段中。
     * </p>
     *
     * @param id 评估ID
     * @return 老人入住信息
     */
    @Override
    public ElderCheckInInfoVo selectElderCheckInInfo(Long id) {
        HealthAssessmentDataCollection collection = healthAssessmentDataCollectionMapper.selectById(id);
        if (collection == null || collection.getBasicInfo() == null || collection.getBasicInfo().isEmpty()) {
            throw new ServiceException("评估信息不存在");
        }
        BasicInfo basicInfo = JSONUtil.toBean(collection.getBasicInfo(), BasicInfo.class);

        ElderCheckInInfoVo vo = new ElderCheckInInfoVo();
        vo.setName(basicInfo.getElderName());
        vo.setIdCardNo(basicInfo.getIdCard());
        vo.setPhone(basicInfo.getElderContact());
        vo.setNation(basicInfo.getNation());
        vo.setEducationLevel(basicInfo.getEducationLevel());
        vo.setSocialSecurityCard(basicInfo.getSocialSecurityCard());
        vo.setLivingSituation(basicInfo.getLivingSituation());
        vo.setReligiousBelief(basicInfo.getReligiousBelief());
        vo.setEconomicSource(basicInfo.getEconomicSource());
        vo.setMaritalStatus(basicInfo.getMaritalStatus());
        vo.setMedicalPaymentMethod(basicInfo.getMedicalPaymentMethod());

        HealthAssessment healthAssessment = healthAssessmentMapper.selectById(id);
        if (healthAssessment != null) {
            vo.setCoreSuggestion(healthAssessment.getCoreSuggestion());
        }
        return vo;
    }

    /*
    根据给出的中文等级 ,返回具体的评估数字
     */
    private String getCurrentLevel(String ability) {
        String level = "";
        if (StringUtils.isEmpty(ability)) {
            throw new RuntimeException("生成等级有误!");
        }
        if (ability.equals("能力完好")) {
            level = "0";
        } else if (ability.equals("轻度受损")) {
            level = "1";
        } else if (ability.equals("中度受损")) {
            level = "2";
        } else if (ability.equals("重度受损")) {
            level = "3";
        } else {
            throw new RuntimeException("生成等级有误!");
        }

        return level;
    }

    private String getCareLevel(Double healthScore) {
        String level = "";
        if (healthScore >= 90) {
            level = "三级护理";
        } else if (healthScore >= 80) {
            level = "二级护理";
        } else if (healthScore >= 70) {
            level = "一级护理";
        }else if (healthScore >= 60) {
            level = "特级护理";
        }  else {
            level = "不建议入住";
        }
        return level;
    }

    /**
     * 从 LLM 响应中提取首个 JSON 对象。
     * <p>
     * 处理三种常见情况：纯 JSON、带 markdown ```json 围栏、JSON 前后夹杂说明文字。
     * </p>
     */
    private String extractJson(String content) {
        // 优先匹配 ```json ... ``` 代码块
        Pattern fence = Pattern.compile("```(?:json)?\\s*(\\{[\\s\\S]*?\\})\\s*```", Pattern.CASE_INSENSITIVE);
        Matcher fm = fence.matcher(content);
        if (fm.find()) {
            return fm.group(1);
        }
        // 否则取首个 {...} 顶层对象
        Pattern obj = Pattern.compile("\\{[\\s\\S]*\\}");
        Matcher om = obj.matcher(content);
        if (om.find()) {
            return om.group();
        }
        return content;
    }
}
