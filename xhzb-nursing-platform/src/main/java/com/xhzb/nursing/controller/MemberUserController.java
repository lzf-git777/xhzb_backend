package com.xhzb.nursing.controller;

import com.xhzb.common.core.controller.BaseController;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.nursing.domain.dto.MemberLoginDto;
import com.xhzb.nursing.service.IFamilyMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 家属小程序Controller
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@RestController
@RequestMapping("/member/user")
@Tag(name = "家属小程序相关接口")
public class MemberUserController extends BaseController {

    @Autowired
    private IFamilyMemberService familyMemberService;

    /**
     * 微信小程序登录
     */
    @PostMapping("/login")
    @Operation(summary = "微信小程序登录")
    public AjaxResult login(@Valid @RequestBody MemberLoginDto dto) {
        return success(familyMemberService.login(dto));
    }
}
