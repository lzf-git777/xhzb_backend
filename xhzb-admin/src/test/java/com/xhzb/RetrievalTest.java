package com.xhzb;

import cn.hutool.core.collection.CollUtil;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class RetrievalTest {
    @Autowired
    private VectorStore vectorStore;
    /*
    进入redis容器内部
    docker exec -it redis-stack redis-cli
    删除spring-ai-index这个索引值
    FT.DROPINDEX spring-ai-index
     */
    @Test
    public void retrieval(){
        //进行检索
        List<Document> documentList = vectorStore.similaritySearch(SearchRequest
                .builder()
                .query("护理服务宗旨与核心价值是什么") // 具体的问题
                .similarityThreshold(0.5) // 语义相似度
                .topK(5) // 返回多个文档
                .build());

        // 判断是否有文件
        if (CollUtil.isEmpty(documentList)) {
            System.out.println("没检索出来东西=-==============");
        }

        // 打印输出
        documentList.forEach(item -> System.out.println(item));
        //distance 越小说明匹配度越高
        //score 越大说明匹配度越高
    }
}
