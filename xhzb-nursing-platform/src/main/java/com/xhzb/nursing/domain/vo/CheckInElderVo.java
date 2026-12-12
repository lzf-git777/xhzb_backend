package com.xhzb.nursing.domain.vo;

import com.xhzb.nursing.domain.Elder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 入住详情-老人信息VO
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "入住详情-老人信息")
public class CheckInElderVo extends Elder {

    private static final long serialVersionUID = 1L;

    /** 年龄 */
    @Schema(title = "年龄")
    private Integer age;
}
