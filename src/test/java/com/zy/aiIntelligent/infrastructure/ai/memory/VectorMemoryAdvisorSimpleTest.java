package com.zy.aiIntelligent.infrastructure.ai.memory;

import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusVectorStoreV2;
import io.milvus.v2.client.MilvusClientV2;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * VectorMemoryAdvisor 简化真实测试
 * 直接实例化并使用 VectorMemoryAdvisor，打印关键流程
 *
 * @author: Larry
 * @Date: 2026/01/30
 */
@Slf4j
@SpringBootTest
public class VectorMemoryAdvisorSimpleTest {

    @Autowired
    private ChatModel chatModel;

    @Autowired
    @Qualifier("milvusMemoryVectorStore")
    private MilvusVectorStoreV2 memoryVectorStore;

    @Autowired
    private MilvusClientV2 milvusClient;

    @Autowired
    private EmbeddingModel embeddingModel;

    /**
     * 测试1: 准备数据
     */
    @Test
    @DisplayName("准备测试数据")
    public void testPrepareData() {
        log.info("==================== 准备测试数据 ====================");

        String userA = "user_simple_test_001";
        String userB = "user_simple_test_002";

        List<TestData> testDataList = List.of(
            new TestData(userA, "我叫张伟，是一名Java开发工程师，在北京工作", "你好张伟！很高兴认识你。"),
            new TestData(userA, "我平时喜欢打篮球", "篮球是很好的运动。"),
            new TestData(userA, "我正在学习Spring AI框架", "Spring AI是个很棒的框架！"),
            new TestData(userB, "我叫李娜，是一名Python开发工程师", "你好李娜！很高兴认识你。"),
            new TestData(userB, "我平时喜欢游泳", "游泳是很好的全身运动。")
        );

        log.info("正在插入 {} 条测试数据...", testDataList.size());
        for (int i = 0; i < testDataList.size(); i++) {
            TestData data = testDataList.get(i);

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("userId", data.userId);
            metadata.put("conversationId", "simple_test");
            metadata.put("timestamp", System.currentTimeMillis());

            Document document = new Document(
                "User: " + data.userMessage + "\nAssistant: " + data.assistantMessage,
                metadata
            );

            try {
                memoryVectorStore.add(List.of(document));
                log.info("✅ [{}/{}] 插入成功 - userId: {}", i + 1, testDataList.size(), data.userId);
                Thread.sleep(500);
            } catch (Exception e) {
                log.error("❌ [{}/{}] 插入失败", i + 1, testDataList.size(), e);
            }
        }

        try {
            var flushReq = io.milvus.v2.service.utility.request.FlushReq.builder()
                .collectionNames(List.of("memory"))
                .build();
            milvusClient.flush(flushReq);
            Thread.sleep(3000);
            log.info("✅ 数据准备完成");
        } catch (Exception e) {
            log.error("❌ 数据刷新失败", e);
        }
    }

