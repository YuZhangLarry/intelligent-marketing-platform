package com.zy.aiIntelligent.domain.ai.service;
import cn.dev33.satoken.stp.StpUtil;
import com.zy.aiIntelligent.domain.ai.entities.AiMessage;
import com.zy.aiIntelligent.domain.ai.enums.ChatModelEnum;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import com.zy.aiIntelligent.domain.ai.repositories.AiMessageMapper;
import com.zy.aiIntelligent.domain.ai.entities.ChatBot;
import com.zy.aiIntelligent.domain.ai.vo.ChatRequest;
import com.zy.aiIntelligent.domain.ai.vo.ChatResponse;
import com.zy.aiIntelligent.domain.ai.vo.StreamChunkResponse;
import com.zy.aiIntelligent.shared.context.UserContext;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * AI 聊天服务（整合版）
 * 支持通用对话和营销对话，支持消息持久化
 *
 * @author: Larry
 * @Date: 2026/02/22
 * @Description: 提供 AI 对话功能，支持流式和非流式响应，支持营销场景的消息持久化
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;
    private final ChatClient simpleChatClient;
    private final AiMessageMapper aiMessageMapper;
    private final ChatBotService chatBotService;

    private static final Long SSE_TIMEOUT = 60_000L; // 60秒超时
    private static final int MEMORY_LIMIT = 5; // 历史消息记录数量（最近5条）

    /**
     * 流式聊天专用线程池
     */
    private ThreadPoolTaskExecutor streamExecutor;

    /**
     * 初始化线程池
     */
    @PostConstruct
    public void init() {
        streamExecutor = new ThreadPoolTaskExecutor();
        streamExecutor.setThreadNamePrefix("ai-stream-chat-");
        streamExecutor.setCorePoolSize(5);
        streamExecutor.setMaxPoolSize(20);
        streamExecutor.setQueueCapacity(100);
        streamExecutor.setKeepAliveSeconds(60);
        streamExecutor.setWaitForTasksToCompleteOnShutdown(true);
        streamExecutor.setAwaitTerminationSeconds(10);
        streamExecutor.setDaemon(true);
        streamExecutor.initialize();
        log.info("AI聊天线程池初始化完成");
    }

    /**
     * 销毁线程池
     */
    @PreDestroy
    public void destroy() {
        if (streamExecutor != null) {
            streamExecutor.shutdown();
            log.info("AI聊天线程池已关闭");
        }
    }

    /**
     * 获取当前用户ID（Long类型）
     */
    private Long getCurrentUserId() {
        // 直接使用 Sa-Token 获取登录用户ID
        Object loginId = StpUtil.getLoginId();
        if (loginId == null) {
            throw new IllegalStateException("用户未登录");
        }
        try {
            // Sa-Token 返回的可能是 String 或 Long，统一处理
            if (loginId instanceof String) {
                return Long.valueOf((String) loginId);
            } else if (loginId instanceof Long) {
                return (Long) loginId;
            } else if (loginId instanceof Integer) {
                return ((Integer) loginId).longValue();
            }
            throw new IllegalStateException("不支持的用户ID类型: " + loginId.getClass());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("无效的用户ID: " + loginId);
        }
    }

    /**
     * 普通聊天（非流式）
     *
     * @param request 聊天请求
     * @return 聊天响应
     */
    public ChatResponse chat(ChatRequest request) {
        String conversationId = null;
        try {
            // 获取或生成会话ID
            conversationId = getConversationId(request);

            // 获取当前用户ID
            Long userIdLong = getCurrentUserId();
            String userId = String.valueOf(userIdLong);

            // 设置用户上下文
            setUserContext(conversationId, request.getMessage(), userId);

            // 获取模型枚举
            ChatModelEnum modelEnum = ChatModelEnum.fromCode(request.getModel());

            log.info("开始AI对话，会话ID: {}, 模式: {}, 功能: {}, 用户ID: {}",
                    conversationId, request.getModeType(), request.getFunctionType(), userIdLong);

            // 构建Prompt
            Prompt prompt = buildPrompt(request, userId, conversationId);

            // 执行聊天
            String content = chatClient.prompt(prompt)
                    .call()
                    .content();

            // 如果是营销模式，保存消息到数据库
            if (isMarketingMode(request)) {
                saveMessages(request, conversationId, content);
            }

            log.info("AI对话完成，会话ID: {}, 响应长度: {}", conversationId,
                    content != null ? content.length() : 0);

            // 构建响应
            return ChatResponse.builder()
                    .content(content)
                    .conversationId(conversationId)
                    .model(modelEnum.getCode())
                    .build();

        } catch (Exception e) {
            log.error("AI对话失败: {}", e.getMessage(), e);
            throw new RuntimeException("AI对话失败: " + e.getMessage(), e);
        } finally {
            clearUserContext();
        }
    }

    /**
     * 判断是否为营销模式
     */
    private boolean isMarketingMode(ChatRequest request) {
        return "DIALOGUE".equals(request.getModeType()) && request.getFunctionType() != null;
    }

    /**
     * 保存消息到数据库
     */
    private void saveMessages(ChatRequest request, String conversationId, String aiResponse) {
        try {
            Long userId = getCurrentUserId();
            FunctionType functionType = FunctionType.fromCode(request.getFunctionType());
            String botId = request.getBotId();

            // 保存用户消息
            AiMessage userMsg = new AiMessage();
            userMsg.setUserId(userId);
            userMsg.setBotId(botId);
            userMsg.setModeType(ModeType.DIALOGUE);
            userMsg.setFunctionType(functionType);
            userMsg.setContent(request.getMessage());
            userMsg.setRole(MessageRole.USER);
            userMsg.setTokens(0);
            aiMessageMapper.insert(userMsg);

            // 保存助手消息
            AiMessage assistantMsg = new AiMessage();
            assistantMsg.setUserId(userId);
            assistantMsg.setBotId(botId);
            assistantMsg.setModeType(ModeType.DIALOGUE);
            assistantMsg.setFunctionType(functionType);
            assistantMsg.setContent(aiResponse);
            assistantMsg.setRole(MessageRole.ASSISTANT);
            assistantMsg.setTokens(0);
            aiMessageMapper.insert(assistantMsg);

            log.debug("保存营销消息成功, botId: {}, functionType: {}", botId, functionType);
        } catch (Exception e) {
            log.error("保存营销消息失败", e);
        }
    }

    /**
     * 获取营销对话历史（根据botId+userId）
     */
    private List<AiMessage> getMarketingHistory(String botId, int limit) {
        if (botId == null || botId.isEmpty()) {
            // 如果没有指定botId，使用旧方式获取
            return aiMessageMapper.selectByUserIdAndModeType(
                    getCurrentUserId(),
                    ModeType.DIALOGUE.name(),
                    limit
            );
        }
        // 使用 botId + userId 获取历史消息
        return aiMessageMapper.selectRecentByUserIdAndBotId(
                getCurrentUserId(),
                botId,
                limit
        );
    }

    /**
     * 构建系统提示词
     */
    private String buildSystemPrompt(FunctionType functionType) {
        return switch (functionType) {
            case STRATEGY_ANALYSIS ->
                "你是一位资深的营销策略分析专家。你擅长分析现有产品的市场定位、竞争环境和目标受众，" +
                        "为用户提供专业的营销策略建议。请基于用户提供的产品信息进行深入分析，" +
                        "并提供可执行的策略建议。";
            case CONSULTANT ->
                "你是一位经验丰富的营销咨询顾问。你拥有跨行业的营销经验，能够为用户提供创意想法、" +
                        "市场趋势分析、品牌策略建议等专业咨询服务。请以专业、友好的方式回答用户的问题，" +
                        "并提供有价值的洞察和建议。";
            default -> "你是一位专业的AI营销助手，乐于帮助用户解决各种营销相关问题。";
        };
    }

    /**
     * 构建Prompt（营销模式带历史记录）
     * 使用 botId + userId 获取最近5条历史消息
     */
    private Prompt buildMarketingPrompt(ChatRequest request, String userId, String conversationId) {
        List<Message> messages = new ArrayList<>();

        // 获取机器人信息
        String botId = request.getBotId();
        ChatBot bot = null;
        if (botId != null && !botId.isEmpty()) {
            bot = chatBotService.getBotByBotId(botId);
        }

        // 添加系统提示（优先使用机器人的systemPrompt）
        String systemPrompt = (bot != null && bot.getSystemPrompt() != null && !bot.getSystemPrompt().isEmpty())
                ? bot.getSystemPrompt()
                : buildSystemPrompt(FunctionType.fromCode(request.getFunctionType()));
        messages.add(new SystemMessage(systemPrompt));

        // 添加历史消息（最近5条）
        List<AiMessage> history = getMarketingHistory(botId, MEMORY_LIMIT);
        for (AiMessage msg : history) {
            if (msg.getRole() == MessageRole.USER) {
                messages.add(new UserMessage(msg.getContent()));
            } else {
                messages.add(new org.springframework.ai.chat.messages.AssistantMessage(msg.getContent()));
            }
        }

        // 添加当前用户消息
        messages.add(new UserMessage(request.getMessage()));

        return new Prompt(messages);
    }

    /**
     * 流式聊天（SSE）
     *
     * @param request 聊天请求
     * @return SSE Emitter
     */
    public SseEmitter streamChat(ChatRequest request) {
        // 获取或生成会话ID
        String conversationId = getConversationId(request);

        // 获取当前用户ID
        Long userIdLong = getCurrentUserId();
        String userId = String.valueOf(userIdLong);

        // 获取模型枚举
        ChatModelEnum modelEnum = ChatModelEnum.fromCode(request.getModel());

        log.info("开始AI流式对话，会话ID: {}, 模式: {}, 功能: {}, 用户ID: {}",
                conversationId, request.getModeType(), request.getFunctionType(), userId);

        // 创建SSE发射器
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        // 提交到线程池异步处理
        streamExecutor.execute(() -> doStreamChat(emitter, request, conversationId, userId, modelEnum));

        return emitter;
    }

    /**
     * 执行流式聊天
     */
    private void doStreamChat(SseEmitter emitter, ChatRequest request,
                              String conversationId, String userId, ChatModelEnum modelEnum) {

        try {
            // 设置用户上下文
            setUserContext(conversationId, request.getMessage(), userId);

            // 根据是否启用记忆选择客户端
            ChatClient client = chooseClient(request);

            // 构建Prompt
            Prompt prompt = buildPrompt(request, userId, conversationId);

            // 获取Flux流
            Flux<String> flux = client.prompt(prompt)
                    .stream()
                    .content();

            // 用于累积内容
            final StringBuilder contentBuilder = new StringBuilder();
            final AtomicBoolean completed = new AtomicBoolean(false);

            // 订阅并处理流
            flux.subscribe(
                    // onNext: 处理每个chunk
                    chunk -> {
                        try {
                            contentBuilder.append(chunk);
                            StreamChunkResponse response = StreamChunkResponse.content(chunk);
                            emitter.send(SseEmitter.event()
                                    .data(response)
                                    .name("message"));
                        } catch (IOException e) {
                            log.error("发送SSE消息失败: {}", e.getMessage());
                            emitter.completeWithError(e);
                        }
                    },
                    // onError: 处理错误
                    error -> {
                        log.error("流式聊天出错，会话ID: {}, 错误: {}", conversationId, error.getMessage(), error);
                        if (completed.compareAndSet(false, true)) {
                            try {
                                emitter.send(SseEmitter.event()
                                        .data(StreamChunkResponse.error(error.getMessage()))
                                        .name("error"));
                            } catch (IOException e) {
                                log.error("发送错误消息失败: {}", e.getMessage());
                            }
                            emitter.completeWithError(error);
                            clearUserContext();
                        }
                    },
                    // onComplete: 完成时发送结束标记
                    () -> {
                        if (completed.compareAndSet(false, true)) {
                            try {
                                log.info("流式聊天完成，会话ID: {}, 总长度: {}",
                                        conversationId, contentBuilder.length());

                                // 如果是营销模式，保存完整回复
                                if (isMarketingMode(request)) {
                                    saveMessages(request, conversationId, contentBuilder.toString());
                                }

                                emitter.send(SseEmitter.event()
                                        .data(StreamChunkResponse.end(conversationId))
                                        .name("end"));
                                emitter.complete();
                            } catch (IOException e) {
                                log.error("发送结束消息失败: {}", e.getMessage());
                                emitter.complete();
                            } finally {
                                clearUserContext();
                            }
                        }
                    }
            );

        } catch (Exception e) {
            log.error("流式聊天异常，会话ID: {}, 错误: {}", conversationId, e.getMessage(), e);
            try {
                emitter.send(SseEmitter.event()
                        .data(StreamChunkResponse.error(e.getMessage()))
                        .name("error"));
            } catch (IOException ioException) {
                log.error("发送异常消息失败: {}", ioException.getMessage());
            }
            emitter.completeWithError(e);
            clearUserContext();
        }
    }

    /**
     * 构建Prompt
     */
    private Prompt buildPrompt(ChatRequest request, String userId, String conversationId) {
        List<Message> messages = new ArrayList<>();

        // 营销模式使用专门的Prompt构建逻辑
        if (isMarketingMode(request)) {
            return buildMarketingPrompt(request, userId, conversationId);
        }

        // 通用模式
        if (StringUtils.hasText(request.getSystemPrompt())) {
            messages.add(new SystemMessage(request.getSystemPrompt()));
        }
        messages.add(new UserMessage(request.getMessage()));

        return new Prompt(messages);
    }

    /**
     * 选择合适的 ChatClient
     * 如果启用记忆则使用带 Advisor 的 ChatClient
     */
    private ChatClient chooseClient(ChatRequest request) {
        // 如果明确指定不启用记忆，使用简单客户端
        if (request.getEnableMemory() != null && !request.getEnableMemory()) {
            return simpleChatClient;
        }
        // 默认使用带记忆的客户端
        return chatClient;
    }

    /**
     * 获取当前登录用户ID（兼容性）
     */
    private String getCurrentUserIdStr() {
        try {
            if (StpUtil.isLogin()) {
                return String.valueOf(StpUtil.getLoginIdAsLong());
            }
        } catch (Exception e) {
            log.debug("获取用户ID失败，使用匿名用户: {}", e.getMessage());
        }
        return "anonymous";
    }

    /**
     * 获取或生成会话ID
     */
    private String getConversationId(ChatRequest request) {
        if (StringUtils.hasText(request.getConversationId())) {
            return request.getConversationId();
        }
        return "conv_" + UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 设置用户上下文
     */
    private void setUserContext(String conversationId, String message, String userId) {
        UserContext.setUserId(userId);
        UserContext.setConversationId(conversationId);
        UserContext.setUserQuery(message);
    }

    /**
     * 清除用户上下文
     */
    private void clearUserContext() {
        UserContext.clear();
    }

    /**
     * 截断消息用于日志
     */
    private String truncateMessage(String message) {
        if (message == null) {
            return "";
        }
        int maxLength = 50;
        if (message.length() <= maxLength) {
            return message;
        }
        return message.substring(0, maxLength) + "...";
    }

    /**
     * 清除指定会话的记忆
     *
     * @param conversationId 会话ID
     */
    public void clearConversation(String conversationId) {
        log.info("清除会话记忆，会话ID: {}", conversationId);
        // TODO: 实现清除记忆的逻辑
    }

    /**
     * 获取对话历史
     *
     * @param functionType 功能类型
     * @param limit        限制数量
     * @return 消息列表
     */
    public List<AiMessage> getHistoryMessages(String functionType, int limit) {
        return getMarketingHistory(null, limit);
    }

    /**
     * 根据botId获取对话历史
     *
     * @param botId 机器人ID
     * @param limit 限制数量
     * @return 消息列表
     */
    public List<AiMessage> getHistoryMessagesByBotId(String botId, int limit) {
        return getMarketingHistory(botId, limit);
    }

    /**
     * 清除对话历史
     *
     * @param functionType 功能类型
     * @return 清除的消息数量
     */
    public int clearHistory(String functionType) {
        List<AiMessage> messages = getMarketingHistory(null, 1000);
        int count = 0;
        for (AiMessage message : messages) {
            aiMessageMapper.deleteById(message.getId());
            count++;
        }
        log.info("清除对话历史成功, functionType: {}, count: {}", functionType, count);
        return count;
    }
}
