package com.zy.aiIntelligent.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import com.zy.aiIntelligent.infrastructure.ai.memory.VectorMemoryAdvisor;
import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusCollectionInitializer;
import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusVectorStoreV2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ChatClient 配置类
 * 负责创建和配置 ChatClient 及相关 Bean
 *
 * @author: Larry
 * @Date: 2026/01/29
 * @Description:
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class ChatClientConfig {

    @Value("${spring.ai.dashscope.api-key:}")
    private String dashscopeApiKey;

    /**
     * 创建 ChatClient Bean（带向量记忆Advisor）
     * 默认配置的 ChatClient，包含记忆功能
     */
    @Bean
    public ChatClient chatClient(ChatModel chatModel, VectorMemoryAdvisor vectorMemoryAdvisor) {
        log.info("Creating ChatClient with VectorMemoryAdvisor");
        return ChatClient.builder(chatModel)
                .defaultAdvisors(vectorMemoryAdvisor)
                .build();
    }

    /**
     * 创建不带 Advisor 的基础 ChatClient
     * 用于不需要记忆功能的场景
     */
    @Bean
    public ChatClient simpleChatClient(ChatModel chatModel) {
        log.info("Creating simple ChatClient without advisors");
        return ChatClient.builder(chatModel).build();
    }

    /**
     * 创建 ChatClient.Builder Bean
     * 用于在 Service 中动态创建自定义配置的 ChatClient
     */
    @Bean
    public ChatClient.Builder chatClientBuilder(ChatModel chatModel) {
        log.info("Creating ChatClient.Builder bean");
        return ChatClient.builder(chatModel);
    }

    /**
     * 导出 ChatModel Bean
     * Spring AI Alibaba 自动配置已经创建了 ChatModel，
     * 这里不需要额外定义，只是供其他地方注入使用
     */
}
