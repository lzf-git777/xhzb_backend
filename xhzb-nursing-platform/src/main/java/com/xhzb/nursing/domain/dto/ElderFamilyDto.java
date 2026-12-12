package com.xhzb.nursing.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 老人家属信息DTO
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Data
@Schema(description = "老人家属信息")
public class ElderFamilyDto {

    /** 与老人关系 */
    @Schema(title = "与老人关系")
    private String kinship;

    /** 家属姓名 */
    @Schema(title = "家属姓名")
    private String name;

    /** 家属手机号 */
    @Schema(title = "家属手机号")
    private String phone;
}
