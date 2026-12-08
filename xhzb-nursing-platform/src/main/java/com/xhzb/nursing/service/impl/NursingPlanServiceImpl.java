package com.xhzb.nursing.service.impl;

import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.nursing.domain.NursingPlan;
import com.xhzb.nursing.domain.NursingProjectPlan;
import com.xhzb.nursing.domain.dto.NursingPlanDTO;
import com.xhzb.nursing.domain.dto.NursingProjectPlanDTO;
import com.xhzb.nursing.domain.vo.NursingPlanVo;
import com.xhzb.nursing.mapper.NursingPlanMapper;
import com.xhzb.nursing.mapper.NursingProjectPlanMapper;
import com.xhzb.nursing.service.INursingPlanService;

/**
 * 护理计划Service业务层处理
 *
 * @author jiangyifeng
 * @date 2026-12-06
 */
@Service
public class NursingPlanServiceImpl implements INursingPlanService
{
    @Autowired
    private NursingPlanMapper nursingPlanMapper;

    @Autowired
    private NursingProjectPlanMapper nursingProjectPlanMapper;

    /**
     * 查询护理计划列表
     *
     * @param nursingPlan 护理计划
     * @return 护理计划
     */
    @Override
    public List<NursingPlan> selectNursingPlanList(NursingPlan nursingPlan)
    {
        return nursingPlanMapper.selectNursingPlanList(nursingPlan);
    }

    /**
     * 查询护理计划
     *
     * @param id 护理计划主键
     * @return 护理计划
     */
    @Override
    public NursingPlan selectNursingPlanById(Long id)
    {
        return nursingPlanMapper.selectNursingPlanById(id);
    }

    /**
     * 查询护理计划详情（含项目明细）
     *
     * @param id 护理计划主键
     * @return 护理计划详情
     */
    @Override
    public NursingPlanVo selectNursingPlanDetailById(Long id)
    {
        // 先查询护理计划主表
        NursingPlan plan = nursingPlanMapper.selectNursingPlanById(id);
        if (plan == null)
        {
            return null;
        }
        // 再查询护理计划与护理项目的关联表数据
        NursingProjectPlan query = new NursingProjectPlan();
        query.setPlanId(id);
        List<NursingProjectPlan> projectPlans = nursingProjectPlanMapper.selectNursingProjectPlanList(query);
        // 封装主表字段与项目明细，返回VO
        NursingPlanVo vo = new NursingPlanVo();
        BeanUtils.copyProperties(plan, vo);
        vo.setProjectPlans(projectPlans);
        return vo;
    }

    /**
     * 新增护理计划
     *
     * @param nursingPlan 护理计划
     * @return 结果
     */
    @Override
    public int insertNursingPlan(NursingPlan nursingPlan)
    {
        nursingPlan.setCreateTime(DateUtils.getNowDate());
        return nursingPlanMapper.insertNursingPlan(nursingPlan);
    }

    /**
     * 修改护理计划（含项目明细替换）
     *
     * @param nursingPlanDTO 护理计划
     * @return 结果
     */
    @Override
    @Transactional
    public int updateNursingPlan(NursingPlanDTO nursingPlanDTO)
    {
        // 项目列表为空则抛出业务异常
        if (nursingPlanDTO.getProjectPlans() == null || nursingPlanDTO.getProjectPlans().isEmpty())
        {
            throw new ServiceException("护理项目列表不能为空");
        }
        // 更新护理计划主表
        NursingPlan plan = new NursingPlan();
        plan.setId(nursingPlanDTO.getId());
        plan.setPlanName(nursingPlanDTO.getPlanName());
        plan.setSortNo(nursingPlanDTO.getSortNo());
        plan.setStatus(nursingPlanDTO.getStatus());
        plan.setRemark(nursingPlanDTO.getRemark());
        plan.setUpdateTime(DateUtils.getNowDate());
        int rows = nursingPlanMapper.updateNursingPlan(plan);
        // 删除原有的项目关联数据
        nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(nursingPlanDTO.getId());
        // 逐条新建现在的项目关联数据
        for (NursingProjectPlanDTO item : nursingPlanDTO.getProjectPlans())
        {
            NursingProjectPlan projectPlan = new NursingProjectPlan();
            projectPlan.setPlanId(nursingPlanDTO.getId());
            projectPlan.setProjectId(item.getProjectId());
            projectPlan.setExecuteTime(item.getExecuteTime());
            projectPlan.setExecuteCycle(item.getExecuteCycle());
            projectPlan.setExecuteFrequency(item.getExecuteFrequency());
            projectPlan.setRemark(item.getRemark());
            projectPlan.setCreateTime(DateUtils.getNowDate());
            nursingProjectPlanMapper.insertNursingProjectPlan(projectPlan);
        }
        return rows;
    }

    /**
     * 批量删除护理计划（级联删除关联表数据）
     *
     * @param ids 需要删除的护理计划主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteNursingPlanByIds(Long[] ids)
    {
        // 先删除护理计划和项目的关联表数据
        nursingProjectPlanMapper.deleteNursingProjectPlanByPlanIds(ids);
        // 再删除护理计划主表数据
        return nursingPlanMapper.deleteNursingPlanByIds(ids);
    }

    /**
     * 删除护理计划信息（级联删除关联表数据）
     *
     * @param id 护理计划主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteNursingPlanById(Long id)
    {
        // 先删除护理计划和项目的关联表数据
        nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(id);
        // 再删除护理计划主表数据
        return nursingPlanMapper.deleteNursingPlanById(id);
    }
}
