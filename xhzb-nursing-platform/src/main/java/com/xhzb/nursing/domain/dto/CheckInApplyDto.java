package com.xhzb.nursing.domain.dto;

import com.xhzb.nursing.domain.Elder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 申请入住DTO
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Data
@Schema(description = "申请入住参数")
public class CheckInApplyDto {

    /** 健康评估ID */
    @NotNull(message = "评估ID不能为空")
    @Schema(title = "健康评估ID")
    private Long healthAssessmentId;

    /** 老人信息 */
    @Valid
    @NotNull(message = "老人信息不能为空")
    @Schema(title = "老人信息")
    private Elder checkInElderDto;

    /** 家属信息列表 */
    @Valid
    @Schema(title = "家属信息列表")
    private List<ElderFamilyDto> elderFamilyDtoList;

    /** 入住配置 */
    @Valid
    @NotNull(message = "入住配置不能为空")
    @Schema(title = "入住配置")
    private CheckInConfigDto checkInConfigDto;

    /** 入住合同 */
    @Valid
    @NotNull(message = "入住合同不能为空")
    @Schema(title = "入住合同")
    private CheckInContractDto checkInContractDto;
}
