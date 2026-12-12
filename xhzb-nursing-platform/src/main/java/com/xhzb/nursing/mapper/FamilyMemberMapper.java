package com.xhzb.nursing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.FamilyMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * 老人家属Mapper接口
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Mapper
public interface FamilyMemberMapper extends BaseMapper<FamilyMember> {

    /**
     * 根据OpenID查询家属信息
     *
     * @param openId OpenID
     * @return 家属信息
     */
    FamilyMember selectFamilyMemberByOpenId(String openId);
}
