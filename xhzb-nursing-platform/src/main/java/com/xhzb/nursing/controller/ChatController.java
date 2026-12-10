package com.xhzb.nursing.controller;

import com.xhzb.nursing.service.ChatHistoryService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai") // 可以提取接口路径中的重复部分
public class ChatController {
    // 注入chatClient
    @Autowired
    private ChatClient chatClient;

    @Autowired
    private ChatHistoryService chatHistoryService;

    /*
    Flux 流式输出返回值
     */
    @PostMapping("/chat")
    public Flux<String> chat(String prompt , String chatId){
        chatHistoryService.addHistory(chatId);

        return chatClient.prompt()
                .user(prompt) // 消息体 userMessage
//                .call()  // 整体输出
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID , chatId))
                .stream() // 流式输出
                .content();
    }
}
