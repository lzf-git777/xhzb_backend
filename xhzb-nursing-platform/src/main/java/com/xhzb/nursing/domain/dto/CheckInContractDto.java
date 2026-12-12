package com.xhzb.nursing.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 入住合同DTO
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Data
@Schema(description = "入住合同")
public class CheckInContractDto {

    /** 合同名称 */
    @Schema(title = "合同名称")
    private String contractName;

    /** 协议地址（文件路径或URL） */
    @Schema(title = "协议地址（文件路径或URL）")
    private String agreementPath;

    /** 丙方姓名 */
    @Schema(title = "丙方姓名")
    private String thirdPartyName;

    /** 丙方手机号 */
    @Schema(title = "丙方手机号")
    private String thirdPartyPhone;

    /** 签约日期 */
    @Schema(title = "签约日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime signDate;
}
