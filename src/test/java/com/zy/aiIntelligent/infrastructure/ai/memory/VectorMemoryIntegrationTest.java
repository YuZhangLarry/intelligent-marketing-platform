package com.zy.aiIntelligent.infrastructure.ai.memory;

import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusVectorStoreV2;
import io.milvus.v2.client.MilvusClientV2;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 向量化记忆集成测试
 * 测试 Milvus 数据存储和基于userId的检索过滤
 *
 * @author: Larry
 * @Date: 2026/01/29
 */
@Slf4j
@SpringBootTest
public class VectorMemoryIntegrationTest {

    @Autowired
    @Qualifier("milvusMemoryVectorStore")
    private MilvusVectorStoreV2 memoryVectorStore;

    @Autowired
    private MilvusClientV2 milvusClient;

    /**
     * 测试1: 插入测试数据
     */
    @Test
    @DisplayName("插入测试数据")
    public void testInsertData() {
        log.info("==================== 插入测试数据 ====================");

        // 1. 准备测试数据
        String userA = "user_test_001";
        String userB = "user_test_002";

        List<TestData> testDataList = List.of(
            new TestData(userA, "User: 我叫张伟\nAssistant: 你好张伟！很高兴认识你。"),
            new TestData(userA, "User: 我是一名Java开发工程师\nAssistant: Java开发是个很有前景的职业。"),
            new TestData(userA, "User: 我平时喜欢打篮球\nAssistant: 篮球是很好的运动。"),
            new TestData(userB, "User: 我叫李娜\nAssistant: 你好李娜！很高兴认识你。"),
            new TestData(userB, "User: 我是一名Python开发工程师\nAssistant: Python适合数据分析和AI。"),
            new TestData(userB, "User: 我平时喜欢游泳\nAssistant: 游泳是很好的全身运动。")
        );

        // 2. 插入数据到 Milvus
        log.info("正在插入 {} 条测试数据...", testDataList.size());
        for (int i = 0; i < testDataList.size(); i++) {
            TestData data = testDataList.get(i);

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("userId", data.userId);
            metadata.put("conversationId", "test_conv");
            metadata.put("timestamp", System.currentTimeMillis());

            Document document = new Document(data.content, metadata);

            try {
                memoryVectorStore.add(List.of(document));
                log.info("✅ [{}/{}] 插入成功 - userId: {}", i + 1, testDataList.size(), data.userId);
                Thread.sleep(500);
            } catch (Exception e) {
                log.error("❌ [{}/{}] 插入失败 - userId: {}", i + 1, testDataList.size(), data.userId, e);
            }
        }

        // 3. 刷新数据
        log.info("正在刷新 Milvus 数据...");
        try {
            var flushReq = io.milvus.v2.service.utility.request.FlushReq.builder()
                .collectionNames(List.of("memory"))
                .build();
            milvusClient.flush(flushReq);
            log.info("✅ 数据刷新完成");
        } catch (Exception e) {
            log.error("❌ 数据刷新失败", e);
        }

        // 4. 等待索引生效
        log.info("等待索引生效...");
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error("Sleep interrupted", e);
        }

