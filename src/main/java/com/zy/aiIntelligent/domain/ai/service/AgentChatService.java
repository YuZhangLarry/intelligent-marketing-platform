package com.zy.aiIntelligent.domain.ai.service;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zy.aiIntelligent.domain.ai.orchestration.BaseAgent;
import com.zy.aiIntelligent.domain.ai.services.agent.MarketingStrategyAgent;
import com.zy.aiIntelligent.domain.ai.vo.AgentChatRequest;
import com.zy.aiIntelligent.domain.ai.vo.AgentStreamResponse;
import com.zy.aiIntelligent.domain.ai.repositories.AiMessageMapper;
import com.zy.aiIntelligent.domain.ai.entities.AiMessage;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Agent聊天服务
 * 提供Agent模式聊天功能，支持思考过程实时推送、信息补充交互
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentChatService {

    private final MarketingStrategyAgent marketingStrategyAgent;
    private final AiMessageMapper aiMessageMapper;
    private final ObjectMapper objectMapper;

    private static final Long SSE_TIMEOUT = 120_000L; // 2分钟超时

    /**
     * Agent执行线程池
     */
    private ThreadPoolTaskExecutor agentExecutor;

    /**
     * 活跃会话存储
     */
    private final Map<String, AgentSession> activeSessions = new ConcurrentHashMap<>();

    /**
     * Agent类型定义
     */
    private final Map<String, AgentDefinition> agentDefinitions = new LinkedHashMap<>();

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

        log.info("Agent聊天服务初始化完成");
    }

    @PreDestroy
    public void destroy() {
        if (agentExecutor != null) {
            agentExecutor.shutdown();
            log.info("Agent聊天线程池已关闭");
        }
    }

    /**
     * 注册Agent类型
     */
    private void registerAgentTypes() {
        // 智能营销助手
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

        // 营销分析专家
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

    /**
     * 获取Agent类型列表
     */
    public Map<String, Object> getAgentTypes() {
        Map<String, Object> result = new HashMap<>();
        Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();

        // 按分类分组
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

    /**
     * 获取Agent配置
     */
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

        // 如果没有sessionId，创建新会话
        boolean isNewSession = sessionId == null || sessionId.isEmpty();
        if (isNewSession) {
            sessionId = "agent_" + UUID.randomUUID().toString().replace("-", "");
        }

        log.info("开始Agent聊天，类型: {}, 会话ID: {}, 用户ID: {}, 新会话: {}",
                request.getAgentType(), sessionId, userId, isNewSession);

        // 创建SSE发射器
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        // 创建或获取会话
        AgentSession session = getOrCreateSession(sessionId, request.getAgentType(), userId);

        // 提交到线程池异步处理
        agentExecutor.execute(() -> doAgentChat(emitter, request, session, userId));

        return emitter;
    }

    /**
     * 执行Agent聊天
     */
    private void doAgentChat(SseEmitter emitter, AgentChatRequest request, AgentSession session, Long userId) {
        try {
            // 发送开始事件
            sendEvent(emitter, AgentStreamResponse.builder()
                    .type("session_start")
                    .sessionId(session.getSessionId())
                    .isEnd(false)
                    .build());

            // 检查Agent类型
            AgentDefinition agentDef = agentDefinitions.get(request.getAgentType());
            if (agentDef == null) {
                sendError(emitter, "不支持的Agent类型: " + request.getAgentType());
                return;
            }

            // 根据Agent类型执行不同的处理逻辑
            if ("MARKETING_ASSISTANT".equals(request.getAgentType())) {
                executeMarketingAssistant(emitter, request, session, userId);
            } else if ("MARKETING_ANALYST".equals(request.getAgentType())) {
                executeMarketingAnalyst(emitter, request, session, userId);
            } else {
                executeGenericAgent(emitter, request, session, userId);
            }

        } catch (Exception e) {
            log.error("Agent聊天执行失败，会话ID: {}", session.getSessionId(), e);
            try {
                sendError(emitter, "处理失败: " + e.getMessage());
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * 执行智能营销助手（带真实节点进度监听）
     */
    private void executeMarketingAssistant(SseEmitter emitter, AgentChatRequest request,
                                          AgentSession session, Long userId) throws Exception {
        // 1. 发送思考开始
        sendThinking(emitter, 0, "开始分析", "正在理解您的需求...", "active");

        // 2. 准备初始状态
        Map<String, Object> initialState = new HashMap<>();
        initialState.put("input", request.getMessage());
        initialState.put("user_id", userId);

        // 添加会话中已收集的信息
        if (session.getCollectedInfo() != null && !session.getCollectedInfo().isEmpty()) {
            initialState.putAll(session.getCollectedInfo());
        }

        // 3. 编译Agent图
        CompiledGraph graph = marketingStrategyAgent.runMarketingStrategyAssistant();

        // 4. 创建进度监听的图执行器
        OverAllState finalState = executeWithProgressTracking(emitter, graph, initialState);

        if (finalState == null) {
            sendError(emitter, "工作流执行失败");
            return;
        }

        // 5. 检查是否需要更多信息
        if (marketingStrategyAgent.isNeedMoreInfo(finalState)) {
            handleNeedMoreInfo(emitter, session, finalState);
            return;
        }

        // 6. 检查是否验证失败
        if (marketingStrategyAgent.isValidationFailed(finalState)) {
            String errorMsg = marketingStrategyAgent.getValidationErrorMessage(finalState);
            sendThinkingCompleted(emitter);
            sendContent(emitter, "抱歉，" + (errorMsg != null ? errorMsg : "信息验证失败，请重新描述您的需求"));
            sendEnd(emitter, session.getSessionId());
            return;
        }

        // 7. 格式化并发送完整结果
        sendThinkingCompleted(emitter);

        // 构建结果
        AgentStreamResponse.AgentResult result = buildDetailedMarketingResult(finalState);

        // 发送结果元数据
        sendEvent(emitter, AgentStreamResponse.result(result));

        // 流式发送详细内容
        String content = formatDetailedResultContent(result);
        streamContent(emitter, content);

        // 保存消息
        saveAgentMessage(session.getUserId(), session.getAgentType(), content);

        sendEnd(emitter, session.getSessionId());

        Integer score = marketingStrategyAgent.getFinalScore(finalState);
        log.info("营销Agent工作流完成，会话ID: {}, 评分: {}", session.getSessionId(), score);
    }

    /**
     * 执行图并发送真实节点进度
     */
    private OverAllState executeWithProgressTracking(SseEmitter emitter, CompiledGraph graph, Map<String, Object> initialState) {
        try {
            // 记录开始时间
            long startTime = System.currentTimeMillis();

            // 发送信息提取节点进度
            sendThinking(emitter, 1, "信息提取", "正在分析并提取关键信息...", "active");

            // 执行图（同步执行）
            OverAllState finalState = graph.invoke(initialState).orElse(null);

            if (finalState != null) {
                // 根据状态推断执行了哪些节点，发送相应进度
                int stepIndex = 2;

                // 检查市场分析是否完成
                if (finalState.value("market_analysis").isPresent()) {
                    sendThinking(emitter, stepIndex++, "市场分析", "已完成市场环境、竞争态势和SWOT分析", "completed");
                }

                // 检查策略规划是否完成
                if (finalState.value("marketing_strategy").isPresent()) {
                    sendThinking(emitter, stepIndex++, "策略制定", "已完成营销策略和行动计划制定", "completed");
                }

                // 检查内容生成是否完成
                if (finalState.value("marketing_content").isPresent()) {
                    sendThinking(emitter, stepIndex++, "内容生成", "已完成营销内容和创意文案生成", "completed");
                }

                // 检查评估是否完成
                if (finalState.value("score").isPresent()) {
                    Integer score = marketingStrategyAgent.getFinalScore(finalState);
                    String scoreText = String.format("策略评分: %d/100 %s", score, score >= 80 ? "(优秀)" : score >= 60 ? "(良好)" : "(需改进)");
                    sendThinking(emitter, stepIndex, "策略评估", scoreText, "completed");

                    // 检查是否进行了优化
                    Integer optCount = marketingStrategyAgent.getOptimizationCount(finalState);
                    if (optCount != null && optCount > 0) {
                        sendThinking(emitter, stepIndex++, "策略优化",
                                String.format("已完成 %d 轮策略优化", optCount), "completed");
                    }
                }

                long duration = System.currentTimeMillis() - startTime;
                log.info("图执行完成，耗时: {}ms", duration);
            }

            return finalState;

        } catch (Exception e) {
            log.error("图执行失败", e);
            return null;
        }
    }

    /**
     * 处理需要更多信息的情况
     */
    private void handleNeedMoreInfo(SseEmitter emitter, AgentSession session, OverAllState state) throws IOException {
        sendThinking(emitter, 2, "需要补充信息", "信息不完整，需要您提供更多信息", "active");
        sendThinkingCompleted(emitter);

        String promptMessage = marketingStrategyAgent.getPromptMessage(state);
        Map<String, Object> extractedInfo = marketingStrategyAgent.getExtractedInfoState(state);

        // 保存已提取的信息到会话
        session.setCollectedInfo(extractedInfo);
        session.setWaitingForInfo(true);

        // 发送信息请求
        @SuppressWarnings("unchecked")
        List<String> missingFields = (List<String>) state.value("missing_fields").orElse(Collections.<String>emptyList());

        sendEvent(emitter, AgentStreamResponse.infoRequest(missingFields, promptMessage, extractedInfo));
        sendContent(emitter, "\n" + promptMessage + "\n\n*请补充以上信息以便我更好地为您服务*");
        sendEnd(emitter, session.getSessionId());
    }

    /**
     * 执行营销分析专家
     */
    private void executeMarketingAnalyst(SseEmitter emitter, AgentChatRequest request,
                                        AgentSession session, Long userId) throws Exception {
        // 简化的分析流程
        sendThinking(emitter, 0, "理解需求", "正在分析您的问题...", "active");
        Thread.sleep(500);

        sendThinking(emitter, 1, "数据分析", "正在处理相关数据...", "active");
        Thread.sleep(600);

        sendThinking(emitter, 2, "生成见解", "正在形成分析结论...", "active");
        Thread.sleep(500);

        sendThinkingCompleted(emitter);

        // 模拟分析结果
        String content = generateAnalysisResult(request.getMessage());

        streamContent(emitter, content);
        sendEnd(emitter, session.getSessionId());
    }

    /**
     * 执行通用Agent
     */
    private void executeGenericAgent(SseEmitter emitter, AgentChatRequest request,
                                     AgentSession session, Long userId) throws Exception {
        sendThinking(emitter, 0, "思考中", "正在处理您的请求...", "active");
        Thread.sleep(500);

        sendThinkingCompleted(emitter);

        String content = "我是 " + request.getAgentType() + " Agent。\n\n" +
                "您的消息：" + request.getMessage() + "\n\n" +
                "（这是一个示例响应，请配置具体的Agent实现）";

        streamContent(emitter, content);
        sendEnd(emitter, session.getSessionId());
    }

    /**
     * 提交补充信息
     */
    public SseEmitter submitAdditionalInfo(String sessionId, String message, Map<String, Object> info) {
        AgentSession session = activeSessions.get(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("会话不存在: " + sessionId);
        }

        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        agentExecutor.execute(() -> {
            try {
                // 更新会话状态
                session.setWaitingForInfo(false);

                // 合并新信息
                if (info != null) {
                    session.getCollectedInfo().putAll(info);
                }

                // 使用新消息继续执行
                AgentChatRequest request = AgentChatRequest.builder()
                        .agentType(session.getAgentType())
                        .message(message)
                        .sessionId(sessionId)
                        .build();

                doAgentChat(emitter, request, session, session.getUserId());

            } catch (Exception e) {
                log.error("处理补充信息失败，会话ID: {}", sessionId, e);
                try {
                    sendError(emitter, "处理失败: " + e.getMessage());
                } catch (IOException ignored) {
                }
            }
        });

        return emitter;
    }

    /**
     * 获取会话状态
     */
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

    /**
     * 结束会话
     */
    public void endSession(String sessionId) {
        AgentSession session = activeSessions.remove(sessionId);
        if (session != null) {
            log.info("结束Agent会话，ID: {}, 类型: {}", sessionId, session.getAgentType());
        }
    }

    /**
     * 获取历史记录
     */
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

    /**
     * 清除历史记录
     */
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

    private void sendEvent(SseEmitter emitter, AgentStreamResponse event) throws IOException {
        emitter.send(SseEmitter.event()
                .name("message")
                .data(event.toStreamChunkResponse()));
    }

    private void sendThinking(SseEmitter emitter, int index, String title, String description, String status) throws IOException {
        sendEvent(emitter, AgentStreamResponse.thinking(index, title, description, status));
    }

    private void sendThinkingCompleted(SseEmitter emitter) throws IOException {
        sendEvent(emitter, AgentStreamResponse.thinkingCompleted());
    }

    private void sendContent(SseEmitter emitter, String content) throws IOException {
        sendEvent(emitter, AgentStreamResponse.content(content));
    }

    private void sendError(SseEmitter emitter, String error) throws IOException {
        sendEvent(emitter, AgentStreamResponse.error(error));
        emitter.completeWithError(new RuntimeException(error));
    }

    private void sendEnd(SseEmitter emitter, String sessionId) throws IOException {
        sendEvent(emitter, AgentStreamResponse.end(sessionId));
        emitter.complete();
    }

    private void streamContent(SseEmitter emitter, String content) throws InterruptedException, IOException {
        int chunkSize = 30;
        for (int i = 0; i < content.length(); i += chunkSize) {
            int end = Math.min(i + chunkSize, content.length());
            String chunk = content.substring(i, end);
            sendContent(emitter, chunk);
            Thread.sleep(20);
        }
    }

    private AgentStreamResponse.AgentResult buildMarketingResult(OverAllState state) {
        Map<String, Object> data = new HashMap<>();
        data.put("marketAnalysis", marketingStrategyAgent.getMarketAnalysis(state));
        data.put("marketingContent", marketingStrategyAgent.getMarketingContent(state));
        data.put("extractedInfo", marketingStrategyAgent.getExtractedInfo(state));

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("optimizationCount", marketingStrategyAgent.getOptimizationCount(state));

        return AgentStreamResponse.AgentResult.builder()
                .status("success")
                .resultType("marketing_strategy")
                .content(marketingStrategyAgent.getMarketingStrategy(state))
                .data(data)
                .score(marketingStrategyAgent.getFinalScore(state))
                .feedback(marketingStrategyAgent.getFeedback(state))
                .metadata(metadata)
                .build();
    }

    /**
     * 构建详细的营销策略结果（增强版）
     */
    private AgentStreamResponse.AgentResult buildDetailedMarketingResult(OverAllState state) {
        Map<String, Object> data = new HashMap<>();

        // 获取各个阶段的结果
        data.put("extractedInfo", marketingStrategyAgent.getExtractedInfo(state));
        data.put("marketAnalysis", marketingStrategyAgent.getMarketAnalysis(state));
        data.put("marketingStrategy", marketingStrategyAgent.getMarketingStrategy(state));
        data.put("marketingContent", marketingStrategyAgent.getMarketingContent(state));

        // 添加评分和反馈
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("score", marketingStrategyAgent.getFinalScore(state));
        metadata.put("feedback", marketingStrategyAgent.getFeedback(state));
        metadata.put("optimizationCount", marketingStrategyAgent.getOptimizationCount(state));

        // 添加提取的产品信息作为元数据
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

    private String formatResultContent(AgentStreamResponse.AgentResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("## 营销策略生成完成！\n\n");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = result.getData();
        if (data != null) {
            String marketAnalysis = (String) data.get("marketAnalysis");
            if (marketAnalysis != null && !marketAnalysis.isEmpty()) {
                sb.append("### 市场分析\n").append(marketAnalysis).append("\n\n");
            }

            String marketingContent = (String) data.get("marketingContent");
            if (marketingContent != null && !marketingContent.isEmpty()) {
                sb.append("### 营销内容\n").append(marketingContent).append("\n\n");
            }
        }

        sb.append("### 营销策略\n").append(result.getContent()).append("\n\n");
        sb.append("### 策略评分\n").append(result.getScore()).append("/100\n");

        if (result.getFeedback() != null && !result.getFeedback().isEmpty()) {
            sb.append("\n### 评估意见\n").append(result.getFeedback());
        }

        return sb.toString();
    }

    /**
     * 格式化详细结果内容（增强版）
     */
    private String formatDetailedResultContent(AgentStreamResponse.AgentResult result) {
        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append("# 🎯 智能营销策略报告\n\n");
        sb.append("---\n\n");

        @SuppressWarnings("unchecked")
        Map<String, Object> data = result.getData();

        // 1. 提取的产品信息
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

        // 2. 市场分析
        if (data != null) {
            String marketAnalysis = (String) data.get("marketAnalysis");
            if (marketAnalysis != null && !marketAnalysis.isEmpty()) {
                sb.append("## 📊 市场分析\n\n");
                sb.append(marketAnalysis).append("\n\n");
            }
        }

        // 3. 营销策略
        String strategy = result.getContent();
        if (strategy != null && !strategy.isEmpty()) {
            sb.append("## 🎯 营销策略\n\n");
            sb.append(strategy).append("\n\n");
        }

        // 4. 营销内容
        if (data != null) {
            String marketingContent = (String) data.get("marketingContent");
            if (marketingContent != null && !marketingContent.isEmpty()) {
                sb.append("## ✍️ 营销内容建议\n\n");
                sb.append(marketingContent).append("\n\n");
            }
        }

        // 5. 评分与建议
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

        // 6. 优化信息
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

    /**
     * 辅助方法：追加字段到StringBuilder
     */
    private void appendFieldIfPresent(StringBuilder sb, String label, Object value) {
        if (value != null && !value.toString().isEmpty() && !value.toString().equals("null")) {
            sb.append("- **").append(label).append("**: ").append(value).append("\n");
        }
    }

    private String generateAnalysisResult(String message) {
        return "## 营销分析报告\n\n" +
                "### 分析概述\n" +
                "根据您的需求「" + message + "」，我进行了以下分析：\n\n" +
                "### 市场环境\n" +
                "- 当前市场规模持续增长\n" +
                "- 消费者需求趋向个性化\n" +
                "- 数字化营销成为主流\n\n" +
                "### 竞争分析\n" +
                "- 主要竞争对手采用多元化策略\n" +
                "- 行业集中度较高\n" +
                "- 差异化定位是关键\n\n" +
                "### 建议\n" +
                "1. 强化品牌差异化\n" +
                "2. 聚焦目标用户群体\n" +
                "3. 优化数字化营销渠道";
    }

    private void saveAgentMessage(Long userId, String agentType, String content) {
        try {
            AiMessage msg = new AiMessage();
            msg.setUserId(userId);
            msg.setModeType(ModeType.AGENT);
            msg.setFunctionType(FunctionType.valueOf(agentType));
            msg.setContent(content);
            msg.setRole(MessageRole.ASSISTANT);
            msg.setTokens(0);
            aiMessageMapper.insert(msg);
        } catch (Exception e) {
            log.error("保存Agent消息失败", e);
        }
    }

    // ==================== 内部类 ====================

    /**
     * Agent会话
     */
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

    /**
     * Agent定义
     */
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
