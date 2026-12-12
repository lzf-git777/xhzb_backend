package com.xhzb.nursing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xhzb.nursing.domain.FamilyMember;
import com.xhzb.nursing.domain.dto.MemberLoginDto;
import com.xhzb.nursing.domain.vo.MemberLoginVo;

/**
 * 老人家属Service接口
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
public interface IFamilyMemberService extends IService<FamilyMember> {

    /**
     * 家属小程序登录
     *
     * @param dto 登录参数
     * @return 登录结果
     */
    MemberLoginVo login(MemberLoginDto dto);
}
