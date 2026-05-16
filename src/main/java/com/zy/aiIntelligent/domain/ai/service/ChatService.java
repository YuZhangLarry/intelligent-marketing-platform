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
// import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusVectorStoreV2;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestChain;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestContext;
import com.zy.aiIntelligent.shared.context.UserContext;
import com.zy.aiIntelligent.shared.exception.BusinessException;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Qualifier;

import com.alibaba.cloud.ai.graph.OverAllState;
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
public class ChatService {

    private final ChatClient chatClient;
    private final ChatClient simpleChatClient;
    private final AiMessageMapper aiMessageMapper;
    private final ChatBotService chatBotService;
    private final com.zy.aiIntelligent.domain.ai.services.agent.MarketingStrategyAgent marketingStrategyAgent;
    private final AiRequestChain aiRequestChain;

    /**
     * SSE 专用的紧凑型 ObjectMapper（使用构造函数注入）
     */
    private final ObjectMapper sseObjectMapper;

    private static final Long SSE_TIMEOUT = 60_000L; // 60秒超时
    private static final int MEMORY_LIMIT = 5; // 历史消息记录数量（最近5条）

    /**
     * 流式聊天专用线程池
     */
    private ThreadPoolTaskExecutor streamExecutor;

    /**
     * 构造函数 - 手动编写以支持 @Qualifier
     */
    public ChatService(
            ChatClient chatClient,
            ChatClient simpleChatClient,
            AiMessageMapper aiMessageMapper,
            ChatBotService chatBotService,
            com.zy.aiIntelligent.domain.ai.services.agent.MarketingStrategyAgent marketingStrategyAgent,
            AiRequestChain aiRequestChain,
            @Qualifier("sseObjectMapper") ObjectMapper sseObjectMapper) {
        this.chatClient = chatClient;
        this.simpleChatClient = simpleChatClient;
        this.aiMessageMapper = aiMessageMapper;
        this.chatBotService = chatBotService;
        this.marketingStrategyAgent = marketingStrategyAgent;
        this.aiRequestChain = aiRequestChain;
        this.sseObjectMapper = sseObjectMapper;
    }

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

