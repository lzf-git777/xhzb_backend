package com.xhzb.nursing.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.xhzb.common.utils.SecurityUtils;
import com.xhzb.nursing.domain.vo.MessageVo;
import com.xhzb.nursing.service.ChatHistoryService;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
public class ChatHistoryServiceImpl implements ChatHistoryService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ChatMemory chatMemory;

    @Override
    public List<String> findChatIdList() {
        String userId = SecurityUtils.getUserId().toString();
        String key = "chat:history:" + userId;

        // 获取redis内的数据
        Set<String> members = stringRedisTemplate.opsForSet().members(key);

        // 判断是否有数据,没有数据直接返回空集合
        if (CollUtil.isEmpty(members)) {
            return List.of();
        }

        // 对于数据做排序以及转换成list
        List<String> chatIdList = members.stream()
                .sorted(Comparator.comparing(String::toString).reversed()) // 对会话id进行降序排序
                .toList();


        return chatIdList;
    }

    @Override
    public void addHistory(String chatId) {
        // 获取用户id 和 key值
        String userId = SecurityUtils.getUserId().toString();

        // 搭建了redis的key
        String key = "chat:history:" + userId;

        // 往redis 进行数据插入 , set类型
        stringRedisTemplate.opsForSet().add(key , chatId);
    }

    @Override
    public List<MessageVo> queryHistoryChatIdDetail(String chatId) {
        List<Message> messageList = chatMemory.get(chatId);

        // 把message 转换成 MessageVo
        List<MessageVo> messageVoList = messageList.stream()
                .map(MessageVo::new)
                .toList();

        return messageVoList;
    }

    @Override
    public void deleteHistoryChatIdDetail(String chatId) {
        // 获取用户id 和 key值
        String userId = SecurityUtils.getUserId().toString();

        // 获取了redis 的key
        String key = "chat:history:" + userId;

        // 删两个缓存
        // 先删用户id为key的缓存值
        stringRedisTemplate.opsForSet().remove(key , chatId);

        // 去删除会话id为key的缓存值
        chatMemory.clear(chatId);
    }
}
