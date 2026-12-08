package com.xhzb.nursing.domain.dto;

import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 护理计划项目明细DTO
 *
 * @author jiangyifeng
 * @date 2026-12-06
 */
public class NursingProjectPlanDTO
{
    /** 计划id */
    private Long planId;

    /** 项目id */
    @NotNull(message = "护理项目ID不能为空")
    private Long projectId;

    /** 计划执行时间 */
    private String executeTime;

    /** 执行周期 0 天 1 周 2月 */
    private Integer executeCycle;

    /** 执行频次 */
    private Integer executeFrequency;

    /** 备注 */
    private String remark;

    public void setPlanId(Long planId)
    {
        this.planId = planId;
    }

    public Long getPlanId()
    {
        return planId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setExecuteTime(String executeTime)
    {
        this.executeTime = executeTime;
    }

    public String getExecuteTime()
    {
        return executeTime;
    }

    public void setExecuteCycle(Integer executeCycle)
    {
        this.executeCycle = executeCycle;
    }

    public Integer getExecuteCycle()
    {
        return executeCycle;
    }

    public void setExecuteFrequency(Integer executeFrequency)
    {
        this.executeFrequency = executeFrequency;
    }

    public Integer getExecuteFrequency()
    {
        return executeFrequency;
    }

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public String getRemark()
    {
        return remark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("planId", getPlanId())
            .append("projectId", getProjectId())
            .append("executeTime", getExecuteTime())
            .append("executeCycle", getExecuteCycle())
            .append("executeFrequency", getExecuteFrequency())
            .append("remark", getRemark())
            .toString();
    }
}
