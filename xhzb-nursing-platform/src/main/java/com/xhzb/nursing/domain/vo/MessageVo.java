package com.xhzb.nursing.domain.vo;

import lombok.Data;
import org.springframework.ai.chat.messages.Message;

import java.time.LocalDateTime;

@Data
public class MessageVo {
    // user system assistant
    private String role;
    // 具体的文本信息
    private String content;

    public MessageVo(Message message) {
        this.role = switch (message.getMessageType()) {
            case USER -> "user";
            case SYSTEM -> "system";
            case ASSISTANT -> "assistant";
            default -> "";
        };
        this.content = message.getText();
    }
}
