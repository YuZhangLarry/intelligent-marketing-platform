package com.zy.aiIntelligent.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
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

    /**
     * 创建 ChatClient Bean
     * 注意：记忆功能通过 ChatService/AgentChatService 中手动加载DB历史实现，
     * enableMemory 标志控制是否加载历史消息
     */
    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        log.info("Creating ChatClient (memory controlled by enableMemory flag)");
        return ChatClient.builder(chatModel)
                .build();
    }

    /**
     * 创建不带记忆功能的 ChatClient
     * 用于 enableMemory=false 的场景
     */
    @Bean
    public ChatClient simpleChatClient(ChatModel chatModel) {
        log.info("Creating simple ChatClient without memory");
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
