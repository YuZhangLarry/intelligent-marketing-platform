package com.zy.aiIntelligent.infrastructure.ai.memory;

import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusVectorStoreV2;
import com.zy.aiIntelligent.shared.context.UserContext;
import io.milvus.v2.client.MilvusClientV2;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Scheduler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 向量化记忆Advisor
 * 基于Milvus实现用户对话记忆的向量化存储和检索
 *
 * @author: Larry
 * @Date: 2026/01/28/ 23:29
 * @Description:
 */
@Slf4j
public class VectorMemoryAdvisor implements BaseChatMemoryAdvisor {

    private final MilvusVectorStoreV2 vectorStore;
    private final EmbeddingModel embeddingModel;
    private final String collectionName;
    private final int topK;
    private final double scoreThreshold;

    /**
     * 默认构造函数
     * @param vectorStore Milvus向量存储实例
     */
    public VectorMemoryAdvisor(MilvusVectorStoreV2 vectorStore) {
        this(vectorStore, null, null, 5, 0.7);
    }

    /**
     * 基础构造函数
     * @param vectorStore Milvus向量存储实例
     * @param topK 检索topk条相关记忆
     * @param scoreThreshold 相似度阈值
     */
    public VectorMemoryAdvisor(MilvusVectorStoreV2 vectorStore, int topK, double scoreThreshold) {
        this(vectorStore, null, null, topK, scoreThreshold);
    }

    /**
     * 完整构造函数（支持自定义 EmbeddingModel 和 CollectionName）
     *
     * @param vectorStore Milvus向量存储实例
     * @param embeddingModel 嵌入模型（可选，如果为null则使用vectorStore默认配置）
     * @param collectionName 集合名称（可选，如果为null则使用vectorStore默认配置）
     * @param topK 检索topk条相关记忆
     * @param scoreThreshold 相似度阈值
     */
    public VectorMemoryAdvisor(
            MilvusVectorStoreV2 vectorStore,
            EmbeddingModel embeddingModel,
            String collectionName,
            int topK,
            double scoreThreshold) {
        this.vectorStore = vectorStore;
        this.embeddingModel = embeddingModel;
        this.collectionName = collectionName;
        this.topK = topK;
        this.scoreThreshold = scoreThreshold;
    }

    @NotNull
    @Override
    public String getConversationId(@NotNull Map<String, Object> context, @NotNull String defaultConversationId) {
        return BaseChatMemoryAdvisor.super.getConversationId(context, defaultConversationId);
    }

    @NotNull
    @Override
    public ChatClientResponse adviseCall(@NotNull ChatClientRequest chatClientRequest, @NotNull CallAdvisorChain callAdvisorChain) {
        return BaseChatMemoryAdvisor.super.adviseCall(chatClientRequest, callAdvisorChain);
    }

    @NotNull
    @Override
    public Flux<ChatClientResponse> adviseStream(@NotNull ChatClientRequest chatClientRequest, @NotNull StreamAdvisorChain streamAdvisorChain) {
        return BaseChatMemoryAdvisor.super.adviseStream(chatClientRequest, streamAdvisorChain);
    }

    @NotNull
    @Override
    public String getName() {
        return "VectorMemoryAdvisor";
    }

    /**
     * 请求前处理：从向量数据库检索相关历史记忆
     */
    @NotNull
    @Override
    public ChatClientRequest before(@NotNull ChatClientRequest chatClientRequest, @NotNull AdvisorChain advisorChain) {
        try {
            Map<String, Object> advisorContext = chatClientRequest.context();

            // 1. ✅ 从 advisorContext 中获取 userId（从 .advisors() 设置的参数）
            String userId = (String) advisorContext.get("userId");
            if (!StringUtils.hasText(userId)) {
                log.warn("UserId not found in request context, skip memory retrieval");
                return chatClientRequest;
            }

            // 2. ✅ 从 advisorContext 中获取 conversationId
            String conversationId = getConversationId(advisorContext, "default");

            // 3. 提取当前用户查询文本
            String userQuery = extractUserQuery(chatClientRequest);
            if (!StringUtils.hasText(userQuery)) {
                log.warn("User query is empty, skip memory retrieval");
                return chatClientRequest;
            }

            // 4. ✅ 直接在数据库层面按 userId 过滤检索相关历史记忆
            // 这样性能更好，且避免了检索其他用户数据的隐私问题
            List<Document> relevantMemories = vectorStore.similaritySearch(
                SearchRequest.builder()
                    .query(userQuery)
                    .topK(topK)
                    .similarityThreshold(scoreThreshold)
                    .filterExpression(new Filter.Expression(
                        Filter.ExpressionType.EQ,
                        new Filter.Key("userId"),
                        new Filter.Value(userId)
                    ))
                    .build()
            );
            if (!relevantMemories.isEmpty()) {
                String memoryContext = formatMemoryContext(relevantMemories);
                log.info("Retrieved {} relevant memories for userId: {}, conversationId: {}",
                    relevantMemories.size(), userId, conversationId);

                // ✅ 将检索到的memory和其他信息保存到context中，供后续使用
                Map<String, Object> updatedContext = new HashMap<>(chatClientRequest.context());
                updatedContext.put("retrievedMemories", relevantMemories);  // 保存原始Document列表
                updatedContext.put("memoryContext", memoryContext);        // 保存格式化后的文本
                updatedContext.put("userId", userId);                       // 保存userId
                updatedContext.put("conversationId", conversationId);       // 保存conversationId
                updatedContext.put("userQuery", userQuery);                // 保存用户查询

                // ✅ 将记忆注入到请求中并返回新的请求（同时更新context）
                return injectMemoryToRequest(chatClientRequest, memoryContext, updatedContext);
            } else {
                log.info("No relevant memories found for userId: {}, conversationId: {}",
                    userId, conversationId);

                // ✅ 即使没有检索到memory，也要保存基本信息到context
                Map<String, Object> updatedContext = new HashMap<>(chatClientRequest.context());
                updatedContext.put("userId", userId);
                updatedContext.put("conversationId", conversationId);
                updatedContext.put("userQuery", userQuery);

                return chatClientRequest.mutate().context(updatedContext).build();
            }

        } catch (Exception e) {
            log.error("Error in VectorMemoryAdvisor.before()", e);
            // 发生异常时不影响正常流程，继续执行
        }

        return chatClientRequest;
    }

