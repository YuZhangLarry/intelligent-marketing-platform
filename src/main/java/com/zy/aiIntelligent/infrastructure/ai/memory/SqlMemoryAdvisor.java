package com.zy.aiIntelligent.infrastructure.ai.memory;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Scheduler;

import java.util.Map;

/**
 * SQL记忆顾问 - 管理对话上下文记忆
 * 基础设施层 - 负责持久化聊天记忆
 *
 * @author Larry
 */
@Component
public class SqlMemoryAdvisor implements BaseChatMemoryAdvisor {

    @Override
    public String getConversationId(Map<String, Object> context, String defaultConversationId) {
        return BaseChatMemoryAdvisor.super.getConversationId(context, defaultConversationId);
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        return BaseChatMemoryAdvisor.super.adviseCall(chatClientRequest, callAdvisorChain);
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain) {
        return BaseChatMemoryAdvisor.super.adviseStream(chatClientRequest, streamAdvisorChain);
    }

    @Override
    public String getName() {
        return BaseChatMemoryAdvisor.super.getName();
    }

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        // TODO: 实现从数据库加载历史记忆
        return chatClientRequest;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        // TODO: 实现保存对话记录到数据库
        return chatClientResponse;
    }

    @Override
    public Scheduler getScheduler() {
        return BaseChatMemoryAdvisor.super.getScheduler();
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
