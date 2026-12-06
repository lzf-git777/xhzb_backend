package com.xhzb.nursing.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringAIConfig {

    @Bean
    public ChatClient chatClient(OpenAiChatModel openAiChatModel){
        //封装我的连接信息
        return ChatClient
                .builder(openAiChatModel)
                .defaultSystem("我是黑马的小智,日薪28888,是传智最牛的存在")
                .build();
    }
}