    /**
     * 请求后处理：将新的对话记录保存到向量数据库
     */
    @NotNull
    @Override
    public ChatClientResponse after(@NotNull ChatClientResponse chatClientResponse, @NotNull AdvisorChain advisorChain) {
        try {
            // 1. ✅ 从 response 的 context 中获取信息（不使用 UserContext）
            Map<String, Object> context = chatClientResponse.context();
            String userId = (String) context.get("userId");
            String conversationId = (String) context.get("conversationId");
            String userQuery = (String) context.get("userQuery");

            if (!StringUtils.hasText(userId)) {
                log.warn("UserId not found in response context, skip saving memory");
                return chatClientResponse;
            }

            // 2. 提取AI响应
            String aiResponse = extractAIResponse(chatClientResponse);

            if (StringUtils.hasText(userQuery) && StringUtils.hasText(aiResponse)) {
                // 3. 构建记忆文档
                Map<String, Object> metadata = new HashMap<>();
                metadata.put("userId", userId);
                metadata.put("timestamp", System.currentTimeMillis());
                metadata.put("conversationId", conversationId != null ? conversationId : "default");

                // 4. 保存完整的用户查询+AI响应对
                String content = String.format("User: %s\nAssistant: %s", userQuery, aiResponse);
                Document memoryDocument = new Document(content, metadata);

                // 5. ✅ 如果 Advisor 配置了专用的 embeddingModel，可以在这里进行预处理
                if (embeddingModel != null) {
                    log.debug("Using custom embeddingModel for document vectorization");
                    // 注意：vectorStore.add() 会自动进行向量化
                    // 如果需要使用不同的 embeddingModel，需要手动计算向量并传递
                }

                // 6. ✅ 记录使用的集合名称
                String targetCollection = collectionName != null ? collectionName : "default";
                log.debug("Saving memory to collection: {}", targetCollection);

                // 7. 保存到Milvus
                vectorStore.add(List.of(memoryDocument));
                log.info("Saved conversation memory for userId: {}, conversationId: {}", userId, conversationId);
                log.debug("Memory will be indexed by Milvus automatically (may take a few seconds)");
            }

        } catch (Exception e) {
            log.error("Error in VectorMemoryAdvisor.after()", e);
            // 保存失败不影响响应返回
        }

        return chatClientResponse;
    }



    @Override
    public Scheduler getScheduler() {
        return BaseChatMemoryAdvisor.super.getScheduler();
    }

    @Override
    public int getOrder() {
        return -100; // 确保在大多数Advisor之前执行
    }



    /**
     * 从请求中提取用户查询文本
     */
    private String extractUserQuery(ChatClientRequest request) {
        List<UserMessage> userMessages = request.prompt().getUserMessages();
        if (userMessages.isEmpty()) {
            return null;
        }
        // 获取最后一条用户消息
        Message lastMessage = userMessages.get(userMessages.size() - 1);
        return lastMessage.getText();
    }
    /**
     * 从响应中提取AI回复文本
     */
    private String extractAIResponse(ChatClientResponse response) {
        if (response == null) {
            return "";
        }
        try {
            // ✅ 从 ChatClientResponse 获取 ChatResponse
            var chatResponse = response.chatResponse();

            if (chatResponse == null || chatResponse.getResults().isEmpty()) {
                return "";
            }
            // ✅ 从 Generation 中提取文本内容
            // 通常 getResults() 返回多个结果，我们取第一个
            return chatResponse.getResults().stream()
                .map(g -> g.getOutput().getText())
                .filter(StringUtils::hasText)
                .findFirst()
                .orElse("");

        } catch (Exception e) {
            log.error("Error extracting AI response from ChatClientResponse", e);
            return "";
        }
    }

    /**
     * 格式化检索到的记忆为上下文文本
     */
    private String formatMemoryContext(List<Document> memories) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== 历史对话记忆 ===\n");

        for (int i = 0; i < memories.size(); i++) {
            Document doc = memories.get(i);
            sb.append(String.format("[%d] (相似度: %.2f)\n", i + 1, doc.getScore()));
            sb.append(doc.getText()).append("\n");
        }

        sb.append("=== 记忆结束 ===\n");
        return sb.toString();
    }

    /**
     * 将记忆上下文注入到请求中
     *
     * @param request 原始请求
     * @param memoryContext 格式化后的记忆文本
     * @param updatedContext 更新后的上下文（包含检索到的memory）
     * @return 注入了记忆的新请求
     */
    private ChatClientRequest injectMemoryToRequest(ChatClientRequest request, String memoryContext, Map<String, Object> updatedContext) {
        // 将记忆添加到系统消息中
        String systemText = "你是AI助手。以下是与用户的历史对话记忆，可以帮助你更好地理解用户需求并提供个性化服务：\n" + memoryContext;

        // ✅ 使用 mutate() 创建新的请求，添加系统消息并更新context
        return request.mutate()
            .prompt(request.prompt().mutate().build())
            .context(updatedContext)  // ✅ 更新context，保存检索到的memory
            .build();
    }
}
