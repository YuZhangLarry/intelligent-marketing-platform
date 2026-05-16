package com.zy.aiIntelligent.infrastructure.ai.memory;

import com.zy.aiIntelligent.domain.ai.entities.AiMessage;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import com.zy.aiIntelligent.domain.ai.repositories.AiMessageMapper;
import com.zy.aiIntelligent.shared.context.UserContext;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Scheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * SQL记忆顾问 - 管理对话上下文记忆
 * 基础设施层 - 负责持久化聊天记忆
 *
 * @author Larry
 */
@Slf4j
@Component
public class SqlMemoryAdvisor implements BaseChatMemoryAdvisor {

    @Resource
    private AiMessageMapper aiMessageMapper;

    private static final int MEMORY_LIMIT = 10; // 加载最近10条历史消息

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
        return "SqlMemoryAdvisor";
    }

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        try {
            Map<String, Object> context = chatClientRequest.context();

            // 从上下文中获取用户ID和会话ID
            String userIdStr = (String) context.get("userId");
            String conversationId = (String) context.get("conversationId");

            if (!StringUtils.hasText(userIdStr)) {
                log.debug("UserId not found in context, skip loading memory");
                return chatClientRequest;
            }

            Long userId = Long.valueOf(userIdStr);

            // 从上下文获取botId和modeType，用于按机器人/模式筛选历史
            String botId = (String) context.get("botId");
            String modeTypeStr = (String) context.get("modeType");
            ModeType modeType = (modeTypeStr != null && !modeTypeStr.isEmpty())
                    ? ModeType.valueOf(modeTypeStr) : null;

            // 构建查询条件：按userId查询，可选按botId和modeType筛选
            var queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiMessage>()
                    .eq(AiMessage::getUserId, userId);
            if (botId != null && !botId.isEmpty()) {
                queryWrapper.eq(AiMessage::getBotId, botId);
            }
            if (modeType != null) {
                queryWrapper.eq(AiMessage::getModeType, modeType);
            }
            queryWrapper.orderByDesc(AiMessage::getCreatedAt)
                    .last("LIMIT " + MEMORY_LIMIT);

            // 从数据库加载历史消息
            List<AiMessage> historyMessages = aiMessageMapper.selectList(queryWrapper);

            if (!historyMessages.isEmpty()) {
                // 反转顺序，使消息按时间正序排列
                java.util.Collections.reverse(historyMessages);

                // 构建历史消息列表
                List<Message> memoryMessages = new ArrayList<>();
                for (AiMessage aiMessage : historyMessages) {
                    if (aiMessage.getRole() == MessageRole.USER) {
                        memoryMessages.add(new UserMessage(aiMessage.getContent()));
                    } else {
                        memoryMessages.add(new AssistantMessage(aiMessage.getContent()));
                    }
                }

                // 将历史消息添加到请求的 prompt 中
                if (!memoryMessages.isEmpty()) {
                    log.debug("Loaded {} history messages for userId: {}", memoryMessages.size(), userId);

                    // 创建新的 messages 列表，包含历史消息
                    List<Message> allMessages = new ArrayList<>();
                    allMessages.addAll(memoryMessages);

                    // 添加当前用户消息（从context中获取）
                    String userQuery = (String) context.get("userQuery");
                    if (StringUtils.hasText(userQuery)) {
                        allMessages.add(new UserMessage(userQuery));
                    }

                    // 创建新的 prompt
                    Prompt newPrompt = new Prompt(allMessages);

                    return chatClientRequest.mutate()
                            .prompt(newPrompt)
                            .context(context)
                            .build();
                }
            }

        } catch (Exception e) {
            log.error("Error loading history from database", e);
            // 发生错误时不影响正常流程
        }

        return chatClientRequest;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        try {
            Map<String, Object> context = chatClientResponse.context();

            String userIdStr = (String) context.get("userId");
            String userQuery = (String) context.get("userQuery");
            String conversationId = (String) context.get("conversationId");

            if (!StringUtils.hasText(userIdStr) || !StringUtils.hasText(userQuery)) {
                log.debug("UserId or userQuery not found in context, skip saving memory");
                return chatClientResponse;
            }

            Long userId = Long.valueOf(userIdStr);

            // 提取AI响应
            String aiResponse = extractAIResponse(chatClientResponse);

            if (StringUtils.hasText(aiResponse)) {
                // 从上下文获取botId和modeType
                String botId = (String) context.get("botId");
                String modeTypeStr = (String) context.get("modeType");
                ModeType modeType = ModeType.DIALOGUE;
                if (modeTypeStr != null && !modeTypeStr.isEmpty()) {
                    try {
                        modeType = ModeType.valueOf(modeTypeStr);
                    } catch (IllegalArgumentException e) {
                        log.warn("Unknown modeType: {}, fallback to DIALOGUE", modeTypeStr);
                    }
                }

                // 保存用户消息
                AiMessage userMsg = new AiMessage();
                userMsg.setUserId(userId);
                userMsg.setBotId(botId);
                userMsg.setContent(userQuery);
                userMsg.setRole(MessageRole.USER);
                userMsg.setModeType(modeType);
                userMsg.setTokens(0);
                userMsg.setDeleted(false);
                aiMessageMapper.insert(userMsg);

                // 保存助手消息
                AiMessage assistantMsg = new AiMessage();
                assistantMsg.setUserId(userId);
                assistantMsg.setBotId(botId);
                assistantMsg.setContent(aiResponse);
                assistantMsg.setRole(MessageRole.ASSISTANT);
                assistantMsg.setModeType(modeType);
                assistantMsg.setTokens(0);
                assistantMsg.setDeleted(false);
                aiMessageMapper.insert(assistantMsg);

                log.debug("Saved conversation to database, userId: {}, botId: {}, modeType: {}", userId, botId, modeType);
            }

        } catch (Exception e) {
            log.error("Error saving conversation to database", e);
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
        return -90; // 在 VectorMemoryAdvisor 之后执行
    }

    /**
     * 从响应中提取AI回复文本
     */
    private String extractAIResponse(ChatClientResponse response) {
        if (response == null) {
            return "";
        }
        try {
            var chatResponse = response.chatResponse();

            if (chatResponse == null || chatResponse.getResults().isEmpty()) {
                return "";
            }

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
}
