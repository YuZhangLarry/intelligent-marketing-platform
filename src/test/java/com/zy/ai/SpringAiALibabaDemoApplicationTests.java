package com.zy.ai;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.fastjson.JSON;
import com.zy.ai.graph.agent.XhsTravelAgent;
import com.zy.ai.rag.MilvusVectorStoreV2;
import com.zy.ai.rag.RagSearch;
import com.zy.ai.service.Demo;
import com.zy.ai.voc.ImageTest;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
class SpringAiALibabaDemoApplicationTests {
    @Resource
    XhsTravelAgent xhsTravelAgent;

    @Resource
    private Demo demo;
    @Resource
    RagSearch ragSearch;
    @Resource
    private MilvusVectorStoreV2 milvusVectorStoreV2;
    @Resource
    private ImageTest imageTest;


    @Test
    void contextLoads() throws GraphStateException {
        String question = "广州四人三天两夜，预算5k";
        CompiledGraph compiledGraph = xhsTravelAgent.runTravelAssistant();
        Optional<OverAllState> invoke = compiledGraph.invoke(Map.of("input", question));
        Map<String, Object> stringObjectMap = invoke.map(OverAllState::data).orElse(new HashMap<>());
        // 这里可以获取流程中全部的变量
        System.out.println(stringObjectMap.get("input"));
        System.out.println(stringObjectMap.get("travel_content"));
        System.out.println(stringObjectMap.get("city"));
    }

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
}
