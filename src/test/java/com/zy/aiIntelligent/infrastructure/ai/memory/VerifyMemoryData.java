package com.zy.aiIntelligent.infrastructure.ai.memory;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusVectorStoreV2;
import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 验证数据是否真的被保存到 Milvus
 */
@Slf4j
@SpringBootTest
public class VerifyMemoryData {

    @Value("${milvus.host}")
    private String milvusHost;

    @Value("${milvus.token}")
    private String milvusToken;

    @Value("${spring.ai.dashscope.api-key}")
    private String apiKey;

    @Test
    public void verifyDataInMilvus() {
        // 1. 创建 Milvus 客户端
        MilvusClientV2 milvusClient = new MilvusClientV2(ConnectConfig.builder()
                .uri(milvusHost)
                .token(milvusToken)
                .secure(false)
                .build());

        // 2. 创建 EmbeddingModel
        DashScopeApi dashScopeApi = DashScopeApi.builder()
                .apiKey(apiKey)
                .build();
        EmbeddingModel embeddingModel = new DashScopeEmbeddingModel(dashScopeApi);

        // 3. 创建 VectorStore（指向 memory collection）
        VectorStore vectorStore = new MilvusVectorStoreV2(milvusClient, embeddingModel, "memory");

        // 4. 查询 collection 状态
        try {
            var describe = milvusClient.describeCollection(io.milvus.v2.service.collection.request.DescribeCollectionReq.builder()
                    .collectionName("memory")
                    .build());
            log.info("Collection description: {}", describe);
        } catch (Exception e) {
            log.error("Failed to describe collection", e);
        }

        // 5. 插入测试数据
        log.info("\n=== 插入测试数据 ===");
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("userId", "verify_test_user");
        metadata.put("timestamp", System.currentTimeMillis());
        metadata.put("conversationId", "test");

        Document testDoc = new Document("User: 我叫李四\nAssistant: 你好李四", metadata);
        vectorStore.add(List.of(testDoc));
        log.info("✅ 测试数据已插入");

        // 6. 等待 5 秒
        log.info("\n等待 5 秒...");
        try { Thread.sleep(5000); } catch (InterruptedException e) {}

        // 7. 查询数据
        log.info("\n=== 查询数据 ===");
        SearchRequest searchRequest = SearchRequest.builder()
                .query("李四是谁")
                .topK(5)
                .similarityThreshold(0.0)
                .build();

        List<Document> results = vectorStore.similaritySearch(searchRequest);
        log.info("查询结果数量: {}", results.size());

        for (int i = 0; i < results.size(); i++) {
            Document doc = results.get(i);
            log.info("\n结果 #{}:", i + 1);
            log.info("  Content: {}", doc.getText());
            log.info("  Score: {}", doc.getScore());
            log.info("  Metadata: {}", doc.getMetadata());
        }

        // 8. 使用 userId 过滤查询
        log.info("\n=== 使用 userId 过滤查询 ===");
        SearchRequest filteredRequest = SearchRequest.builder()
                .query("李四是谁")
                .topK(5)
                .similarityThreshold(0.0)
                .filterExpression(new org.springframework.ai.vectorstore.filter.Filter.Expression(
                        org.springframework.ai.vectorstore.filter.Filter.ExpressionType.EQ,
                        new org.springframework.ai.vectorstore.filter.Filter.Key("userId"),
                        new org.springframework.ai.vectorstore.filter.Filter.Value("verify_test_user")
                ))
                .build();

        List<Document> filteredResults = vectorStore.similaritySearch(filteredRequest);
        log.info("过滤查询结果数量: {}", filteredResults.size());

        for (int i = 0; i < filteredResults.size(); i++) {
            Document doc = filteredResults.get(i);
            log.info("\n过滤结果 #{}:", i + 1);
            log.info("  Content: {}", doc.getText());
            log.info("  Score: {}", doc.getScore());
        }
    }
}
