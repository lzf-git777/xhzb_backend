package com.xhzb.nursing.domain.vo;

/**
 * 护理项目下拉选项Vo
 *
 * @author jiangyifeng
 * @date 2026-12-06
 */
public class NursingProjectVo
{
    /** 名称 */
    private String label;

    /** 编号 */
    private String value;

    public String getLabel()
    {
        return label;
    }

    public void setLabel(String label)
    {
        this.label = label;
    }

    public String getValue()
    {
        return value;
    }

    public void setValue(String value)
    {
        this.value = value;
    }
}
