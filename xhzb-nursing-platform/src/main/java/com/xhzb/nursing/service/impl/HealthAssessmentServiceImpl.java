package com.xhzb.nursing.service.impl;

import java.util.Date;
import java.util.List;

import cn.hutool.json.JSONUtil;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.SecurityUtils;
import com.xhzb.nursing.domain.HealthAssessmentDataCollection;
import com.xhzb.nursing.domain.dto.ElderAssessmentDto;
import com.xhzb.nursing.mapper.HealthAssessmentDataCollectionMapper;
import com.xhzb.nursing.service.IHealthAssessmentDataCollectionService;
import com.xhzb.nursing.service.IHealthAssessmentReportService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.HealthAssessmentMapper;
import com.xhzb.nursing.domain.HealthAssessment;
import com.xhzb.nursing.service.IHealthAssessmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;

/**
 * 健康评估记录Service业务层处理
 * 
 * @author jiangyifeng
 * @date 2026-12-11
 */
@Service
public class HealthAssessmentServiceImpl extends ServiceImpl<HealthAssessmentMapper, HealthAssessment> implements IHealthAssessmentService
{
    @Autowired
    private HealthAssessmentMapper healthAssessmentMapper;
    @Autowired
    private HealthAssessmentDataCollectionMapper healthAssessmentDataCollectionMapper;
    @Autowired
    private IHealthAssessmentDataCollectionService collectionService;
    @Autowired
    private ChatClient chatClientDeepseekHealth;

    @Autowired
    private IHealthAssessmentReportService reportService;

    /**
     * 查询健康评估记录
     * 
     * @param id 健康评估记录主键
     * @return 健康评估记录
     */
    @Override
    public HealthAssessmentDataCollection selectHealthAssessmentById(Long id)
    {
        return healthAssessmentDataCollectionMapper.selectById(id);
    }

    /**
     * 查询健康评估记录列表
     * 
     * @param healthAssessment 健康评估记录
     * @return 健康评估记录
     */
    @Override
    public List<HealthAssessment> selectHealthAssessmentList(HealthAssessment healthAssessment)
    {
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
    public int updateHealthAssessment(HealthAssessment healthAssessment)
    {
        return updateById(healthAssessment)? 1 : 0;
    }

    /**
     * 批量删除健康评估记录
     * 
     * @param ids 需要删除的健康评估记录主键
     * @return 结果
     */
    @Override
    public int deleteHealthAssessmentByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids))? 1 : 0;
    }

    /**
     * 删除健康评估记录信息
     * 
     * @param id 健康评估记录主键
     * @return 结果
     */
    @Override
    public int deleteHealthAssessmentById(Long id)
    {
        return removeById(id)? 1 : 0;
    }

    @Override
    public Long assessmentData(ElderAssessmentDto dto) {
        return 0L;
    }
}
