package com.xhzb.nursing.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 家属小程序登录VO
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Data
@Schema(description = "家属小程序登录结果")
public class MemberLoginVo {

    /** 登录令牌 */
    @Schema(title = "登录令牌")
    private String token;

    /** 用户昵称 */
    @Schema(title = "用户昵称")
    private String nickName;
}