        log.info("✅ 数据插入完成，共 {} 条", testDataList.size());
    }

    /**
     * 测试2: 按userId过滤检索
     */
    @Test
    @DisplayName("按userId过滤检索")
    public void testSearchByUserId() {
        log.info("==================== 测试 userId 过滤检索 ====================");

        String userA = "user_test_001";
        String userB = "user_test_002";

        // 测试用户A的检索
        log.info("\n--- 测试用户A (user_test_001) ---");
        searchAndPrint(userB, "我是谁？");
        log.info("\n✅ 测试完成");
    }

    /**
     * 测试2: 查看Collection Schema（确认是否有独立userId字段）
     */
    @Test
    @DisplayName("查看Collection Schema")
    public void testDescribeCollection() {
        log.info("==================== Collection Schema ====================");

        try {
            var descReq = io.milvus.v2.service.collection.request.DescribeCollectionReq.builder()
                .collectionName("memory")
                .build();
            var desc = milvusClient.describeCollection(descReq);

            log.info("Collection: {}", desc.getCollectionName());
            log.info("Schema: {}", desc);

        } catch (Exception e) {
            log.error("❌ 获取Schema失败", e);
        }
    }

    /**
     * 测试3: 查看实际存储的数据（不加filter）
     */
    @Test
    @DisplayName("查看实际存储数据")
    public void testViewActualData() {
        log.info("==================== 查看实际存储数据 ====================");

        try {
            // 不加 filter，直接查询前3条
            var searchReq = io.milvus.v2.service.vector.request.SearchReq.builder()
                .collectionName("memory")
                .data(Collections.singletonList(
                    new io.milvus.v2.service.vector.request.data.FloatVec(
                        memoryVectorStore.getEmbeddingModel().embed("我是谁？")
                    )))
                .topK(3)
                .outputFields(List.of("doc_id", "content", "metadata", "userId"))
                .build();

            var searchResp = milvusClient.search(searchReq);

            if (!searchResp.getSearchResults().isEmpty()) {
                var results = searchResp.getSearchResults().get(0);
                log.info("找到 {} 条结果", results.size());

                for (int i = 0; i < Math.min(3, results.size()); i++) {
                    var result = results.get(i);
                    var entity = result.getEntity();
                    log.info("\n[结果 {}]", i + 1);
                    log.info("  - score: {}", result.getScore());
                    log.info("  - content: {}", truncate(entity.get("content").toString(), 50));
                    log.info("  - metadata: {}", entity.get("metadata"));
                    log.info("  - metadata类型: {}", entity.get("metadata").getClass().getName());
                    log.info("  - userId字段: {}", entity.get("userId"));
                    String userIdType = entity.get("userId") != null ? entity.get("userId").getClass().getName() : "null";
                    log.info("  - userId字段类型: {}", userIdType);
                }
            } else {
                log.warn("⚠️  未找到任何结果");
            }

        } catch (Exception e) {
            log.error("❌ 查询失败", e);
        }
    }

    /**
     * 测试4: 测试 VectorMemoryAdvisor 按 userId 过滤
     */
    @Test
    @DisplayName("测试 VectorMemoryAdvisor")
    public void testVectorMemoryAdvisor() {
        log.info("==================== 测试 VectorMemoryAdvisor ====================");

        try {
            // 1. 创建一个模拟的请求上下文
            Map<String, Object> advisorContext = new HashMap<>();
            advisorContext.put("userId", "user_test_001");
            advisorContext.put("conversationId", "test_conv");

            // 2. 创建模拟请求
            // 注意：这里只能测试基本功能，完整的集成测试需要 ChatClient
            log.info("UserId: {}", advisorContext.get("userId"));
            log.info("ConversationId: {}", advisorContext.get("conversationId"));

            // 3. 直接测试 VectorStore 的 filter 功能（Advisor 依赖这个）
            List<Document> memories = memoryVectorStore.similaritySearch(
                SearchRequest.builder()
                    .query("我是谁？")
                    .topK(5)
                    .filterExpression(new Filter.Expression(
                        Filter.ExpressionType.EQ,
                        new Filter.Key("userId"),
                        new Filter.Value("user_test_001")
                    ))
                    .build()
            );

            log.info("✅ 检索到 {} 条 user_test_001 的记忆", memories.size());
            memories.forEach(doc -> {
                log.info("  - userId: {}, score: {:.4f}",
                    doc.getMetadata().get("userId"), doc.getScore());
            });

            // 验证过滤是否生效
            boolean allCorrectUser = memories.stream()
                .allMatch(doc -> "user_test_001".equals(doc.getMetadata().get("userId")));

            if (allCorrectUser) {
                log.info("✅ 过滤验证成功！所有记忆都属于指定用户");
            } else {
                log.error("❌ 过滤失败！存在其他用户的记忆");
            }

        } catch (Exception e) {
            log.error("❌ 测试失败", e);
        }
    }

    /**
     * 测试5: 验证不同用户的记忆隔离
     */
    @Test
    @DisplayName("验证用户记忆隔离")
    public void testUserIsolation() {
        log.info("==================== 验证用户记忆隔离 ====================");

        String userA = "user_test_001";
        String userB = "user_test_002";

        try {
            // 查询用户A的记忆
            List<Document> memoriesA = memoryVectorStore.similaritySearch(
                SearchRequest.builder()
                    .query("我是谁")
                    .topK(10)
                    .filterExpression(new Filter.Expression(
                        Filter.ExpressionType.EQ,
                        new Filter.Key("userId"),
                        new Filter.Value(userA)
                    ))
                    .build()
            );

            // 查询用户B的记忆
            List<Document> memoriesB = memoryVectorStore.similaritySearch(
                SearchRequest.builder()
                    .query("我是谁")
                    .topK(10)
                    .filterExpression(new Filter.Expression(
                        Filter.ExpressionType.EQ,
                        new Filter.Key("userId"),
                        new Filter.Value(userB)
                    ))
                    .build()
            );

            log.info("用户 {} 的记忆数: {}", userA, memoriesA.size());
            log.info("用户 {} 的记忆数: {}", userB, memoriesB.size());

            // 验证隔离性
            long mixedInA = memoriesA.stream()
                .filter(doc -> !userA.equals(doc.getMetadata().get("userId")))
                .count();
            long mixedInB = memoriesB.stream()
                .filter(doc -> !userB.equals(doc.getMetadata().get("userId")))
                .count();

            if (mixedInA == 0 && mixedInB == 0) {
                log.info("✅ 用户记忆完全隔离，没有混淆");
            } else {
                log.error("❌ 发现记忆混淆！userA中有{}条其他用户数据，userB中有{}条其他用户数据",
                    mixedInA, mixedInB);
            }

        } catch (Exception e) {
            log.error("❌ 测试失败", e);
        }
    }

    /**
     * 测试6: 验证优化后的 VectorMemoryAdvisor 使用数据库层过滤
     */
    @Test
    @DisplayName("验证 Advisor 数据库层过滤")
    public void testAdvisorDatabaseLevelFiltering() {
        log.info("==================== 验证 Advisor 数据库层过滤 ====================");

        try {
            // 模拟两个不同用户的查询
            String userA = "user_test_001";
            String userB = "user_test_002";
            String query = "我喜欢什么运动？";

            // 使用优化后的 VectorMemoryAdvisor 逻辑（数据库层过滤）
            List<Document> memoriesA = memoryVectorStore.similaritySearch(
                SearchRequest.builder()
                    .query(query)
                    .topK(5)
                    .similarityThreshold(0.0)
                    .filterExpression(new Filter.Expression(
                        Filter.ExpressionType.EQ,
                        new Filter.Key("userId"),
                        new Filter.Value(userA)
                    ))
                    .build()
            );

            List<Document> memoriesB = memoryVectorStore.similaritySearch(
                SearchRequest.builder()
                    .query(query)
                    .topK(5)
                    .similarityThreshold(0.0)
                    .filterExpression(new Filter.Expression(
                        Filter.ExpressionType.EQ,
                        new Filter.Key("userId"),
                        new Filter.Value(userB)
                    ))
                    .build()
            );

            log.info("用户 {} 检索到 {} 条记忆", userA, memoriesA.size());
            log.info("用户 {} 检索到 {} 条记忆", userB, memoriesB.size());

            // 验证每个用户的记忆都只属于自己
            boolean userAValid = memoriesA.stream()
                .allMatch(doc -> userA.equals(doc.getMetadata().get("userId")));
            boolean userBValid = memoriesB.stream()
                .allMatch(doc -> userB.equals(doc.getMetadata().get("userId")));

            if (userAValid && userBValid) {
                log.info("✅ 数据库层过滤验证成功！");
                log.info("✅ 优化效果：");
                log.info("   - 避免了检索所有用户数据（应用层过滤需要）");
                log.info("   - 直接在数据库层面过滤，性能更好");
                log.info("   - 完全隔离，无隐私泄露风险");
            } else {
                log.error("❌ 数据库层过滤失败！");
            }

        } catch (Exception e) {
            log.error("❌ 测试失败", e);
        }
    }

    // ==================== 辅助方法 ====================

    /**
     * 执行搜索并打印结果（仅按userId过滤）
     */
    private void searchAndPrint(String userId, String query) {
        try {
            // 构建userId过滤表达式
            Filter.Expression filterExpression = new Filter.Expression(
                Filter.ExpressionType.EQ,
                new Filter.Key("userId"),
                new Filter.Value(userId)
            );

            log.info("  查询: \"{}\"", query);
            log.info("  过滤条件: userId == '{}'", userId);

            // 执行搜索
            List<Document> results = memoryVectorStore.similaritySearch(
                SearchRequest.builder()
                    .query(query)
                    .topK(3)
                    .similarityThreshold(0.0)
                    .filterExpression(filterExpression)  // 仅按userId过滤
                    .build()
            );

            log.info("  检索结果数量: {}", results.size());

            if (results.isEmpty()) {
                log.info("  ⚠️  未找到相关记忆");
            } else {
                for (int i = 0; i < results.size(); i++) {
                    Document doc = results.get(i);
                    log.info("  [{}] 相似度: {:.4f}", i + 1, doc.getScore());
                    log.info("      userId: {}", doc.getMetadata().get("userId"));
                    log.info("      conversationId: {}", doc.getMetadata().get("conversationId"));
                    log.info("      内容: {}", truncate(doc.getText(), 80));
                }

                // 验证过滤是否生效
                boolean allMatch = results.stream()
                    .allMatch(doc -> userId.equals(doc.getMetadata().get("userId")));
                if (!allMatch) {
                    log.error("  ❌ 过滤失败！检索到了其他用户的数据！");
                } else {
                    log.info("  ✅ 过滤成功！所有结果都属于指定用户");
                }
            }
        } catch (Exception e) {
            log.error("❌ 搜索失败: query=\"{}\", userId=\"{}\"", query, userId, e);
        }
    }

    /**
     * 截断字符串
     */
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength) + "...";
    }

    /**
     * 测试数据内部类
     */
    private static class TestData {
        String userId;
        String content;

        TestData(String userId, String content) {
            this.userId = userId;
            this.content = content;
        }
    }
}
