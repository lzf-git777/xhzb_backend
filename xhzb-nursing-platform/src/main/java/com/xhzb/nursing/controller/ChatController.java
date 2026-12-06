package com.xhzb.nursing.controller;

import com.xhzb.nursing.config.SpringAIConfig;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class ChatController {
    // 注入chatClient
    @Autowired
    private ChatClient chatClient;

    /*
    Flux 流式输出返回值
     */
    @PostMapping("/chat")
    public Flux<String> chat(String prompt){
        return chatClient.prompt()
                .user(prompt)
//                .call()  // 整体输出
                .stream() // 流式输出
                .content();
    }
}
