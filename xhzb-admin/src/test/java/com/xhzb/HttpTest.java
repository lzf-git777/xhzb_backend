package com.xhzb;


import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.xhzb.framework.web.service.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


import java.util.HashMap;
import java.util.Map;

@SpringBootTest
public class HttpTest {

    @Test
    public  void testPost(){
        HashMap<String,Object> map = new HashMap<>();
        map.put("deptName","老李");
        map.put("email","2781200978@qq.com");
        map.put("leader","老李");
        map.put("orederNum","0");
        map.put("parentId",99);
        map.put("phone","17656545434");
        map.put("status","0");

        HttpResponse response = HttpUtil.createPost("http://localhost:9001/dev-api/system/dept")
                .body(JSONUtil.toJsonStr(map))
                .header("Authorization",
                        "Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJhZG1pbiIsImxvZ2luX3VzZXJfa2V5IjoiNDY1YTM3MmQtNWYzOS00NDA0LTlkNDUtZTc1OGJiNGYyZWFiIn0.eUgD_chDWgg9onGZqQyFUelnyEMdSCDoee2DSzBGgywXBu1OR-9gnMGswEvQEhj0AkzQQdNiNVTaRkW9jhldsw")
                .execute();

        if (response.isOk()) {
            String body =  response.body();
            System.out.println(body);

        }

    }

    /**
     * 测试调用微信小程序登录接口
     */
    @Test
    public void testInvokeWechat(){
        String url = "https://api.weixin.qq.com/sns/jscode2session";

        HttpResponse httpResponse = HttpUtil.createGet(url)
                .form(Map.of(
                        "appid","wxe0a90c2fa0260fe8",
                        "secret","b128ac34993ac7c5c333c6352b33f074",
                        "js_code","0e3U3BGa11G2WM0fgEJa1wuTLJ3U3BGa",
                        "grant_type","authorization_code"
                ))
                .execute();


        if(httpResponse.isOk()) {
            String result = httpResponse.body();
            System.out.println(result);
        }
    }

    @Autowired
    private TokenService tokenService;



    /**
     * 测试生成令牌
     */
    @Test
    public void testCreateToken(){

        String token = tokenService.createToken(Map.of("userId", 1, "nickName", "微信用户333"));
        System.out.println(token);
    }





}