            // 违禁词检查 + 积分扣除（责任链）
            int chatCost = 1; // 默认值，用于构建提示信息
            aiRequestChain.execute(AiRequestContext.builder()
                    .userId(userIdLong)
                    .content(request.getMessage())
                    .pointsConfigKey("ai.chat_cost_per_request")
                    .defaultPointsCost(chatCost)
                    .pointsSource(com.zy.aiIntelligent.domain.points.enums.PointsSource.AI_CHAT)
                    .refId(conversationId)
                    .refType("CHAT")
                    .insufficientMessage("积分不足，每次对话需要%d积分，请先充值")
                    .remarkTemplate("AI对话消耗%d积分")
                    .build());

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
        return ("DIALOGUE".equals(request.getModeType()) || "AGENT".equals(request.getModeType())) && request.getFunctionType() != null;
    }

    /**
     * 保存消息到数据库
     */
    private void saveMessages(ChatRequest request, String conversationId, String aiResponse, Long userId) {
        try {
            FunctionType functionType = FunctionType.fromCode(request.getFunctionType());
            String botId = request.getBotId();

            // 确定ModeType
            ModeType modeType = ModeType.DIALOGUE;
            if ("AGENT".equals(request.getModeType())) {
                modeType = ModeType.AGENT;
            }

            // 保存用户消息
            AiMessage userMsg = new AiMessage();
            userMsg.setUserId(userId);
            userMsg.setBotId(botId);
            userMsg.setModeType(modeType);
            userMsg.setFunctionType(functionType);
            userMsg.setContent(request.getMessage());
            userMsg.setRole(MessageRole.USER);
            userMsg.setTokens(0);
            aiMessageMapper.insert(userMsg);

            // 保存助手消息
            AiMessage assistantMsg = new AiMessage();
            assistantMsg.setUserId(userId);
            assistantMsg.setBotId(botId);
            assistantMsg.setModeType(modeType);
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
     * 保存消息到数据库（使用当前登录用户）
     */
    private void saveMessages(ChatRequest request, String conversationId, String aiResponse) {
        saveMessages(request, conversationId, aiResponse, getCurrentUserId());
    }

    /**
     * 获取营销对话历史（根据botId+userId）
     * 每个bot有独立的历史消息，按时间正序返回
     */
    private List<AiMessage> getMarketingHistory(String botId, Long userId, int limit) {
        if (botId == null || botId.isEmpty()) {
            log.warn("getMarketingHistory: botId为空，将返回空列表");
            return new java.util.ArrayList<>();
        }
        // 使用 botId + userId 获取最近N条历史消息（DB返回倒序，反转为正序）
        log.info("获取bot历史消息，userId: {}, botId: {}, limit: {}", userId, botId, limit);
        List<AiMessage> messages = aiMessageMapper.selectRecentByUserIdAndBotId(
                userId,
                botId,
                limit
        );
        java.util.Collections.reverse(messages);
        return messages;
    }

    /**
     * 获取营销对话历史（根据botId+userId）- 使用当前登录用户
     */
    private List<AiMessage> getMarketingHistory(String botId, int limit) {
        return getMarketingHistory(botId, getCurrentUserId(), limit);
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
     * 使用 botId + userId 获取最近5条历史消息，每个bot有独立的历史
     */
    private Prompt buildMarketingPrompt(ChatRequest request, String userId, String conversationId, Long userIdLong) {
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

        // 添加历史消息（最近5条）- 按 botId 获取，每个bot有独立的历史
        // 仅当enableMemory不为false时加载历史（默认启用记忆）
        boolean loadHistory = request.getEnableMemory() == null || request.getEnableMemory();
        if (loadHistory) {
            List<AiMessage> history;
            if (botId != null && !botId.isEmpty()) {
                // 有 botId 时，按 botId + userId 查询（该bot的独立历史）
                history = aiMessageMapper.selectRecentByUserIdAndBotId(userIdLong, botId, MEMORY_LIMIT);
            } else {
                // 没有 botId 时，按 functionType + userId 查询（同功能类型的共享历史）
                String functionType = request.getFunctionType();
                history = aiMessageMapper.selectRecentByUserIdAndFunctionType(userIdLong, functionType, MEMORY_LIMIT);
            }
            for (AiMessage msg : history) {
                if (msg.getRole() == MessageRole.USER) {
                    messages.add(new UserMessage(msg.getContent()));
                } else {
                    messages.add(new org.springframework.ai.chat.messages.AssistantMessage(msg.getContent()));
                }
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
        streamExecutor.execute(() -> doStreamChat(emitter, request, conversationId, userId, userIdLong, modelEnum));

        return emitter;
    }

    /**
     * 执行流式聊天
     */
    private void doStreamChat(SseEmitter emitter, ChatRequest request,
                              String conversationId, String userId, Long userIdLong, ChatModelEnum modelEnum) {

        try {
            log.info("doStreamChat - 原始消息: '{}', modeType: '{}', functionType: '{}'",
                    request.getMessage(), request.getModeType(), request.getFunctionType());

            // 违禁词检查 + 积分扣除（责任链）
            try {
                aiRequestChain.execute(AiRequestContext.builder()
                        .userId(userIdLong)
                        .content(request.getMessage())
                        .pointsConfigKey("ai.chat_cost_per_request")
                        .defaultPointsCost(1)
                        .pointsSource(com.zy.aiIntelligent.domain.points.enums.PointsSource.AI_CHAT)
                        .refId(conversationId)
                        .refType("CHAT")
                        .insufficientMessage("积分不足，每次对话需要%d积分，请先充值")
                        .remarkTemplate("AI对话消耗%d积分")
                        .build());
            } catch (BusinessException e) {
                sendSseEvent(emitter, StreamChunkResponse.error(e.getMessage()), "error");
                emitter.complete();
                return;
            }

            // 设置用户上下文
            setUserContext(conversationId, request.getMessage(), userId);

            // 判断是否为 Agent 模式
            boolean isAgentMode = "AGENT".equals(request.getModeType());
            if (isAgentMode) {
                doAgentStreamChat(emitter, request, conversationId, userId, userIdLong);
                return;
            }

            // 根据是否启用记忆选择客户端
            ChatClient client = chooseClient(request);

            // 构建Prompt - 使用主线程捕获的 userIdLong 避免在 worker 线程调用 StpUtil
            Prompt prompt = buildPrompt(request, userId, conversationId, userIdLong);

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
                            sendSseEvent(emitter, response, "message");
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
                                sendSseEvent(emitter, StreamChunkResponse.error(error.getMessage()), "error");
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

                                // 如果是营销模式，保存完整回复 - 使用主线程捕获的 userIdLong
                                if (isMarketingMode(request)) {
                                    saveMessages(request, conversationId, contentBuilder.toString(), userIdLong);
                                }

                                sendSseEvent(emitter, StreamChunkResponse.end(conversationId), "end");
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
                sendSseEvent(emitter, StreamChunkResponse.error(e.getMessage()), "error");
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
    private Prompt buildPrompt(ChatRequest request, String userId, String conversationId, Long userIdLong) {
        List<Message> messages = new ArrayList<>();

        // 营销模式使用专门的Prompt构建逻辑
        if (isMarketingMode(request)) {
            return buildMarketingPrompt(request, userId, conversationId, userIdLong);
        }

        // 通用模式
        if (StringUtils.hasText(request.getSystemPrompt())) {
            messages.add(new SystemMessage(request.getSystemPrompt()));
        }

        // 加载历史消息（仅当enableMemory不为false时）
        boolean loadHistory = request.getEnableMemory() == null || request.getEnableMemory();
        if (loadHistory) {
            String botId = request.getBotId();
            if (botId != null && !botId.isEmpty()) {
                List<AiMessage> history = aiMessageMapper.selectRecentByUserIdAndBotId(
                        userIdLong, botId, MEMORY_LIMIT);
                for (AiMessage msg : history) {
                    if (msg.getRole() == MessageRole.USER) {
                        messages.add(new UserMessage(msg.getContent()));
                    } else {
                        messages.add(new org.springframework.ai.chat.messages.AssistantMessage(msg.getContent()));
                    }
                }
            }
        }

        messages.add(new UserMessage(request.getMessage()));

        return new Prompt(messages);
    }

    /**
     * 构建Prompt（兼容旧方法签名）
     */
    private Prompt buildPrompt(ChatRequest request, String userId, String conversationId) {
        return buildPrompt(request, userId, conversationId, getCurrentUserId());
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
     * 从向量数据库中删除该会话的所有记忆
     *
     * @param conversationId 会话ID
     */
    public void clearConversation(String conversationId) {
        log.info("清除会话记忆，会话ID: {}（向量库已禁用，跳过）", conversationId);
    }

    /**
     * 获取对话历史（按功能类型）
     * 该接口用于按功能类型查询历史（兼容旧接口）
     *
     * @param functionType 功能类型
     * @param limit        限制数量
     * @return 消息列表
     */
    public List<AiMessage> getHistoryMessages(String functionType, int limit) {
        Long userId = getCurrentUserId();
        // 按 functionType 查询（该接口设计为按功能类型共享历史）
        return aiMessageMapper.selectRecentByUserIdAndFunctionType(userId, functionType, limit);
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
        Long userId = getCurrentUserId();
        // 按functionType查询并删除（该功能类型下所有bot的历史）
        List<AiMessage> messages = aiMessageMapper.selectRecentByUserIdAndFunctionType(userId, functionType, 1000);
        int count = 0;
        for (AiMessage message : messages) {
            aiMessageMapper.deleteById(message.getId());
            count++;
        }
        log.info("清除对话历史成功, functionType: {}, count: {}", functionType, count);
        return count;
    }

    /**
     * 清除指定bot的对话历史
     *
     * @param botId 机器人ID
     * @return 清除的消息数量
     */
    public int clearHistoryByBotId(String botId) {
        Long userId = getCurrentUserId();
        // 按botId查询并删除（该bot的独立历史）
        List<AiMessage> messages = aiMessageMapper.selectRecentByUserIdAndBotId(userId, botId, 1000);
        int count = 0;
        for (AiMessage message : messages) {
            aiMessageMapper.deleteById(message.getId());
            count++;
        }
        log.info("清除bot对话历史成功, botId: {}, count: {}", botId, count);
        return count;
    }

    /**
     * Agent 模式流式聊天
     * 调用Graph工作流，发送思考步骤到前端
     */
    private void doAgentStreamChat(SseEmitter emitter, ChatRequest request,
                                    String conversationId, String userId, Long userIdLong) {
        try {
            // 根据功能类型选择处理方式
            String functionType = request.getFunctionType();
            boolean isMarketingAssistant = "MARKETING_ASSISTANT".equals(functionType) ||
                                           "MATERIAL_OPTIMIZE".equals(functionType) ||
                                           "STRATEGY_ANALYSIS".equals(functionType) ||
                                           "CONSULTANT".equals(functionType);

            if (isMarketingAssistant) {
                // 使用营销策略Agent工作流
                executeMarketingAgentWorkflow(emitter, request, conversationId, userId, userIdLong);
            } else {
                // 其他Agent模式使用简化流程
                executeSimpleAgentWorkflow(emitter, request, conversationId, userId, userIdLong);
            }

        } catch (Exception e) {
            log.error("Agent流式聊天异常，会话ID: {}, 错误: {}", conversationId, e.getMessage(), e);
            try {
                sendSseEvent(emitter, StreamChunkResponse.error(e.getMessage()), "error");
            } catch (IOException ioException) {
                log.error("发送异常消息失败: {}", ioException.getMessage());
            }
            emitter.completeWithError(e);
        } finally {
            clearUserContext();
        }
    }

    /**
     * 执行营销策略Agent工作流（使用Graph）
     */
    private void executeMarketingAgentWorkflow(SseEmitter emitter, ChatRequest request,
                                                String conversationId, String userId, Long userIdLong) throws Exception {
        log.info("执行营销策略Agent工作流，功能类型: {}", request.getFunctionType());

        // 1. 发送开始思考
        sendThinkingStep(emitter, 0, "开始分析", "正在理解您的需求...");

        // 2. 编译graph
        var compiledGraph = marketingStrategyAgent.runMarketingStrategyAssistant();

        // 3. 准备初始状态
        Map<String, Object> initialState = new HashMap<>();

        // 3.1 加载对话历史并构建上下文
        String botId = request.getBotId();
        String enhancedInput = request.getMessage();
        if (botId != null && !botId.isEmpty()) {
            try {
                List<AiMessage> history = aiMessageMapper.selectRecentByUserIdAndBotId(
                        userIdLong, botId, MEMORY_LIMIT);
                if (!history.isEmpty()) {
                    // 构建对话历史文本
                    StringBuilder historyText = new StringBuilder();
                    historyText.append("[对话历史]\n");
                    for (AiMessage msg : history) {
                        String roleLabel = msg.getRole() == MessageRole.USER ? "用户" : "助手";
                        historyText.append(roleLabel).append(": ").append(msg.getContent()).append("\n");
                    }
                    historyText.append("---\n[当前消息]\n");
                    enhancedInput = historyText.toString() + request.getMessage();

                    // 同时保存历史记录列表供节点使用
                    List<Map<String, String>> historyList = new ArrayList<>();
                    for (AiMessage msg : history) {
                        Map<String, String> item = new HashMap<>();
                        item.put("role", msg.getRole().name());
                        item.put("content", msg.getContent());
                        historyList.add(item);
                    }
                    initialState.put("conversation_history", historyList);
                    log.info("加载了{}条历史消息到Agent工作流", history.size());
                }
            } catch (Exception e) {
                log.warn("加载历史消息失败，继续无历史模式: {}", e.getMessage());
            }
        }
        initialState.put("input", enhancedInput);

        // 如果有已收集的信息（补充信息回传），加入到初始状态中
        if (request.getCollectedInfo() != null && !request.getCollectedInfo().isEmpty()) {
            initialState.putAll(request.getCollectedInfo());
            initialState.put("is_follow_up", true);
            log.info("使用已收集的信息作为补充: {}", request.getCollectedInfo().keySet());
        }

        // 4. 发送信息提取思考步骤
        sendThinkingStep(emitter, 1, "信息提取", "正在分析并提取产品信息...");

        // 5. 执行graph
        var finalStateOptional = compiledGraph.invoke(initialState);

        // 检查是否有结果
        if (finalStateOptional.isEmpty()) {
            sendSseEvent(emitter, StreamChunkResponse.error("工作流执行失败"), "error");
            emitter.complete();
            return;
        }

        OverAllState finalState = finalStateOptional.get();

        // 6. 检查是否需要更多信息
        if (marketingStrategyAgent.isNeedMoreInfo(finalState)) {
            String promptMessage = marketingStrategyAgent.getPromptMessage(finalState);
            Map<String, Object> extractedInfo = marketingStrategyAgent.getExtractedInfoState(finalState);

            // 发送需要更多信息的通知
            sendThinkingStep(emitter, 2, "需要补充信息", "信息不完整，请补充以下内容");
            sendThinkingCompleted(emitter);

            // 构建缺失字段列表
            List<String> missingFields = new ArrayList<>();
            if (extractedInfo != null) {
                String[] fields = {"product_name", "company_name", "industry", "target_audience", "marketing_goal"};
                for (String field : fields) {
                    Object value = extractedInfo.get(field);
                    if (value == null || value.toString().trim().isEmpty() || "null".equals(value.toString())) {
                        missingFields.add(field);
                    }
                }
            }

            // 发送info_request事件让前端弹出补充信息对话框
            String promptMsg = promptMessage != null ? promptMessage : "请补充以下信息以便生成更精准的营销策略";
            sendSseEvent(emitter, StreamChunkResponse.infoRequest(
                    missingFields,
                    promptMsg,
                    extractedInfo
            ), "message");

            // 发送提示消息
            String hintText = "\n" + promptMsg + "\n\n*请在上方对话框中补充产品信息*";
            StreamChunkResponse response = StreamChunkResponse.content(hintText);
            sendSseEvent(emitter, response, "message");

            // 保存消息（包括用户的输入和AI的回复）
            if (isMarketingMode(request)) {
                saveMessages(request, conversationId, hintText, userIdLong);
            }

            sendSseEvent(emitter, StreamChunkResponse.end(conversationId), "end");
            emitter.complete();
            return;
        }

        // 7. 检查是否验证失败
        if (marketingStrategyAgent.isValidationFailed(finalState)) {
            String errorMessage = marketingStrategyAgent.getValidationErrorMessage(finalState);

            sendThinkingCompleted(emitter);

            StreamChunkResponse response = StreamChunkResponse.content(
                "抱歉，" + (errorMessage != null ? errorMessage : "信息验证失败")
            );
            sendSseEvent(emitter, response, "message");

            sendSseEvent(emitter, StreamChunkResponse.end(conversationId), "end");
            emitter.complete();
            return;
        }

        // 8. 信息验证通过，继续执行流程
        sendThinkingStep(emitter, 2, "信息确认", "产品信息已确认，开始分析...");

        // 9. 市场分析
        if (finalState.value("market_analysis").isPresent()) {
            sendThinkingStep(emitter, 3, "市场分析", "正在分析市场环境、竞争态势和目标受众...");
        }

        // 10. 策略规划
        if (finalState.value("marketing_strategy").isPresent()) {
            sendThinkingStep(emitter, 4, "策略制定", "正在制定营销策略和行动计划...");
        }

        // 11. 内容生成
        if (finalState.value("marketing_content").isPresent()) {
            sendThinkingStep(emitter, 5, "内容生成", "正在生成营销内容和创意文案...");
        }

        // 12. 策略评估
        Integer score = marketingStrategyAgent.getFinalScore(finalState);
        String feedback = marketingStrategyAgent.getFeedback(finalState);

        sendThinkingStep(emitter, 6, "策略评估",
            "策略评分: " + score + "/100" + (feedback != null ? " - " + feedback.substring(0, Math.min(50, feedback.length())) : ""));

        // 13. 发送思考完成
        sendThinkingCompleted(emitter);

        // 14. 构建最终结果
        StringBuilder resultText = new StringBuilder();
        resultText.append("## 营销策略生成完成！\n\n");

        String marketAnalysis = marketingStrategyAgent.getMarketAnalysis(finalState);
        String marketingStrategy = marketingStrategyAgent.getMarketingStrategy(finalState);
        String marketingContent = marketingStrategyAgent.getMarketingContent(finalState);

        if (marketAnalysis != null && !marketAnalysis.isEmpty()) {
            resultText.append("### 市场分析\n").append(marketAnalysis).append("\n\n");
        }

        if (marketingStrategy != null && !marketingStrategy.isEmpty()) {
            resultText.append("### 营销策略\n").append(marketingStrategy).append("\n\n");
        }

        if (marketingContent != null && !marketingContent.isEmpty()) {
            resultText.append("### 营销内容\n").append(marketingContent).append("\n\n");
        }

        resultText.append("### 策略评分\n").append(score).append("/100\n");

        if (feedback != null && !feedback.isEmpty()) {
            resultText.append("\n### 评估意见\n").append(feedback);
        }

        // 15. 流式发送最终结果
        String content = resultText.toString();
        int chunkSize = 30;
        for (int i = 0; i < content.length(); i += chunkSize) {
            int end = Math.min(i + chunkSize, content.length());
            String chunk = content.substring(i, end);

            StreamChunkResponse response = StreamChunkResponse.content(chunk);
            sendSseEvent(emitter, response, "message");

            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        // 16. 保存消息
        if (isMarketingMode(request)) {
            saveMessages(request, conversationId, content, userIdLong);
        }

        // 17. 发送结束标记
        sendSseEvent(emitter, StreamChunkResponse.end(conversationId), "end");
        emitter.complete();

        log.info("营销Agent工作流完成，会话ID: {}", conversationId);
    }

    /**
     * 执行简化Agent工作流（非营销策略Agent）
     */
    private void executeSimpleAgentWorkflow(SseEmitter emitter, ChatRequest request,
                                             String conversationId, String userId, Long userIdLong) throws Exception {
        // 定义思考步骤
        String[][] thinkingSteps = {
                {"理解问题", "分析用户需求"},
                {"分析推理", "深度思考分析"},
                {"生成回答", "组织输出内容"}
        };

        // 1. 发送思考步骤
        for (int i = 0; i < thinkingSteps.length; i++) {
            sendThinkingStep(emitter, i, thinkingSteps[i][0], thinkingSteps[i][1]);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // 2. 发送思考完成
        sendThinkingCompleted(emitter);

        // 3. 构建Prompt并获取AI响应
        Prompt prompt = buildPrompt(request, userId, conversationId, userIdLong);
        ChatClient client = chooseClient(request);

        // 获取完整响应
        String content = client.prompt(prompt)
                .call()
                .content();

        // 4. 流式发送内容
        int chunkSize = 25;
        for (int i = 0; i < content.length(); i += chunkSize) {
            int end = Math.min(i + chunkSize, content.length());
            String chunk = content.substring(i, end);

            StreamChunkResponse response = StreamChunkResponse.content(chunk);
            sendSseEvent(emitter, response, "message");

            try {
                Thread.sleep(25);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        // 5. 保存消息
        if (isMarketingMode(request)) {
            saveMessages(request, conversationId, content, userIdLong);
        }

        // 6. 发送结束标记
        sendSseEvent(emitter, StreamChunkResponse.end(conversationId), "end");
        emitter.complete();

        log.info("简化Agent工作流完成，会话ID: {}, 内容长度: {}", conversationId, content.length());
    }

    /**
     * 发送思考步骤到前端
     */
    private void sendThinkingStep(SseEmitter emitter, int index, String title, String description) throws IOException {
        StreamChunkResponse thinkingResponse = StreamChunkResponse.thinking(index, title, description);
        sendSseEvent(emitter, thinkingResponse, "message");
    }

    /**
     * 发送思考完成通知
     */
    private void sendThinkingCompleted(SseEmitter emitter) throws IOException {
        StreamChunkResponse thinkingCompleted = StreamChunkResponse.thinkingCompleted();
        sendSseEvent(emitter, thinkingCompleted, "message");
    }

    /**
     * 发送SSE事件（使用紧凑型ObjectMapper）
     *
     * 重要：SSE协议要求每个data行包含完整的JSON对象
     * 如果使用美化输出的ObjectMapper，JSON会被格式化为多行
     * 前端解析时会把每一行当作独立的JSON来解析，导致解析失败
     *
     * 因此这里手动序列化为单行JSON格式
     */
    private void sendSseEvent(SseEmitter emitter, Object data, String eventName) throws IOException {
        String json = sseObjectMapper.writeValueAsString(data);
        log.debug("发送SSE事件: event={}, data={}", eventName, json);
        emitter.send(SseEmitter.event()
                .name(eventName)
                .data(json));
    }

}
