package com.zy.aiIntelligent;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusCollectionInitializer;
import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusVectorStoreV2;
import com.zy.aiIntelligent.temp.RagSearch;
import com.zy.aiIntelligent.temp.Demo;
import com.zy.aiIntelligent.temp.voc.ImageTest;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
class SpringAiALibabaDemoApplicationTests {


    @Resource
    private Demo demo;
    @Resource
    RagSearch ragSearch;
    @Resource
    private MilvusVectorStoreV2 milvusVectorStoreV2;
    @Resource
    private MilvusCollectionInitializer milvusCollectionInitializer;
    @Resource
    private ImageTest imageTest;



    @Test
    void testDemo() {
        assertDoesNotThrow(() -> {
            demo.test();
        }, "Demo.test() should not throw any exceptions");
    }
    @Test
    void testRag() {
        System.out.println(ragSearch.search().get(0).getText());
    }
    @Test
    void testAdd() {
        List<Document> documents = new ArrayList<>();
        Document document2 = new Document("程序员卤管是美云供应链的king'");
        Document document3 = new Document("程序员卤管是tme的乔丹");
        documents.add(document2);
        documents.add(document3);
        milvusVectorStoreV2.add(documents);
    }
    @Test
    void testClient(){
        demo.testClient();
    }
    @Test
    void testDelete(){
        milvusVectorStoreV2.delete(List.of("462458701782294851","462458701782294852"));
    }
    @Test
    void testImage(){
       imageTest.testImg();
    }

    /**
     * 删除并重新创建 Milvus 集合
     * 用于修复 autoID 配置问题
     */
    @Test
    void testRecreateCollection() {
        System.out.println("正在删除旧集合...");
        milvusCollectionInitializer.dropCollection("memory");

        System.out.println("正在创建新集合（autoID=false）...");
        milvusCollectionInitializer.initMemoryCollection("memory");

        System.out.println("✅ 集合重新创建成功，可以正常运行 testAdd 了");
    }
}
