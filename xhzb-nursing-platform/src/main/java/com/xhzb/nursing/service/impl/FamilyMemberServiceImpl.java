package com.xhzb.nursing.service.impl;

import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.StringUtils;
import com.xhzb.framework.web.service.TokenService;
import com.xhzb.nursing.domain.FamilyMember;
import com.xhzb.nursing.domain.dto.MemberLoginDto;
import com.xhzb.nursing.domain.vo.MemberLoginVo;
import com.xhzb.nursing.mapper.FamilyMemberMapper;
import com.xhzb.nursing.service.IFamilyMemberService;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 老人家属Service业务层处理
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Service
public class FamilyMemberServiceImpl extends ServiceImpl<FamilyMemberMapper, FamilyMember> implements IFamilyMemberService {

    /** code2Session 接口地址 */
    private static final String CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /** 获取接口调用凭证地址 */
    private static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token";

    /** 获取手机号接口地址 */
    private static final String PHONE_NUMBER_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=";

    /** 用户昵称前缀集合 */
    private static final List<String> NICK_NAME_PREFIX_LIST = Arrays.asList(
            "大吉大利", "今晚吃鸡", "福星高照", "好事发生",
            "匆匆忙忙", "连滚带爬", "从从容容", "游刃有余");

    /** 小程序 appid */
    @Value("${wechat.appid}")
    private String appid;

    /** 小程序 secret */
    @Value("${wechat.secret}")
    private String secret;

    @Autowired
    private FamilyMemberMapper familyMemberMapper;

    @Autowired
    private TokenService tokenService;

    /**
     * 家属小程序登录
     * <p>
     * 1. code 换取 openid；2. 根据 openid 查询家属；3. 获取手机号；
     * 4. 家属不存在则新增；5. 家属存在且手机号变化则更新；6. 生成 token。
     * </p>
     *
     * @param dto 登录参数
     * @return 登录结果
     */
    @Override
    public MemberLoginVo login(MemberLoginDto dto) {
        // 1. 根据 code 调用微信 code2Session 接口获取 openid
        String openId = getOpenId(dto.getCode());

        // 2. 根据 openid 查询家属信息
        FamilyMember familyMember = familyMemberMapper.selectFamilyMemberByOpenId(openId);

        // 3. 调用微信接口获取手机号
        String phone = getPhoneNumber(dto.getPhoneCode());

        if (familyMember == null) {
            // 4. 家属不存在，直接新增，昵称为随机四字前缀 + 手机号后四位
            familyMember = new FamilyMember();
            familyMember.setOpenId(openId);
            familyMember.setPhone(phone);
            familyMember.setName(generateNickName(phone));
            familyMember.setCreateTime(DateUtils.getNowDate());
            familyMemberMapper.insert(familyMember);
        } else if (!phone.equals(familyMember.getPhone())) {
            // 5. 家属存在，手机号不一致时更新手机号
            FamilyMember updateMember = new FamilyMember();
            updateMember.setId(familyMember.getId());
            updateMember.setPhone(phone);
            updateMember.setUpdateTime(DateUtils.getNowDate());
            familyMemberMapper.updateById(updateMember);
            familyMember.setPhone(phone);
        }

        // 6. 基于家属id和昵称生成 token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", familyMember.getId());
        claims.put("nickName", familyMember.getName());
        String token = tokenService.createToken(claims);

        MemberLoginVo loginVo = new MemberLoginVo();
        loginVo.setToken(token);
        loginVo.setNickName(familyMember.getName());
        return loginVo;
    }

    /**
     * 调用微信 code2Session 接口获取 openid
     *
     * @param code 临时登录凭证
     * @return openid
     */
    private String getOpenId(String code) {
        Map<String, Object> params = new HashMap<>();
        params.put("appid", appid);
        params.put("secret", secret);
        params.put("js_code", code);
        params.put("grant_type", "authorization_code");

        JSONObject result = getWechatJson(CODE2SESSION_URL, params, "调用微信登录接口失败");
        checkWechatError(result, "微信登录失败");

        String openId = result.getStr("openid");
        if (StringUtils.isEmpty(openId)) {
            throw new ServiceException("微信登录失败：未获取到openid");
        }
        return openId;
    }

    /**
     * 调用微信接口获取手机号
     *
     * @param phoneCode 获取手机的临时code
     * @return 手机号
     */
    private String getPhoneNumber(String phoneCode) {
        String accessToken = getAccessToken();
        Map<String, Object> body = new HashMap<>();
        body.put("code", phoneCode);
        try (HttpResponse response = HttpUtil.createPost(PHONE_NUMBER_URL + accessToken)
                .body(JSONUtil.toJsonStr(body))
                .execute()) {
            JSONObject result = JSONUtil.parseObj(response.body());
            checkWechatError(result, "获取手机号失败");

            JSONObject phoneInfo = result.getJSONObject("phone_info");
            if (phoneInfo == null) {
                throw new ServiceException("获取手机号失败：未获取到手机号");
            }
            String phone = phoneInfo.getStr("purePhoneNumber");
            if (StringUtils.isEmpty(phone)) {
                throw new ServiceException("获取手机号失败：未获取到手机号");
            }
            return phone;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("调用微信手机号接口失败");
        }
    }

    /**
     * 获取微信接口调用凭证 access_token
     *
     * @return access_token
     */
    private String getAccessToken() {
        Map<String, Object> params = new HashMap<>();
        params.put("grant_type", "client_credential");
        params.put("appid", appid);
        params.put("secret", secret);

        JSONObject result = getWechatJson(ACCESS_TOKEN_URL, params, "获取微信access_token失败");
        checkWechatError(result, "获取微信access_token失败");

        String accessToken = result.getStr("access_token");
        if (StringUtils.isEmpty(accessToken)) {
            throw new ServiceException("获取微信access_token失败");
        }
        return accessToken;
    }

    /**
     * 发送 GET 请求并解析微信返回结果
     *
     * @param url          请求地址
     * @param params       请求参数
     * @param errorMessage 调用失败提示
     * @return 响应JSON
     */
    private JSONObject getWechatJson(String url, Map<String, Object> params, String errorMessage) {
        try {
            return JSONUtil.parseObj(HttpUtil.get(url, params));
        } catch (Exception e) {
            throw new ServiceException(errorMessage);
        }
    }

    /**
     * 校验微信接口返回的错误码
     *
     * @param result  微信返回结果
     * @param message 业务提示
     */
    private void checkWechatError(JSONObject result, String message) {
        Integer errcode = result.getInt("errcode");
        if (errcode != null && errcode != 0) {
            throw new ServiceException(message + "：" + result.getStr("errmsg"));
        }
    }

    /**
     * 生成随机昵称：随机四字前缀 + 手机号后四位
     *
     * @param phone 手机号
     * @return 昵称
     */
    private String generateNickName(String phone) {
        List<String> prefixList = new ArrayList<>(NICK_NAME_PREFIX_LIST);
        Collections.shuffle(prefixList);
        String prefix = prefixList.get(0);
        String postfix = phone.length() >= 4
                ? phone.substring(phone.length() - 4)
                : RandomStringUtils.randomNumeric(4);
        return prefix + postfix;
    }
}
