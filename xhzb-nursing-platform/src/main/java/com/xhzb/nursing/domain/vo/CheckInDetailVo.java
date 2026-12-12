package com.xhzb.nursing.domain.vo;

import com.xhzb.nursing.domain.Contract;
import com.xhzb.nursing.domain.dto.ElderFamilyDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 入住详情VO
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Data
@Schema(description = "入住详情")
public class CheckInDetailVo {

    /** 老人信息 */
    @Schema(title = "老人信息")
    private CheckInElderVo checkInElderVo;

    /** 家属信息列表 */
    @Schema(title = "家属信息列表")
    private List<ElderFamilyDto> elderFamilyVoList;

    /** 入住配置 */
    @Schema(title = "入住配置")
    private CheckInConfigVo checkInConfigVo;

    /** 入住合同 */
    @Schema(title = "入住合同")
    private Contract contract;
}
