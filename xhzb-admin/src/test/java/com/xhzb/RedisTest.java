package com.xhzb;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

@SpringBootTest
public class RedisTest {
    @Autowired
    private VectorStore vectorStore;

    @Test
    public void testAdd(){
        // 插入数据必须要Document
        List<Document> docs = List.of(new Document(
                "123123123123",
                Map.of("category","db" , "type","ai"))
        );

        // 新增操作
        vectorStore.add(docs);
    }
}
