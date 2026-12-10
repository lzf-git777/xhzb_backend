package com.xhzb.nursing.memory;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.xhzb.nursing.domain.vo.Msg;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class RedisChatMemory implements ChatMemory {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public void add(String conversationId, List<Message> messages) {
        if (conversationId == null) {
            return;
        }
        if (CollUtil.isEmpty(messages)) {
            return;
        }

        // 把我们的message 转换成 Msg
        List<String> msgList = new ArrayList<>();
        for (Message message : messages) {
            // 把springAI的消息转换成自定义消息
            Msg msg = new Msg(message);

            // 把自定义消息转换成JSON字符串
            String msgJson = JSONUtil.toJsonStr(msg);

            msgList.add(msgJson);
        }

        // 存储进入redis
        String key = "redis:memory:" + conversationId;
        redisTemplate.opsForList().leftPushAll(key , msgList);
    }

    @Override
    public List<Message> get(String conversationId) {
        // 根据key从redis获取数据
        String key = "redis:memory:" + conversationId;
        List<String> mesList = redisTemplate.opsForList().range(key, 0, -1);

        // 判断是否有数据
        if (CollUtil.isEmpty(mesList)) {
            return List.of();
        }

        // 解析我们的数据
//        List<Message> messageList = new ArrayList<>();

        // 遍历我们redis里面的数据
//        for (String msg : mesList) {
//            // 把json字符串转换成Msg类型
//            Msg s = JSONUtil.toBean(msg, Msg.class);
//
//            // 把msg类型转换成springai 需要的message
//            Message message = s.toMessage();
//
//            // 把转换后的数据加入到集合中
//            messageList.add(message);
//        }
        List<Message> messageList = mesList.stream()
                .map(x -> JSONUtil.toBean(x, Msg.class))
                .sorted(Comparator.comparing(Msg::getCreateTime))
                .map(Msg::toMessage)
                .toList();

        // 返回
        return messageList;
    }

    @Override
    public void clear(String conversationId) {
        String key = "redis:memory:" + conversationId;
        redisTemplate.delete(key);
    }
}
