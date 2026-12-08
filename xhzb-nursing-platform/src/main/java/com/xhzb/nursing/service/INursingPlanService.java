package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.NursingPlan;
import com.xhzb.nursing.domain.dto.NursingPlanDTO;
import com.xhzb.nursing.domain.vo.NursingPlanVo;

/**
 * 护理计划Service接口
 *
 * @author jiangyifeng
 * @date 2026-12-06
 */
public interface INursingPlanService
{
    /**
     * 查询护理计划列表
     *
     * @param nursingPlan 护理计划
     * @return 护理计划集合
     */
    public List<NursingPlan> selectNursingPlanList(NursingPlan nursingPlan);

    /**
     * 查询护理计划
     *
     * @param id 护理计划主键
     * @return 护理计划
     */
    public NursingPlan selectNursingPlanById(Long id);

    /**
     * 查询护理计划详情（含项目明细）
     *
     * @param id 护理计划主键
     * @return 护理计划详情
     */
    public NursingPlanVo selectNursingPlanDetailById(Long id);

    /**
     * 新增护理计划
     *
     * @param nursingPlan 护理计划
     * @return 结果
     */
    public int insertNursingPlan(NursingPlan nursingPlan);

    /**
     * 修改护理计划
     *
     * @param nursingPlanDTO 护理计划
     * @return 结果
     */
    public int updateNursingPlan(NursingPlanDTO nursingPlanDTO);

    /**
     * 批量删除护理计划
     *
     * @param ids 需要删除的护理计划主键集合
     * @return 结果
     */
    public int deleteNursingPlanByIds(Long[] ids);

    /**
     * 删除护理计划信息
     *
     * @param id 护理计划主键
     * @return 结果
     */
    public int deleteNursingPlanById(Long id);
}
