package com.xhzb.nursing.service;

import com.xhzb.nursing.domain.vo.MessageVo;

import java.util.List;

public interface ChatHistoryService {
    List<String> findChatIdList();

    void addHistory(String chatId);

    List<MessageVo> queryHistoryChatIdDetail(String chatId);

    void deleteHistoryChatIdDetail(String chatId);
}