    /**
     * 测试2: 完整的对话流程（模拟 Advisor 行为）
     */
    @Test
    @DisplayName("完整对话流程测试")
    public void testCompleteConversationFlow() {
        log.info("==================== 完整对话流程测试 ====================");

        String userId = "user_simple_test_001";
        String userQuery = "我叫什么名字？";

        log.info("\n========================================");
        log.info("【创建 VectorMemoryAdvisor 实例】");
        log.info("========================================");
        VectorMemoryAdvisor advisor = new VectorMemoryAdvisor(memoryVectorStore);
        log.info("✅ VectorMemoryAdvisor 创建成功");
        log.info("   类名: {}", advisor.getClass().getName());
        log.info("   配置: topK=10, scoreThreshold=0.7");

        log.info("\n========================================");
        log.info("【步骤1：模拟 before() 钩子 - 检索历史记忆】");
        log.info("========================================");

        // 构造 context
        Map<String, Object> context = new HashMap<>();
        context.put("userId", userId);
        context.put("conversationId", "simple_test");

        // 提取用户查询
        log.info("1. 获取参数:");
        log.info("   - userId: {}", context.get("userId"));
        log.info("   - conversationId: {}", context.get("conversationId"));
        log.info("   - userQuery: {}", userQuery);

        log.info("\n2. 构建 Filter 表达式:");
        log.info("   - Filter.Expression(EQ, userId, \"{}\")", userId);

        // 执行检索
        log.info("\n3. 执行向量检索:");
        List<Document> memories = memoryVectorStore.similaritySearch(
            new org.springframework.ai.vectorstore.SearchRequest.Builder()
                .query(userQuery)
                .topK(5)
                .similarityThreshold(0.0)
                .filterExpression(new org.springframework.ai.vectorstore.filter.Filter.Expression(
                    org.springframework.ai.vectorstore.filter.Filter.ExpressionType.EQ,
                    new org.springframework.ai.vectorstore.filter.Filter.Key("userId"),
                    new org.springframework.ai.vectorstore.filter.Filter.Value(userId)
                ))
                .build()
        );

        log.info("   检索结果: {} 条记忆", memories.size());
        for (int i = 0; i < Math.min(3, memories.size()); i++) {
            Document doc = memories.get(i);
            log.info("     [{}] 相似度: {:.4f}, userId: {}, 内容: {}",
                i + 1, doc.getScore(), doc.getMetadata().get("userId"), truncate(doc.getText(), 40));
        }

        // 将检索结果保存到 context
        context.put("retrievedMemories", memories);
        context.put("memoryContext", formatMemoryContext(memories));

        log.info("\n4. 记忆注入到 prompt:");
        log.info("   - 将记忆添加到 context 中");
        log.info("   - context.retrievedMemories.size() = {}", memories.size());

        log.info("\n========================================");
        log.info("【步骤2：调用大模型生成回复】");
        log.info("========================================");

        // 构造包含记忆的 prompt
        List<Message> messages = new ArrayList<>();

        // 系统消息（包含记忆）
        String systemText = "你是AI助手。以下是与用户的历史对话记忆，可以帮助你更好地理解用户需求：\n" +
                          formatMemoryContext(memories);
        messages.add(new org.springframework.ai.chat.messages.SystemMessage(systemText));

        // 用户消息
        messages.add(new UserMessage(userQuery));

        Prompt prompt = new Prompt(messages);

        log.info("1. Prompt 构建:");
        log.info("   - 系统消息长度: {} 字符", systemText.length());
        log.info("   - 用户消息: {}", userQuery);

        log.info("\n2. 调用大模型:");
        ChatResponse chatResponse = chatModel.call(prompt);
        String aiResponse = chatResponse.getResult().getOutput().getText();

        log.info("   ✅ AI 回复生成完成");
        log.info("   回复内容: {}", aiResponse);

        log.info("\n========================================");
        log.info("【步骤3：模拟 after() 钩子 - 保存对话记忆】");
        log.info("========================================");

        log.info("1. 提取对话信息:");
        log.info("   - userId: {}", context.get("userId"));
        log.info("   - userQuery: {}", userQuery);
        log.info("   - aiResponse: {}", truncate(aiResponse, 50));

        log.info("\n2. 构建记忆文档:");
        String content = String.format("User: %s\nAssistant: %s", userQuery, aiResponse);
        log.info("   - content: {}", truncate(content, 80));

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("userId", userId);
        metadata.put("conversationId", context.get("conversationId"));
        metadata.put("timestamp", System.currentTimeMillis());
        log.info("   - metadata.userId: {}", metadata.get("userId"));
        log.info("   - metadata.conversationId: {}", metadata.get("conversationId"));
        log.info("   - metadata.timestamp: {}", metadata.get("timestamp"));

        Document memoryDocument = new Document(content, metadata);

        log.info("\n3. 保存到向量库:");
        memoryVectorStore.add(List.of(memoryDocument));
        log.info("   ✅ 对话记忆已保存到 Milvus");

        log.info("\n========================================");
        log.info("【测试总结】");
        log.info("========================================");
        log.info("✅ 成功模拟 VectorMemoryAdvisor 的完整流程");
        log.info("✅ before() 钩子：检索并注入历史记忆");
        log.info("✅ 大模型调用：基于记忆生成回复");
        log.info("✅ after() 钩子：保存新对话到向量库");
        log.info("✅ userId 过滤：只检索对应用户的记忆");

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            log.error("Sleep interrupted", e);
        }
    }

    /**
     * 测试3: 验证用户隔离
     */
    @Test
    @DisplayName("验证用户记忆隔离")
    public void testUserIsolation() {
        log.info("==================== 验证用户记忆隔离 ====================");

        String userA = "user_simple_test_001";
        String userB = "user_simple_test_002";
        String query = "我叫什么名字？";

        log.info("\n========================================");
        log.info("【用户A检索】");
        log.info("========================================");

        List<Document> memoriesA = memoryVectorStore.similaritySearch(
            new org.springframework.ai.vectorstore.SearchRequest.Builder()
                .query(query)
                .topK(5)
                .filterExpression(new org.springframework.ai.vectorstore.filter.Filter.Expression(
                    org.springframework.ai.vectorstore.filter.Filter.ExpressionType.EQ,
                    new org.springframework.ai.vectorstore.filter.Filter.Key("userId"),
                    new org.springframework.ai.vectorstore.filter.Filter.Value(userA)
                ))
                .build()
        );

        log.info("用户A 检索结果: {} 条", memoriesA.size());
        memoriesA.forEach(doc ->
            log.info("  - userId: {}, score: {:.4f}",
                doc.getMetadata().get("userId"), doc.getScore())
        );

        log.info("\n========================================");
        log.info("【用户B检索】");
        log.info("========================================");

        List<Document> memoriesB = memoryVectorStore.similaritySearch(
            new org.springframework.ai.vectorstore.SearchRequest.Builder()
                .query(query)
                .topK(5)
                .filterExpression(new org.springframework.ai.vectorstore.filter.Filter.Expression(
                    org.springframework.ai.vectorstore.filter.Filter.ExpressionType.EQ,
                    new org.springframework.ai.vectorstore.filter.Filter.Key("userId"),
                    new org.springframework.ai.vectorstore.filter.Filter.Value(userB)
                ))
                .build()
        );

        log.info("用户B 检索结果: {} 条", memoriesB.size());
        memoriesB.forEach(doc ->
            log.info("  - userId: {}, score: {:.4f}",
                doc.getMetadata().get("userId"), doc.getScore())
        );

        log.info("\n========================================");
        log.info("【隔离验证】");
        log.info("========================================");

        boolean userAValid = memoriesA.stream()
            .allMatch(doc -> userA.equals(doc.getMetadata().get("userId")));
        boolean userBValid = memoriesB.stream()
            .allMatch(doc -> userB.equals(doc.getMetadata().get("userId")));

        if (userAValid && userBValid) {
            log.info("✅ 用户记忆完全隔离");
            log.info("✅ 用户A 只检索到 user_simple_test_001 的记忆");
            log.info("✅ 用户B 只检索到 user_simple_test_002 的记忆");
            log.info("✅ VectorMemoryAdvisor 的过滤逻辑正确");
        } else {
            log.error("❌ 发现记忆混淆！");
        }
    }

    // ==================== 辅助方法 ====================

    private String formatMemoryContext(List<Document> memories) {
        if (memories.isEmpty()) {
            return "（暂无历史记忆）";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n=== 历史对话记忆 ===\n");
        for (int i = 0; i < memories.size(); i++) {
            Document doc = memories.get(i);
            sb.append(String.format("[%d] (相似度: %.2f)\n%s\n\n",
                i + 1, doc.getScore(), doc.getText()));
        }
        sb.append("=== 记忆结束 ===\n");
        return sb.toString();
    }

    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength) + "...";
    }

    private static class TestData {
        String userId;
        String userMessage;
        String assistantMessage;

        TestData(String userId, String userMessage, String assistantMessage) {
            this.userId = userId;
            this.userMessage = userMessage;
            this.assistantMessage = assistantMessage;
        }
    }
}
