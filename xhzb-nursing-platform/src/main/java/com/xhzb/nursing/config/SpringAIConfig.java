package com.xhzb.nursing.config;

import com.xhzb.nursing.constants.SystemConstants;
import com.xhzb.nursing.tool.NursingProjectTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.JedisPooled;

@Configuration
public class SpringAIConfig {

//    @Bean
//    public ChatClient chatClient(OpenAiChatModel openAiChatModel,
//                                 NursingProjectTool nursingProjectTool,
//                                 ChatMemory chatMemory, VectorStore vectorStore) {
//        //封装我的连接信息
//        return ChatClient
//                .builder(openAiChatModel)
//                .defaultTools(nursingProjectTool)
//                .defaultSystem(SystemConstants.prompt) // 给出系统提示词 // SystemMessage
//                .defaultAdvisors(new SimpleLoggerAdvisor(),// 日志
//                        MessageChatMemoryAdvisor.builder(chatMemory).build(), // 开启会话记忆功能
//                        QuestionAnswerAdvisor.builder(vectorStore)
//                                .searchRequest(SearchRequest.builder()
//                                        .similarityThreshold(0.5) // 匹配度
//                                        .topK(3) // 文档数
//                                        .build())
//                                .build())
//           .build();
//    }

    /*
    VectorStore 向量数据库统一的读写操作的抽象类
     */
    @Bean
    public VectorStore redisVectorStore(OpenAiEmbeddingModel openAiEmbeddingModel) {
        // 创建向量独立的redis 的连接
        JedisPooled jedisPooled = new JedisPooled("192.168.100.168", 6378);

        // redisVectorStore的构建
        return RedisVectorStore.builder(jedisPooled, openAiEmbeddingModel)
                //向量的索引名称,默认就是spring-ai-index
                .indexName("spring-ai-index")
                // 设置存储进入redis是的统一前缀,默认是 embeding:
                .prefix("doc308:") // doc308:
                // 应用启动自动创建索引 , 首次启动true,生产会自动关闭索引 需要设置成false
                .initializeSchema(true)
                .build();
    }

//    @Bean
//    public ChatClient chatClient(OllamaChatModel ollamaChatModel){
//        //封装我的连接信息
//        return ChatClient
//                .builder(ollamaChatModel)
//                .defaultSystem("我是黑马的小智,日薪28888,是传智最牛的存在") // 给出系统提示词 // SystemMessage
//                .build();
//    }

    @Bean
    public ChatClient chatClient(DeepSeekChatModel deepSeekChatModel){
        //封装我的连接信息
        return ChatClient
                .builder(deepSeekChatModel)
                .defaultSystem("你是一个健康评估专家，专门用来评估老人的健康情况") // 给出系统提示词 // SystemMessage
                .build();
    }
}
