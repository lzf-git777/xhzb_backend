package com.xhzb.nursing.domain.dto;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 护理计划请求DTO
 *
 * @author jiangyifeng
 * @date 2026-12-06
 */
public class NursingPlanDTO
{
    /** 编号 */
    private Long id;

    /** 名称 */
    @NotBlank(message = "护理计划名称不能为空")
    private String planName;

    /** 计划项目明细 */
    @Valid
    private List<NursingProjectPlanDTO> projectPlans;

    /** 备注 */
    private String remark;

    /** 排序号 */
    private Integer sortNo;

    /** 状态 0禁用 1启用 */
    private Integer status;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setPlanName(String planName)
    {
        this.planName = planName;
    }

    public String getPlanName()
    {
        return planName;
    }

    public void setProjectPlans(List<NursingProjectPlanDTO> projectPlans)
    {
        this.projectPlans = projectPlans;
    }

    public List<NursingProjectPlanDTO> getProjectPlans()
    {
        return projectPlans;
    }

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public String getRemark()
    {
        return remark;
    }

    public void setSortNo(Integer sortNo)
    {
        this.sortNo = sortNo;
    }

    public Integer getSortNo()
    {
        return sortNo;
    }

    public void setStatus(Integer status)
    {
        this.status = status;
    }

    public Integer getStatus()
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("planName", getPlanName())
            .append("projectPlans", getProjectPlans())
            .append("remark", getRemark())
            .append("sortNo", getSortNo())
            .append("status", getStatus())
            .toString();
    }
}
