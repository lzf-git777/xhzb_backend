package com.xhzb.nursing.domain.vo;

import java.util.List;
import com.xhzb.nursing.domain.NursingPlan;
import com.xhzb.nursing.domain.NursingProjectPlan;

/**
 * 护理计划详情Vo
 *
 * @author jiangyifeng
 * @date 2026-12-06
 */
public class NursingPlanVo extends NursingPlan
{
    private static final long serialVersionUID = 1L;

    /** 计划项目明细 */
    private List<NursingProjectPlan> projectPlans;

    public List<NursingProjectPlan> getProjectPlans()
    {
        return projectPlans;
    }

    public void setProjectPlans(List<NursingProjectPlan> projectPlans)
    {
        this.projectPlans = projectPlans;
    }
}
