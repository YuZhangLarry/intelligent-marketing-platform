package com.zy.aiIntelligent.domain.ai.service;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import com.zy.aiIntelligent.domain.ai.orchestration.BaseAgent;
import com.zy.aiIntelligent.domain.ai.services.agent.MarketingStrategyAgent;
import com.zy.aiIntelligent.domain.ai.vo.AgentChatRequest;
import com.zy.aiIntelligent.domain.ai.vo.AgentStreamResponse;
import com.zy.aiIntelligent.domain.ai.repositories.AiMessageMapper;
import com.zy.aiIntelligent.domain.ai.entities.AiMessage;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestChain;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestContext;
import com.zy.aiIntelligent.infrastructure.ai.tool.TableGenerateTool;
import com.zy.aiIntelligent.infrastructure.ai.tool.FileDownloadTool;
import com.zy.aiIntelligent.infrastructure.ai.tool.WebSearchTool;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Agent聊天服务
 * 提供Agent模式聊天功能，支持思考过程实时推送、信息补充交互
 */
@Slf4j
@Service
public class AgentChatService {

    private final MarketingStrategyAgent marketingStrategyAgent;
    private final AiMessageMapper aiMessageMapper;
    private final ObjectMapper sseObjectMapper;
    private final AiRequestChain aiRequestChain;
    private final ChatClient chatClient;
    private final TableGenerateTool tableGenerateTool;
    private final FileDownloadTool fileDownloadTool;
    private final WebSearchTool webSearchTool;

    private static final Long SSE_TIMEOUT = 300_000L;

    private ThreadPoolTaskExecutor agentExecutor;
    private ScheduledExecutorService sessionCleanupScheduler;

    private final Map<String, AgentSession> activeSessions = new ConcurrentHashMap<>();
    private final Map<String, AgentDefinition> agentDefinitions = new LinkedHashMap<>();

    public AgentChatService(
            MarketingStrategyAgent marketingStrategyAgent,
            AiMessageMapper aiMessageMapper,
            AiRequestChain aiRequestChain,
            @Qualifier("sseObjectMapper") ObjectMapper sseObjectMapper,
            @Qualifier("simpleChatClient") ChatClient chatClient,
            TableGenerateTool tableGenerateTool,
            FileDownloadTool fileDownloadTool,
            WebSearchTool webSearchTool) {
        this.marketingStrategyAgent = marketingStrategyAgent;
        this.aiMessageMapper = aiMessageMapper;
        this.aiRequestChain = aiRequestChain;
        this.sseObjectMapper = sseObjectMapper;
        this.chatClient = chatClient;
        this.tableGenerateTool = tableGenerateTool;
        this.fileDownloadTool = fileDownloadTool;
        this.webSearchTool = webSearchTool;
    }

    // ==================== SafeEmitter 内部类 ====================

    /**
     * 安全的SSE发射器封装，自动跟踪连接状态
     * 防止向已关闭的连接写入导致 Broken pipe / IllegalStateException
     */
    private static class SafeEmitter {
        private final SseEmitter emitter;
        private final AtomicBoolean active = new AtomicBoolean(true);

        SafeEmitter(long timeout) {
            this.emitter = new SseEmitter(timeout);
            this.emitter.onCompletion(() -> active.set(false));
            this.emitter.onTimeout(() -> active.set(false));
            this.emitter.onError(e -> active.set(false));
        }

        boolean isActive() {
            return active.get();
        }

        SseEmitter getEmitter() {
            return emitter;
        }

        void complete() {
            if (active.compareAndSet(true, false)) {
                try {
                    emitter.complete();
                } catch (Exception ignored) {
                }
            }
        }

        void completeWithError(Throwable ex) {
            if (active.compareAndSet(true, false)) {
                try {
                    emitter.completeWithError(ex);
                } catch (Exception ignored) {
                }
            }
        }
    }

    // ==================== 初始化与销毁 ====================

