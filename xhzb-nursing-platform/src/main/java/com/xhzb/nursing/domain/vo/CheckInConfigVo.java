package com.xhzb.nursing.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xhzb.nursing.domain.CheckInConfig;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 入住详情-入住配置VO
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "入住详情-入住配置")
public class CheckInConfigVo extends CheckInConfig {

    private static final long serialVersionUID = 1L;

    /** 床位编号 */
    @Schema(title = "床位编号")
    private String bedNumber;

    /** 入住开始时间 */
    @Schema(title = "入住开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startDate;

    /** 入住结束时间 */
    @Schema(title = "入住结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endDate;
}
