package com.xhzb.nursing.controller;

import com.xhzb.common.core.controller.BaseController;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.nursing.domain.vo.MessageVo;
import com.xhzb.nursing.service.ChatHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ai/history")
public class ChatHistoryController extends BaseController {
    @Autowired
    private ChatHistoryService chatHistoryService;

    /**
     * 获取历史会话id
     * @return
     */
    @GetMapping()
    public AjaxResult queryHistoryChatIdList(){
        List<String> chatIdList = chatHistoryService.findChatIdList();
        return success(chatIdList);
    }

    /**
     * 获取聊天记录详情
     * @param chatId
     * @return
     */
    @GetMapping("{chatId}")
    public AjaxResult queryHistoryChatIdDetail(@PathVariable String chatId){
        List<MessageVo> messageVoList = chatHistoryService.queryHistoryChatIdDetail(chatId);
        return success(messageVoList);
    }

    /**
     * 获取聊天记录详情
     * @param chatId
     * @return
     */
    @DeleteMapping("{chatId}")
    public AjaxResult deleteHistoryChatIdDetail(@PathVariable String chatId){
        chatHistoryService.deleteHistoryChatIdDetail(chatId);
        return success();
    }
}