    @PostConstruct
    public void init() {
        // 初始化线程池
        agentExecutor = new ThreadPoolTaskExecutor();
        agentExecutor.setThreadNamePrefix("agent-chat-");
        agentExecutor.setCorePoolSize(5);
        agentExecutor.setMaxPoolSize(20);
        agentExecutor.setQueueCapacity(100);
        agentExecutor.setKeepAliveSeconds(120);
        agentExecutor.setWaitForTasksToCompleteOnShutdown(true);
        agentExecutor.setAwaitTerminationSeconds(30);
        agentExecutor.setDaemon(true);
        agentExecutor.initialize();

        // 注册Agent类型
        registerAgentTypes();

        // 启动会话清理定时任务（每5分钟清理30分钟无活动的会话）
        sessionCleanupScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "agent-session-cleanup");
            t.setDaemon(true);
            return t;
        });
        sessionCleanupScheduler.scheduleAtFixedRate(this::cleanupExpiredSessions, 5, 5, TimeUnit.MINUTES);

        log.info("Agent聊天服务初始化完成");
    }

    @PreDestroy
    public void destroy() {
        if (sessionCleanupScheduler != null) {
            sessionCleanupScheduler.shutdownNow();
            log.info("会话清理调度器已关闭");
        }
        if (agentExecutor != null) {
            agentExecutor.shutdown();
            log.info("Agent聊天线程池已关闭");
        }
    }

    /**
     * 清理过期会话（30分钟无活动）
     */
    private void cleanupExpiredSessions() {
        long now = System.currentTimeMillis();
        long maxIdleMs = 30 * 60 * 1000L;
        int removed = 0;
        Iterator<Map.Entry<String, AgentSession>> it = activeSessions.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, AgentSession> entry = it.next();
            AgentSession session = entry.getValue();
            if (session.getLastActivity() != null && now - session.getLastActivity().getTime() > maxIdleMs) {
                it.remove();
                removed++;
            }
        }
        if (removed > 0) {
            log.info("清理了 {} 个过期Agent会话，当前活跃: {}", removed, activeSessions.size());
        }
    }

    /**
     * 注册Agent类型
     */
    private void registerAgentTypes() {
        agentDefinitions.put("MARKETING_ASSISTANT", AgentDefinition.builder()
                .type("MARKETING_ASSISTANT")
                .name("智能营销助手")
                .description("根据产品信息制定完整的营销策略")
                .category("marketing")
                .agent(marketingStrategyAgent)
                .supportInteraction(true)
                .capabilities(Arrays.asList("策略分析", "内容生成", "效果评估"))
                .requiredFields(Arrays.asList("product_name", "company_name"))
                .optionalFields(Arrays.asList("industry", "target_audience", "budget", "timeline"))
                .build());

        agentDefinitions.put("MARKETING_ANALYST", AgentDefinition.builder()
                .type("MARKETING_ANALYST")
                .name("营销分析专家")
                .description("分析市场环境、竞争对手和目标受众")
                .category("marketing")
                .agent(marketingStrategyAgent)
                .supportInteraction(false)
                .capabilities(Arrays.asList("市场分析", "竞争分析", "用户画像"))
                .requiredFields(Collections.<String>emptyList())
                .optionalFields(Collections.<String>emptyList())
                .build());

        log.info("已注册 {} 种Agent类型", agentDefinitions.size());
    }

    // ==================== 公共API ====================

    public Map<String, Object> getAgentTypes() {
        Map<String, Object> result = new HashMap<>();
        Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();

        for (AgentDefinition def : agentDefinitions.values()) {
            String category = def.getCategory();
            Map<String, Object> agentInfo = new HashMap<>();
            agentInfo.put("type", def.getType());
            agentInfo.put("name", def.getName());
            agentInfo.put("description", def.getDescription());
            agentInfo.put("capabilities", def.getCapabilities());
            agentInfo.put("supportInteraction", def.isSupportInteraction());
            grouped.computeIfAbsent(category, k -> new ArrayList<>()).add(agentInfo);
        }

        Map<String, String> categories = new HashMap<>();
        categories.put("marketing", "营销");
        categories.put("content", "内容创作");
        categories.put("service", "客户服务");
        result.put("categories", categories);
        result.put("agents", grouped);

        return result;
    }

    public Map<String, Object> getAgentConfig(String agentType) {
        AgentDefinition def = agentDefinitions.get(agentType);
        if (def == null) {
            throw new IllegalArgumentException("不支持的Agent类型: " + agentType);
        }

        Map<String, Object> config = new HashMap<>();
        config.put("type", def.getType());
        config.put("name", def.getName());
        config.put("description", def.getDescription());
        config.put("category", def.getCategory());
        config.put("capabilities", def.getCapabilities());
        config.put("supportInteraction", def.isSupportInteraction());
        config.put("requiredFields", def.getRequiredFields());
        config.put("optionalFields", def.getOptionalFields());
        return config;
    }

    /**
     * 流式Agent聊天
     */
    public SseEmitter streamChat(AgentChatRequest request) {
        Long userId = getCurrentUserId();
        String sessionId = request.getSessionId();

        boolean isNewSession = sessionId == null || sessionId.isEmpty();
        if (isNewSession) {
            sessionId = "agent_" + UUID.randomUUID().toString().replace("-", "");
        }

        log.info("开始Agent聊天，类型: {}, 会话ID: {}, 用户ID: {}, 新会话: {}",
                request.getAgentType(), sessionId, userId, isNewSession);

        SafeEmitter safeEmitter = new SafeEmitter(SSE_TIMEOUT);
        AgentSession session = getOrCreateSession(sessionId, request.getAgentType(), userId);
        session.setLastActivity(new Date());

        agentExecutor.execute(() -> doAgentChat(safeEmitter, request, session, userId));

        return safeEmitter.getEmitter();
    }

    /**
     * 提交补充信息
     */
    public SseEmitter submitAdditionalInfo(String sessionId, String message, Map<String, Object> info) {
        AgentSession session = activeSessions.get(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("会话不存在: " + sessionId);
        }

        SafeEmitter safeEmitter = new SafeEmitter(SSE_TIMEOUT);
        session.setLastActivity(new Date());

        agentExecutor.execute(() -> {
            try {
                session.setWaitingForInfo(false);
                if (info != null) {
                    session.getCollectedInfo().putAll(info);
                }
                // 标记为补充信息的后续请求，提取节点将跳过LLM直接使用已有信息
                session.getCollectedInfo().put("is_follow_up", true);

                // 构建包含实际信息的消息，而非空消息
                String enrichedMessage = buildMessageFromInfo(info, message);

                // 违禁词检查（仅敏感词，不扣积分）
                try {
                    aiRequestChain.execute(AiRequestContext.builder()
                            .userId(session.getUserId())
                            .content(enrichedMessage)
                            .build());
                } catch (com.zy.aiIntelligent.shared.exception.BusinessException e) {
                    sendError(safeEmitter, e.getMessage());
                    return;
                }

                AgentChatRequest request = AgentChatRequest.builder()
                        .agentType(session.getAgentType())
                        .message(enrichedMessage)
                        .sessionId(sessionId)
                        .build();

                doAgentChat(safeEmitter, request, session, session.getUserId());
            } catch (Exception e) {
                log.error("处理补充信息失败，会话ID: {}", sessionId, e);
                sendError(safeEmitter, "处理失败: " + e.getMessage());
            }
        });

        return safeEmitter.getEmitter();
    }

    public Map<String, Object> getSessionStatus(String sessionId) {
        AgentSession session = activeSessions.get(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("会话不存在: " + sessionId);
        }

        Map<String, Object> status = new HashMap<>();
        status.put("sessionId", session.getSessionId());
        status.put("agentType", session.getAgentType());
        status.put("userId", session.getUserId());
        status.put("waitingForInfo", session.isWaitingForInfo());
        status.put("collectedInfo", session.getCollectedInfo());
        status.put("createdAt", session.getCreatedAt());
        status.put("lastActivity", session.getLastActivity());
        return status;
    }

    public void endSession(String sessionId) {
        AgentSession session = activeSessions.remove(sessionId);
        if (session != null) {
            log.info("结束Agent会话，ID: {}, 类型: {}", sessionId, session.getAgentType());
        }
    }

    public List<Map<String, Object>> getHistory(String agentType, int limit) {
        Long userId = getCurrentUserId();
        return aiMessageMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiMessage>()
                        .eq(AiMessage::getUserId, userId)
                        .eq(AiMessage::getModeType, ModeType.AGENT)
                        .eq(AiMessage::getFunctionType, agentType)
                        .orderByDesc(AiMessage::getCreatedAt)
                        .last("LIMIT " + limit)
        ).stream().map(msg -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", msg.getId());
            map.put("content", msg.getContent());
            map.put("role", msg.getRole().name());
            map.put("createdAt", msg.getCreatedAt());
            return map;
        }).collect(java.util.stream.Collectors.toList());
    }

    public int clearHistory(String agentType) {
        Long userId = getCurrentUserId();
        List<AiMessage> messages = aiMessageMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiMessage>()
                        .eq(AiMessage::getUserId, userId)
                        .eq(AiMessage::getModeType, ModeType.AGENT)
                        .eq(AiMessage::getFunctionType, agentType)
        );

        int count = 0;
        for (AiMessage msg : messages) {
            aiMessageMapper.deleteById(msg.getId());
            count++;
        }

        log.info("清除Agent历史记录，类型: {}, 数量: {}", agentType, count);
        return count;
    }

    // ==================== Agent执行逻辑 ====================

    private void doAgentChat(SafeEmitter emitter, AgentChatRequest request, AgentSession session, Long userId) {
        try {
            // 违禁词检查 + 积分扣除（责任链）
            try {
                aiRequestChain.execute(AiRequestContext.builder()
                        .userId(userId)
                        .content(request.getMessage())
                        .pointsConfigKey("ai.chat_cost_per_request")
                        .defaultPointsCost(1)
                        .pointsSource(com.zy.aiIntelligent.domain.points.enums.PointsSource.AI_CHAT)
                        .refId(session.getSessionId())
                        .refType("AGENT_CHAT")
                        .insufficientMessage("积分不足，每次对话需要%d积分，请先充值")
                        .remarkTemplate("AI对话消耗%d积分")
                        .build());
            } catch (com.zy.aiIntelligent.shared.exception.BusinessException e) {
                sendEvent(emitter, AgentStreamResponse.builder()
                        .type("session_start")
                        .sessionId(session.getSessionId())
                        .isEnd(false)
                        .build());
                sendError(emitter, e.getMessage());
                return;
            }

            sendEvent(emitter, AgentStreamResponse.builder()
                    .type("session_start")
                    .sessionId(session.getSessionId())
                    .isEnd(false)
                    .build());

            AgentDefinition agentDef = agentDefinitions.get(request.getAgentType());
            if (agentDef == null) {
                sendError(emitter, "不支持的Agent类型: " + request.getAgentType());
                return;
            }

            if ("MARKETING_ASSISTANT".equals(request.getAgentType())) {
                executeMarketingAssistant(emitter, request, session, userId);
            } else if ("MARKETING_ANALYST".equals(request.getAgentType())) {
                executeMarketingAnalyst(emitter, request, session, userId);
            } else {
                executeGenericAgent(emitter, request, session, userId);
            }

        } catch (Exception e) {
            log.error("Agent聊天执行失败，会话ID: {}", session.getSessionId(), e);
            sendError(emitter, "处理失败: " + e.getMessage());
        }
    }

    private void executeMarketingAssistant(SafeEmitter emitter, AgentChatRequest request,
                                          AgentSession session, Long userId) throws Exception {
        String message = request.getMessage();
        boolean isFollowUp = session.getCollectedInfo() != null
                && !session.getCollectedInfo().isEmpty()
                && Boolean.TRUE.equals(session.getCollectedInfo().get("is_follow_up"));

        // 判断是否为策略生成请求（有具体产品信息）还是普通对话
        boolean isStrategyRequest = isFollowUp || hasMarketingKeywords(message);

        if (!isStrategyRequest) {
            // 普通对话模式：使用LLM直接回复，不执行完整的策略生成流程
            executeConversationalChat(emitter, request, session, userId);
            return;
        }

        // 策略生成模式：执行完整的Graph工作流
        sendThinking(emitter, 0, "开始分析", "正在理解您的需求...", "active");

        Map<String, Object> initialState = new HashMap<>();

        // 加载对话历史并增强输入
        String enhancedInput = message;
        try {
            List<AiMessage> history = aiMessageMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiMessage>()
                            .eq(AiMessage::getUserId, userId)
                            .eq(AiMessage::getModeType, ModeType.AGENT)
                            .orderByDesc(AiMessage::getCreatedAt)
                            .last("LIMIT " + MEMORY_LIMIT)
            );
            if (!history.isEmpty()) {
                java.util.Collections.reverse(history);
                StringBuilder historyText = new StringBuilder("[对话历史]\n");
                List<Map<String, String>> historyList = new ArrayList<>();
                for (AiMessage msg : history) {
                    String roleLabel = msg.getRole() == MessageRole.USER ? "用户" : "助手";
                    historyText.append(roleLabel).append(": ").append(msg.getContent()).append("\n");
                    Map<String, String> item = new HashMap<>();
                    item.put("role", msg.getRole().name());
                    item.put("content", msg.getContent());
                    historyList.add(item);
                }
                historyText.append("---\n[当前消息]\n");
                enhancedInput = historyText.toString() + message;
                initialState.put("conversation_history", historyList);
                log.info("AgentChatService加载了{}条历史消息", history.size());
            }
        } catch (Exception e) {
            log.warn("AgentChatService加载历史失败: {}", e.getMessage());
        }
        initialState.put("input", enhancedInput);
        initialState.put("user_id", userId);

        if (session.getCollectedInfo() != null && !session.getCollectedInfo().isEmpty()) {
            initialState.putAll(session.getCollectedInfo());
        }

        CompiledGraph graph = marketingStrategyAgent.runMarketingStrategyAssistant();
        OverAllState finalState = executeWithProgressTracking(emitter, graph, initialState);

        if (finalState == null) {
            sendError(emitter, "工作流执行失败，请稍后重试");
            return;
        }

        // 检查是否需要更多信息
        if (marketingStrategyAgent.isNeedMoreInfo(finalState)) {
            String promptMsg = marketingStrategyAgent.getPromptMessage(finalState);
            Map<String, Object> extractedInfo = marketingStrategyAgent.getExtractedInfoState(finalState);

            // 更新会话状态
            session.getCollectedInfo().putAll(extractedInfo);
            session.setWaitingForInfo(true);
            session.setLastActivity(new Date());

            sendThinkingCompleted(emitter);

            // 发送info_request事件让前端弹出补充信息对话框
            List<String> missingFields = getMissingFields(extractedInfo);
            sendEvent(emitter, AgentStreamResponse.infoRequest(missingFields,
                    promptMsg != null ? promptMsg : "请补充以下信息以便生成更精准的营销策略", extractedInfo));

            // 流式发送提示内容
            String infoPrompt = "\n" + (promptMsg != null ? promptMsg : "请补充更多信息") + "\n\n*请在上方对话框中补充产品信息*";
            streamContent(emitter, infoPrompt);

            sendEnd(emitter, session.getSessionId());
            log.info("需要更多信息，会话ID: {}, 已提取: {}", session.getSessionId(), extractedInfo);
            return;
        }

        // 检查是否验证失败
        if (marketingStrategyAgent.isValidationFailed(finalState)) {
            String errorMsg = marketingStrategyAgent.getValidationErrorMessage(finalState);
            sendThinkingCompleted(emitter);
            String msg = errorMsg != null ? errorMsg : "输入信息有误，请重新描述您的需求";
            streamContent(emitter, "抱歉，" + msg);
            sendEnd(emitter, session.getSessionId());
            return;
        }

        sendThinkingCompleted(emitter);

        AgentStreamResponse.AgentResult result = buildDetailedMarketingResult(finalState);
        sendEvent(emitter, AgentStreamResponse.result(result));

        String content = formatDetailedResultContent(result);
        streamContent(emitter, content);

        saveAgentMessage(session.getUserId(), session.getAgentType(), request.getMessage(), content);
        sendEnd(emitter, session.getSessionId());

        Integer score = marketingStrategyAgent.getFinalScore(finalState);
        log.info("营销Agent工作流完成，会话ID: {}, 评分: {}", session.getSessionId(), score);
    }

    /**
     * 判断消息是否包含营销策略相关关键词
     */
    private boolean hasMarketingKeywords(String message) {
        if (message == null || message.length() < 3) return false;
        String[] keywords = {
                "产品", "营销", "策略", "推广", "市场", "品牌", "方案", "分析",
                "预算", "受众", "行业", "公司", "销售", "增长", "目标", "竞品",
                "定价", "渠道", "广告", "内容", "创意", "活动", "运营", "策划"
        };
        int count = 0;
        for (String kw : keywords) {
            if (message.contains(kw)) count++;
            if (count >= 2) return true;
        }
        return message.length() > 30; // 较长的消息可能包含具体需求
    }

    /**
     * 获取缺失的信息字段
     */
    private List<String> getMissingFields(Map<String, Object> extractedInfo) {
        List<String> missing = new ArrayList<>();
        String[] requiredFields = {"product_name", "company_name", "industry", "target_audience", "marketing_goal"};
        for (String field : requiredFields) {
            Object value = extractedInfo.get(field);
            if (value == null || value.toString().trim().isEmpty() || "null".equals(value.toString())) {
                missing.add(field);
            }
        }
        return missing;
    }

    private static final int MEMORY_LIMIT = 5;

    /**
     * 加载对话历史并构建带上下文的Prompt
     */
    private List<Message> buildConversationalPrompt(AgentChatRequest request, Long userId, String agentType) {
        List<Message> messages = new ArrayList<>();

        // 系统提示（含工具使用说明）
        messages.add(new org.springframework.ai.chat.messages.SystemMessage(
                "你是智能营销助手，擅长回答营销、市场、产品相关的问题。" +
                "如果用户只是打招呼或闲聊，友好地回应并引导用户提供产品或营销需求。" +
                "回答要简洁、专业、有帮助，控制在200字以内。" +
                "\\n\\n你可以使用以下工具来增强回复：\\n" +
                "1. 生成表格：当需要对比数据、列出清单、展示结构化信息时，在回复末尾添加 \\n<<TABLE>>\\n{\\\"title\\\":\\\"表格标题\\\",\\\"headers\\\":[\\\"列1\\\",\\\"列2\\\"],\\\"rows\\\":[[\\\"1a\\\",\\\"1b\\\"],[\\\"2a\\\",\\\"2b\\\"]]}\\n<</TABLE>>\\n" +
                "2. 下载文件：当用户需要保存或下载内容时，在回复末尾添加 \\n<<FILE>>\\n{\\\"fileName\\\":\\\"文件名.md\\\",\\\"content\\\":\\\"文件内容\\\"}\\n<</FILE>>\\n" +
                "3. 联网搜索：当需要查询最新信息、实时数据、行业动态、竞品分析、市场趋势等超出你知识范围的内容时，在回复末尾添加 \\n<<SEARCH>>\\n{\\\"query\\\":\\\"搜索关键词\\\"}\\n<</SEARCH>>\\n"
        ));

        // 加载历史消息（最近5条）
        try {
            var queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiMessage>()
                    .eq(AiMessage::getUserId, userId)
                    .eq(AiMessage::getModeType, ModeType.AGENT)
                    .orderByDesc(AiMessage::getCreatedAt)
                    .last("LIMIT " + MEMORY_LIMIT);
            // 按agentType筛选
            try {
                FunctionType ft = FunctionType.valueOf(agentType);
                queryWrapper.eq(AiMessage::getFunctionType, ft);
            } catch (IllegalArgumentException ignored) {
                // agentType无效，不按functionType筛选
            }
            List<AiMessage> history = aiMessageMapper.selectList(queryWrapper);
            java.util.Collections.reverse(history);
            for (AiMessage msg : history) {
                if (msg.getRole() == MessageRole.USER) {
                    messages.add(new org.springframework.ai.chat.messages.UserMessage(msg.getContent()));
                } else {
                    messages.add(new org.springframework.ai.chat.messages.AssistantMessage(msg.getContent()));
                }
            }
        } catch (Exception e) {
            log.warn("加载对话历史失败: {}", e.getMessage());
        }

        // 当前用户消息
        messages.add(new org.springframework.ai.chat.messages.UserMessage(request.getMessage()));

        return messages;
    }

    /**
     * 普通对话模式：使用LLM直接回复，不执行完整策略生成流程
     * 支持工具调用：表格生成、文件下载
     */
    private void executeConversationalChat(SafeEmitter emitter, AgentChatRequest request,
                                           AgentSession session, Long userId) {
        try {
            sendThinking(emitter, 0, "思考中", "正在分析您的问题...", "active");
            Thread.sleep(300);
            sendThinkingCompleted(emitter);

            List<Message> promptMessages = buildConversationalPrompt(request, userId, session.getAgentType());
            org.springframework.ai.chat.prompt.Prompt prompt =
                    new org.springframework.ai.chat.prompt.Prompt(promptMessages);

            String reply = chatClient.prompt(prompt).call().content();

            // 检测并执行工具调用
            String processedReply = processToolCalls(emitter, reply);

            streamContent(emitter, processedReply);
            saveAgentMessage(userId, session.getAgentType(), request.getMessage(), processedReply);
            sendEnd(emitter, session.getSessionId());

        } catch (Exception e) {
            log.error("对话模式执行失败", e);
            // LLM调用失败时使用预设回复
            try {
                String fallback = "您好！我是智能营销助手。我可以帮您：\n\n" +
                        "1. **制定营销策略** - 告诉我您的产品和公司信息\n" +
                        "2. **分析市场环境** - 帮您了解行业趋势\n" +
                        "3. **优化营销内容** - 提供创意和建议\n\n" +
                        "请告诉我您想做什么？例如：\"帮我为新产品制定营销策略\"";
                streamContent(emitter, fallback);
                saveAgentMessage(userId, session.getAgentType(), request.getMessage(), fallback);
                sendEnd(emitter, session.getSessionId());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * 执行图并发送实时模拟进度
     * graph.invoke() 是同步阻塞调用，因此使用 daemon 线程按预估时间间隔推送阶段进度
     */
    private OverAllState executeWithProgressTracking(SafeEmitter emitter, CompiledGraph graph, Map<String, Object> initialState) {
        // 定义阶段进度
        String[][] stages = {
                {"信息提取", "正在分析并提取关键信息..."},
                {"市场分析", "正在分析市场环境和竞争态势..."},
                {"策略制定", "正在制定营销策略和行动计划..."},
                {"内容生成", "正在生成营销内容和创意文案..."},
                {"策略评估", "正在评估策略质量并优化..."}
        };

        // 启动进度模拟线程
        Thread progressThread = new Thread(() -> {
            try {
                for (int i = 0; i < stages.length; i++) {
                    if (Thread.currentThread().isInterrupted()) break;

                    // 将前一个阶段标记为completed
                    if (i > 0) {
                        try {
                            sendThinking(emitter, i, stages[i - 1][0], stages[i - 1][1].replace("正在", "已完成"), "completed");
                        } catch (Exception ignored) {
                        }
                    }

                    // 发送当前阶段为active
                    try {
                        sendThinking(emitter, i + 1, stages[i][0], stages[i][1], "active");
                    } catch (Exception ignored) {
                    }

                    // 按预估时间间隔等待（总体约15秒，每个阶段约3秒）
                    Thread.sleep(3000);
                }
            } catch (InterruptedException ignored) {
                // 正常中断，图已执行完成
            }
        }, "agent-progress-sim");
        progressThread.setDaemon(true);
        progressThread.start();

        try {
            long startTime = System.currentTimeMillis();

            // 同步执行图
            OverAllState finalState = graph.invoke(initialState).orElse(null);

            // 中断进度线程
            progressThread.interrupt();
            try {
                progressThread.join(1000);
            } catch (InterruptedException ignored) {
            }

            if (finalState != null) {
                // 用真实数据覆盖所有阶段为completed
                int stepIndex = 1;

                try { sendThinking(emitter, stepIndex++, "信息提取", "已完成关键信息提取", "completed"); } catch (Exception ignored) {}

                if (finalState.value("market_analysis").isPresent()) {
                    try { sendThinking(emitter, stepIndex++, "市场分析", "已完成市场环境、竞争态势和SWOT分析", "completed"); } catch (Exception ignored) {}
                }

                if (finalState.value("marketing_strategy").isPresent()) {
                    try { sendThinking(emitter, stepIndex++, "策略制定", "已完成营销策略和行动计划制定", "completed"); } catch (Exception ignored) {}
                }

                if (finalState.value("marketing_content").isPresent()) {
                    try { sendThinking(emitter, stepIndex++, "内容生成", "已完成营销内容和创意文案生成", "completed"); } catch (Exception ignored) {}
                }

                if (finalState.value("score").isPresent()) {
                    Integer score = marketingStrategyAgent.getFinalScore(finalState);
                    String scoreText = String.format("策略评分: %d/100 %s", score, score >= 80 ? "(优秀)" : score >= 60 ? "(良好)" : "(需改进)");
                    try { sendThinking(emitter, stepIndex++, "策略评估", scoreText, "completed"); } catch (Exception ignored) {}

                    Integer optCount = marketingStrategyAgent.getOptimizationCount(finalState);
                    if (optCount != null && optCount > 0) {
                        try { sendThinking(emitter, stepIndex, "策略优化", String.format("已完成 %d 轮策略优化", optCount), "completed"); } catch (Exception ignored) {}
                    }
                }

                long duration = System.currentTimeMillis() - startTime;
                log.info("图执行完成，耗时: {}ms", duration);
            }

            return finalState;

        } catch (Exception e) {
            progressThread.interrupt();
            log.error("图执行失败", e);
            return null;
        }
    }

    private void executeMarketingAnalyst(SafeEmitter emitter, AgentChatRequest request,
                                        AgentSession session, Long userId) throws Exception {
        try {
            sendThinking(emitter, 0, "理解需求", "正在分析您的问题...", "active");
            Thread.sleep(200);
            sendThinking(emitter, 1, "数据分析", "正在处理相关数据...", "active");

            List<Message> promptMessages = new ArrayList<>();
            promptMessages.add(new org.springframework.ai.chat.messages.SystemMessage(
                    "你是一位资深市场分析专家。你的任务是对用户的问题进行专业的市场分析。" +
                    "请从以下维度进行分析：市场环境、竞争态势、目标用户、机会与风险。" +
                    "回答要结构清晰，使用Markdown格式，包含具体的数据点和可操作的建议。" +
                    "每次分析控制在500-800字。"));
            promptMessages.add(new org.springframework.ai.chat.messages.UserMessage(request.getMessage()));

            org.springframework.ai.chat.prompt.Prompt prompt =
                    new org.springframework.ai.chat.prompt.Prompt(promptMessages);

            sendThinking(emitter, 2, "生成见解", "正在形成分析结论...", "active");

            String reply = chatClient.prompt(prompt).call().content();
            String processedReply = processToolCalls(emitter, reply);

            sendThinkingCompleted(emitter);

            streamContent(emitter, processedReply);
            saveAgentMessage(userId, session.getAgentType(), request.getMessage(), processedReply);
            sendEnd(emitter, session.getSessionId());

        } catch (Exception e) {
            log.error("市场分析执行失败", e);
            try {
                sendThinkingCompleted(emitter);
                String fallback = "抱歉，市场分析服务暂时不可用。请稍后重试或联系管理员。\n\n" +
                        "错误详情：" + e.getMessage();
                streamContent(emitter, fallback);
                sendEnd(emitter, session.getSessionId());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void executeGenericAgent(SafeEmitter emitter, AgentChatRequest request,
                                     AgentSession session, Long userId) throws Exception {
        sendThinking(emitter, 0, "思考中", "正在处理您的请求...", "active");
        Thread.sleep(500);

        sendThinkingCompleted(emitter);

        String content = "我是 " + request.getAgentType() + " Agent。\n\n" +
                "您的消息：" + request.getMessage() + "\n\n" +
                "（这是一个示例响应，请配置具体的Agent实现）";

        streamContent(emitter, content);
        saveAgentMessage(userId, session.getAgentType(), request.getMessage(), content);
        sendEnd(emitter, session.getSessionId());
    }

    // ==================== 工具调用处理 ====================

    /**
     * 处理LLM回复中的工具调用标记，执行工具并发送SSE事件
     * 支持的标记格式:
     *   <<TABLE>>JSON<<\/TABLE>>  - 生成表格
     *   <<FILE>>JSON<<\/FILE>>    - 生成下载文件
     *   <<SEARCH>>JSON<<\/SEARCH>> - 联网搜索
     *
     * @return 清理工具标记后的纯文本内容
     */
    private String processToolCalls(SafeEmitter emitter, String reply) {
        if (reply == null || reply.isEmpty()) return reply;

        String result = reply;

        // 处理表格生成 <<TABLE>>JSON<</TABLE>>
        result = processTableTool(emitter, result);

        // 处理文件下载 <<FILE>>JSON<</FILE>>
        result = processFileTool(emitter, result);

        // 处理联网搜索 <<SEARCH>>JSON<</SEARCH>>
        result = processSearchTool(emitter, result);

        return result;
    }

    private String processTableTool(SafeEmitter emitter, String text) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "<<TABLE>>\\s*(\\{[\\s\\S]*?\\})\\s*<</TABLE>>", java.util.regex.Pattern.DOTALL);
        java.util.regex.Matcher matcher = pattern.matcher(text);

        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String jsonStr = matcher.group(1);
            try {
                // 发送工具运行中事件
                Map<String, Object> input = new HashMap<>();
                input.put("tool", "generate_table");
                sendEvent(emitter, AgentStreamResponse.toolCall("generate_table", "running", input));

                // 执行工具
                String toolResult = tableGenerateTool.apply(jsonStr.trim());
                Map<String, Object> outputData = sseObjectMapper.readValue(
                        toolResult, new TypeReference<Map<String, Object>>() {});

                // 发送工具完成事件（包含结构化输出）
                sendEvent(emitter, AgentStreamResponse.toolResult(
                        "generate_table", "completed", "table", outputData));

                matcher.appendReplacement(sb, "");
            } catch (Exception e) {
                log.warn("表格生成工具执行失败: {}", e.getMessage());
                Map<String, Object> errorData = new HashMap<>();
                errorData.put("error", "表格生成失败: " + e.getMessage());
                sendEvent(emitter, AgentStreamResponse.toolResult(
                        "generate_table", "error", "table", errorData));
                matcher.appendReplacement(sb, "");
            }
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private String processFileTool(SafeEmitter emitter, String text) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "<<FILE>>\\s*(\\{[\\s\\S]*?\\})\\s*<</FILE>>", java.util.regex.Pattern.DOTALL);
        java.util.regex.Matcher matcher = pattern.matcher(text);

        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String jsonStr = matcher.group(1);
            try {
                // 发送工具运行中事件
                Map<String, Object> input = new HashMap<>();
                input.put("tool", "download_file");
                sendEvent(emitter, AgentStreamResponse.toolCall("download_file", "running", input));

                // 执行工具
                String toolResult = fileDownloadTool.apply(jsonStr.trim());
                Map<String, Object> outputData = sseObjectMapper.readValue(
                        toolResult, new TypeReference<Map<String, Object>>() {});

                // 发送工具完成事件（包含文件下载信息）
                sendEvent(emitter, AgentStreamResponse.toolResult(
                        "download_file", "completed", "file", outputData));

                matcher.appendReplacement(sb, "");
            } catch (Exception e) {
                log.warn("文件下载工具执行失败: {}", e.getMessage());
                Map<String, Object> errorData = new HashMap<>();
                errorData.put("error", "文件生成失败: " + e.getMessage());
                sendEvent(emitter, AgentStreamResponse.toolResult(
                        "download_file", "error", "file", errorData));
                matcher.appendReplacement(sb, "");
            }
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private String processSearchTool(SafeEmitter emitter, String text) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "<<SEARCH>>\\s*(\\{[\\s\\S]*?\\})\\s*<</SEARCH>>", java.util.regex.Pattern.DOTALL);
        java.util.regex.Matcher matcher = pattern.matcher(text);

        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String jsonStr = matcher.group(1);
            try {
                Map<String, Object> inputParams = sseObjectMapper.readValue(
                        jsonStr.trim(), new TypeReference<Map<String, Object>>() {});
                String query = (String) inputParams.getOrDefault("query", "");

                // 发送工具运行中事件
                Map<String, Object> input = new HashMap<>();
                input.put("tool", "web_search");
                input.put("query", query);
                sendEvent(emitter, AgentStreamResponse.toolCall("web_search", "running", input));

                // 执行搜索
                String searchResult = webSearchTool.apply(query);

                // 构建输出数据
                Map<String, Object> outputData = new HashMap<>();
                outputData.put("type", "search");
                outputData.put("query", query);
                outputData.put("content", searchResult);

                // 发送工具完成事件
                sendEvent(emitter, AgentStreamResponse.toolResult(
                        "web_search", "completed", "search", outputData));

                matcher.appendReplacement(sb, "");
            } catch (Exception e) {
                log.warn("联网搜索工具执行失败: {}", e.getMessage());
                Map<String, Object> errorData = new HashMap<>();
                errorData.put("error", "联网搜索失败: " + e.getMessage());
                sendEvent(emitter, AgentStreamResponse.toolResult(
                        "web_search", "error", "search", errorData));
                matcher.appendReplacement(sb, "");
            }
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    // ==================== SSE发送方法（全部使用SafeEmitter） ====================

    private void sendEvent(SafeEmitter emitter, AgentStreamResponse event) {
        if (!emitter.isActive()) return;
        try {
            String json = sseObjectMapper.writeValueAsString(event.toStreamChunkResponse());
            emitter.getEmitter().send(SseEmitter.event()
                    .name("message")
                    .data(json));
        } catch (Exception e) {
            log.debug("发送SSE事件失败（连接可能已关闭）: {}", e.getMessage());
        }
    }

    private void sendThinking(SafeEmitter emitter, int index, String title, String description, String status) {
        sendEvent(emitter, AgentStreamResponse.thinking(index, title, description, status));
    }

    private void sendThinkingCompleted(SafeEmitter emitter) {
        sendEvent(emitter, AgentStreamResponse.thinkingCompleted());
    }

    private void sendContent(SafeEmitter emitter, String content) {
        sendEvent(emitter, AgentStreamResponse.content(content));
    }

    private void sendError(SafeEmitter emitter, String error) {
        if (!emitter.isActive()) return;
        sendEvent(emitter, AgentStreamResponse.error(error));
        // 使用complete()而非completeWithError()，避免触发Spring异步错误分发
        // 错误信息已通过SSE事件发送给前端
        emitter.complete();
    }

    private void sendEnd(SafeEmitter emitter, String sessionId) {
        if (!emitter.isActive()) return;
        sendEvent(emitter, AgentStreamResponse.end(sessionId));
        emitter.complete();
    }

    private void streamContent(SafeEmitter emitter, String content) throws InterruptedException {
        int chunkSize = 30;
        for (int i = 0; i < content.length(); i += chunkSize) {
            if (!emitter.isActive()) break;
            int end = Math.min(i + chunkSize, content.length());
            String chunk = content.substring(i, end);
            sendContent(emitter, chunk);
            Thread.sleep(20);
        }
    }

    // ==================== 私有辅助方法 ====================

    private AgentSession getOrCreateSession(String sessionId, String agentType, Long userId) {
        return activeSessions.computeIfAbsent(sessionId, id -> {
            AgentSession session = new AgentSession();
            session.setSessionId(id);
            session.setAgentType(agentType);
            session.setUserId(userId);
            session.setCreatedAt(new Date());
            session.setLastActivity(new Date());
            session.setCollectedInfo(new HashMap<>());
            session.setWaitingForInfo(false);
            return session;
        });
    }

    private Long getCurrentUserId() {
        Object loginId = StpUtil.getLoginId();
        if (loginId == null) {
            throw new IllegalStateException("用户未登录");
        }
        if (loginId instanceof String) {
            return Long.valueOf((String) loginId);
        } else if (loginId instanceof Long) {
            return (Long) loginId;
        } else if (loginId instanceof Integer) {
            return ((Integer) loginId).longValue();
        }
        throw new IllegalStateException("不支持的用户ID类型: " + loginId.getClass());
    }

    private AgentStreamResponse.AgentResult buildDetailedMarketingResult(OverAllState state) {
        Map<String, Object> data = new HashMap<>();
        data.put("extractedInfo", marketingStrategyAgent.getExtractedInfo(state));
        data.put("marketAnalysis", marketingStrategyAgent.getMarketAnalysis(state));
        data.put("marketingStrategy", marketingStrategyAgent.getMarketingStrategy(state));
        data.put("marketingContent", marketingStrategyAgent.getMarketingContent(state));

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("score", marketingStrategyAgent.getFinalScore(state));
        metadata.put("feedback", marketingStrategyAgent.getFeedback(state));
        metadata.put("optimizationCount", marketingStrategyAgent.getOptimizationCount(state));

        Map<String, Object> info = marketingStrategyAgent.getExtractedInfo(state);
        if (info != null && !info.isEmpty()) {
            metadata.put("productName", info.get("product_name"));
            metadata.put("companyName", info.get("company_name"));
            metadata.put("industry", info.get("industry"));
        }

        return AgentStreamResponse.AgentResult.builder()
                .status("success")
                .resultType("marketing_strategy_detailed")
                .content(marketingStrategyAgent.getMarketingStrategy(state))
                .data(data)
                .score(marketingStrategyAgent.getFinalScore(state))
                .feedback(marketingStrategyAgent.getFeedback(state))
                .metadata(metadata)
                .build();
    }

    private String formatDetailedResultContent(AgentStreamResponse.AgentResult result) {
        StringBuilder sb = new StringBuilder();

        sb.append("# 🎯 智能营销策略报告\n\n");
        sb.append("---\n\n");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = result.getData();

        if (data != null && data.containsKey("extractedInfo")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> extractedInfo = (Map<String, Object>) data.get("extractedInfo");
            if (extractedInfo != null && !extractedInfo.isEmpty()) {
                sb.append("## 📋 产品信息概览\n\n");
                appendFieldIfPresent(sb, "产品名称", extractedInfo.get("product_name"));
                appendFieldIfPresent(sb, "公司名称", extractedInfo.get("company_name"));
                appendFieldIfPresent(sb, "所属行业", extractedInfo.get("industry"));
                appendFieldIfPresent(sb, "目标受众", extractedInfo.get("target_audience"));
                Object budget = extractedInfo.get("budget");
                if (budget != null && !budget.equals(0.0) && !budget.equals("0.0")) {
                    appendFieldIfPresent(sb, "营销预算", budget + " 万元");
                }
                appendFieldIfPresent(sb, "时间周期", extractedInfo.get("timeline"));
                appendFieldIfPresent(sb, "营销目标", extractedInfo.get("marketing_goal"));
                sb.append("\n");
            }
        }

        if (data != null) {
            String marketAnalysis = (String) data.get("marketAnalysis");
            if (marketAnalysis != null && !marketAnalysis.isEmpty()) {
                sb.append("## 📊 市场分析\n\n");
                sb.append(marketAnalysis).append("\n\n");
            }
        }

        String strategy = result.getContent();
        if (strategy != null && !strategy.isEmpty()) {
            sb.append("## 🎯 营销策略\n\n");
            sb.append(strategy).append("\n\n");
        }

        if (data != null) {
            String marketingContent = (String) data.get("marketingContent");
            if (marketingContent != null && !marketingContent.isEmpty()) {
                sb.append("## ✍️ 营销内容建议\n\n");
                sb.append(marketingContent).append("\n\n");
            }
        }

        sb.append("## 📈 策略评估\n\n");
        Integer score = result.getScore();
        sb.append("**综合评分**: ").append(score != null ? score : 0).append("/100\n\n");

        if (score != null) {
            if (score >= 80) {
                sb.append("✅ **评级**: 优秀 - 策略完善，可直接执行\n\n");
            } else if (score >= 60) {
                sb.append("⚠️ **评级**: 良好 - 策略基本可行，建议微调\n\n");
            } else {
                sb.append("❌ **评级**: 需改进 - 建议重新评估或补充信息\n\n");
            }
        }

        if (result.getFeedback() != null && !result.getFeedback().isEmpty()) {
            sb.append("**专家建议**:\n\n").append(result.getFeedback()).append("\n\n");
        }

        if (result.getMetadata() != null) {
            @SuppressWarnings("unchecked")
            Map<String, Object> metadata = (Map<String, Object>) result.getMetadata();
            if (metadata != null) {
                Object optCount = metadata.get("optimizationCount");
                if (optCount != null && !optCount.equals(0)) {
                    sb.append("---\n\n");
                    sb.append("*此策略经过 ").append(optCount).append(" 轮优化迭代*\n");
                }
            }
        }

        sb.append("\n---\n\n*本报告由 AI 智能营销助手生成*");

        return sb.toString();
    }

    private static final java.util.Set<String> DEFAULT_PLACEHOLDERS = java.util.Set.of(
            "通用产品", "独立产品", "通用行业", "大众用户"
    );

    private void appendFieldIfPresent(StringBuilder sb, String label, Object value) {
        if (value == null) return;
        String str = value.toString();
        if (str.isEmpty() || "null".equals(str) || DEFAULT_PLACEHOLDERS.contains(str)) return;
        sb.append("- **").append(label).append("**: ").append(str).append("\n");
    }

    private void saveAgentMessage(Long userId, String agentType, String content) {
        saveAgentMessage(userId, agentType, null, content);
    }

    private void saveAgentMessage(Long userId, String agentType, String userMessage, String assistantContent) {
        try {
            FunctionType ft = FunctionType.valueOf(agentType);
            // 保存用户消息
            if (userMessage != null) {
                AiMessage userMsg = new AiMessage();
                userMsg.setUserId(userId);
                userMsg.setModeType(ModeType.AGENT);
                userMsg.setFunctionType(ft);
                userMsg.setContent(userMessage);
                userMsg.setRole(MessageRole.USER);
                userMsg.setTokens(0);
                userMsg.setDeleted(false);
                aiMessageMapper.insert(userMsg);
            }
            // 保存助手消息
            if (assistantContent != null) {
                AiMessage assistantMsg = new AiMessage();
                assistantMsg.setUserId(userId);
                assistantMsg.setModeType(ModeType.AGENT);
                assistantMsg.setFunctionType(ft);
                assistantMsg.setContent(assistantContent);
                assistantMsg.setRole(MessageRole.ASSISTANT);
                assistantMsg.setTokens(0);
                assistantMsg.setDeleted(false);
                aiMessageMapper.insert(assistantMsg);
            }
        } catch (Exception e) {
            log.error("保存Agent消息失败", e);
        }
    }

    /**
     * 从用户提交的表单信息构建描述性消息
     */
    private String buildMessageFromInfo(Map<String, Object> info, String fallbackMessage) {
        if (info == null || info.isEmpty()) {
            return fallbackMessage;
        }
        StringBuilder sb = new StringBuilder();
        if (info.containsKey("product_name")) {
            sb.append("产品名称是").append(info.get("product_name"));
        }
        if (info.containsKey("company_name")) {
            if (sb.length() > 0) sb.append("，");
            sb.append("公司是").append(info.get("company_name"));
        }
        if (info.containsKey("marketing_goal")) {
            if (sb.length() > 0) sb.append("，");
            sb.append("营销目标是").append(info.get("marketing_goal"));
        }
        if (info.containsKey("industry")) {
            if (sb.length() > 0) sb.append("，");
            sb.append("行业是").append(info.get("industry"));
        }
        if (info.containsKey("target_audience")) {
            if (sb.length() > 0) sb.append("，");
            sb.append("目标受众是").append(info.get("target_audience"));
        }
        if (info.containsKey("budget")) {
            if (sb.length() > 0) sb.append("，");
            sb.append("预算").append(info.get("budget")).append("万");
        }
        return sb.length() > 0 ? sb.toString() : fallbackMessage;
    }

    // ==================== 内部类 ====================

    @lombok.Data
    public static class AgentSession {
        private String sessionId;
        private String agentType;
        private Long userId;
        private Date createdAt;
        private Date lastActivity;
        private Map<String, Object> collectedInfo;
        private boolean waitingForInfo;
    }

    @lombok.Builder
    @lombok.Data
    public static class AgentDefinition {
        private String type;
        private String name;
        private String description;
        private String category;
        private BaseAgent agent;
        private boolean supportInteraction;
        private List<String> capabilities;
        private List<String> requiredFields;
        private List<String> optionalFields;
    }
}
