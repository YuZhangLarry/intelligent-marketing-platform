package com.zy.aiIntelligent.domain.ai.services;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestChain;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestContext;
import com.zy.aiIntelligent.domain.ai.entities.AiMessage;
import com.zy.aiIntelligent.domain.ai.entities.ChatBot;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import com.zy.aiIntelligent.domain.ai.repositories.AiMessageMapper;
import com.zy.aiIntelligent.domain.ai.service.ChatBotService;
import com.zy.aiIntelligent.domain.ai.services.agent.MarketingStrategyAgent;
import com.zy.aiIntelligent.domain.ai.services.node.MarketingInfoExtractionNode;
import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import com.zy.aiIntelligent.shared.exception.BusinessException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 交互式营销助手服务
 * 支持人机对话，引导用户逐步完善营销需求
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@Service
public class InteractiveMarketingService {

    @Resource
    private MarketingStrategyAgent marketingStrategyAgent;

    @Resource
    private MarketingSessionManager sessionManager;

    @Resource
    private AiMessageMapper aiMessageMapper;

    @Resource
    private ChatBotService chatBotService;

    @Autowired
    private ChatModel chatModel;

    @Resource
    private AiRequestChain aiRequestChain;

    /**
     * 会话状态
     */
    private final Map<String, SessionState> sessions = new ConcurrentHashMap<>();

    public static class SessionState {
        private String sessionId;
        private Long userId;
        private Map<String, Object> extractedInfo;
        private String conversationId;
        private long lastUpdateTime;

        public SessionState(String sessionId, Long userId) {
            this.sessionId = sessionId;
            this.userId = userId;
            this.extractedInfo = new HashMap<>();
            this.lastUpdateTime = System.currentTimeMillis();
        }

        public void updateExtractedInfo(Map<String, Object> updates) {
            if (updates != null) {
                this.extractedInfo.putAll(updates);
            }
            this.lastUpdateTime = System.currentTimeMillis();
        }
    }

    /**
     * 交互式会话请求参数
     */
    public static class ChatRequest {
        private String sessionId;
        private String message;

        public String getSessionId() {
            return sessionId;
        }

        public void setSessionId(String sessionId) {
            this.sessionId = sessionId;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    /**
     * 交互式会话响应
     */
    public static class ChatResponse {
        private String sessionId;
        private String reply;
        private boolean needMoreInfo;
        private boolean isCompleted;
        private Map<String, Object> data;

        public ChatResponse(String reply) {
            this.reply = reply;
        }

        public String getSessionId() {
            return sessionId;
        }

        public void setSessionId(String sessionId) {
            this.sessionId = sessionId;
        }

        public String getReply() {
            return reply;
        }

        public void setReply(String reply) {
            this.reply = reply;
        }

        public boolean isNeedMoreInfo() {
            return needMoreInfo;
        }

        public void setNeedMoreInfo(boolean needMoreInfo) {
            this.needMoreInfo = needMoreInfo;
        }

        public boolean isCompleted() {
            return isCompleted;
        }

        public void setCompleted(boolean completed) {
            isCompleted = completed;
        }

        public Map<String, Object> getData() {
            return data;
        }

        public void setData(Map<String, Object> data) {
            this.data = data;
        }
    }

    /**
     * 开始新会话
     */
    public ChatResponse startNewSession(String userMessage) {
        Long userId = getUserId();
        String sessionId = UUID.randomUUID().toString();

        log.info("开始新的营销助手会话，sessionId: {}, userId: {}, 首条消息: {}", sessionId, userId, userMessage);

        // 违禁词检查 + 积分扣除（责任链）
        aiRequestChain.execute(AiRequestContext.builder()
                .userId(userId)
                .content(userMessage)
                .pointsConfigKey("ai.marketing_cost_per_request")
                .defaultPointsCost(5)
                .pointsSource(PointsSource.AI_MARKETING)
                .refId(sessionId)
                .refType("INTERACTIVE_MARKETING")
                .insufficientMessage("积分不足，营销策略生成需要%d积分，请先充值")
                .remarkTemplate("AI营销策略生成消耗%d积分")
                .build());

        // 创建会话状态
        SessionState sessionState = new SessionState(sessionId, userId);
        sessions.put(sessionId, sessionState);

        // 执行信息提取
        ChatResponse response = processMessage(sessionId, userId, userMessage, new HashMap<>(), false);

        // 保存消息到数据库
        String botId = getMarketingBotId();
        saveMessages(userId, botId, userMessage, response.getReply());

        return response;
    }

    /**
     * 发送消息（继续会话）
     */
    public ChatResponse sendMessage(String sessionId, String message) {
        SessionState sessionState = sessions.get(sessionId);
        if (sessionState == null) {
            throw new IllegalArgumentException("会话不存在或已过期");
        }

        sessionState.lastUpdateTime = System.currentTimeMillis();

        log.debug("处理消息，sessionId: {}, message: {}", sessionId, message);

        // 违禁词检查（仅敏感词，不扣积分 - 同一会话只在首次扣积分）
        aiRequestChain.execute(AiRequestContext.builder()
                .userId(sessionState.userId)
                .content(message)
                .build());

        ChatResponse response = processMessage(sessionId, sessionState.userId, message, sessionState.extractedInfo, true);

        // 保存消息到数据库
        String botId = getMarketingBotId();
        saveMessages(sessionState.userId, botId, message, response.getReply());

        return response;
    }

    /**
     * 处理消息
     */
    private ChatResponse processMessage(String sessionId, Long userId, String message,
                                        Map<String, Object> existingInfo, boolean isFollowUp) {
        ChatResponse response = new ChatResponse("");
        response.setSessionId(sessionId);

        // 构建初始状态
        Map<String, Object> initialState = new HashMap<>();
        initialState.put("input", message);
        initialState.put("user_id", userId);
        initialState.put("optimization_count", 0);

        // 添加已有信息
        if (existingInfo != null && !existingInfo.isEmpty()) {
            initialState.putAll(existingInfo);
        }

        if (isFollowUp) {
            initialState.put("is_follow_up", true);
        }

        try {
            // 运行信息提取节点
            CompiledGraph graph = marketingStrategyAgent.runMarketingStrategyAssistant();

            // 只运行到信息提取完成
            CompletableFuture<OverAllState> future = CompletableFuture.supplyAsync(() -> {
                return graph.invoke(initialState).orElse(null);
            });

            OverAllState finalState = future.get();

            if (finalState == null) {
                response.setReply("处理过程中出现错误，请重试");
                return response;
            }

            // 检查是否需要更多信息
            if (marketingStrategyAgent.isNeedMoreInfo(finalState)) {
                String promptMsg = marketingStrategyAgent.getPromptMessage(finalState);
                Map<String, Object> extractedInfo = marketingStrategyAgent.getExtractedInfoState(finalState);

                // 更新会话状态
                SessionState sessionState = sessions.get(sessionId);
                if (sessionState != null) {
                    sessionState.updateExtractedInfo(extractedInfo);
                }

                response.setReply(promptMsg);
                response.setNeedMoreInfo(true);
                response.setData(extractedInfo);

                log.info("需要更多信息，sessionId: {}, 已提取: {}", sessionId, extractedInfo);
                return response;
            }

            // 检查是否验证失败
            if (marketingStrategyAgent.isValidationFailed(finalState)) {
                String errorMsg = marketingStrategyAgent.getValidationErrorMessage(finalState);
                response.setReply(errorMsg != null ? errorMsg : "输入信息有误，请重新描述您的需求");
                response.setNeedMoreInfo(true);
                return response;
            }

            // 信息完整，继续执行完整流程
            return executeFullWorkflow(sessionId, finalState);

        } catch (Exception e) {
            log.error("处理消息失败，sessionId: {}", sessionId, e);
            response.setReply("处理过程中出现错误：" + e.getMessage());
            response.setNeedMoreInfo(false);
        }

        return response;
    }

    /**
     * 执行完整的营销策略生成流程
     */
    private ChatResponse executeFullWorkflow(String sessionId, OverAllState currentState) {
        ChatResponse response = new ChatResponse("");
        response.setSessionId(sessionId);

        log.info("信息完整，开始执行完整营销策略生成，sessionId: {}", sessionId);

        try {
            // 获取当前状态的所有数据，用于继续执行
            Map<String, Object> currentData = new HashMap<>();

            // 复制已提取的信息字段
            String[] dataFields = {
                "input", "user_id", "optimization_count",
                "product_name", "company_name", "industry", "target_audience",
                "budget", "timeline", "marketing_goal",
                "extracted_info", "original_query"
            };

            for (String field : dataFields) {
                currentState.value(field).ifPresent(value -> currentData.put(field, value));
            }

            // 异步执行完整流程
            CompletableFuture.runAsync(() -> {
                try {
                    OverAllState finalState = marketingStrategyAgent.runMarketingStrategyAssistant()
                            .invoke(currentData).orElse(null);

                    if (finalState != null) {
                        handleCompletedWorkflow(sessionId, finalState);
                    }
                } catch (Exception e) {
                    log.error("执行完整流程失败，sessionId: {}", sessionId, e);
                    handleWorkflowError(sessionId, e.getMessage());
                }
            });

            // 立即返回，告知用户正在生成
            response.setReply("好的，我已经了解您的需求。正在为您分析市场并制定营销策略，这个过程可能需要30-60秒，请稍候...");
            response.setNeedMoreInfo(false);
            response.setCompleted(false);

            return response;

        } catch (Exception e) {
            log.error("启动完整流程失败，sessionId: {}", sessionId, e);
            response.setReply("启动营销策略生成失败：" + e.getMessage());
            response.setNeedMoreInfo(false);
            return response;
        }
    }

    /**
     * 处理完成的工作流
     */
    private void handleCompletedWorkflow(String sessionId, OverAllState finalState) {
        SessionState sessionState = sessions.get(sessionId);
        if (sessionState == null) {
            return;
        }

        log.info("营销策略生成完成，sessionId: {}", sessionId);

        // 保存结果到会话状态，等待用户查询
        Map<String, Object> result = buildWorkflowResult(finalState);
        sessionState.extractedInfo.put("workflow_result", result);
        sessionState.extractedInfo.put("workflow_completed", true);
        sessionState.lastUpdateTime = System.currentTimeMillis();
    }

    /**
     * 处理工作流错误
     */
    private void handleWorkflowError(String sessionId, String errorMessage) {
        SessionState sessionState = sessions.get(sessionId);
        if (sessionState == null) {
            return;
        }

        log.error("营销策略生成失败，sessionId: {}, 错误: {}", sessionId, errorMessage);

        sessionState.extractedInfo.put("workflow_error", errorMessage);
        sessionState.extractedInfo.put("workflow_completed", true);
        sessionState.lastUpdateTime = System.currentTimeMillis();
    }

    /**
     * 构建工作流结果
     */
    private Map<String, Object> buildWorkflowResult(OverAllState state) {
        Map<String, Object> result = new HashMap<>();

        result.put("status", "completed");
        result.put("extractedInfo", marketingStrategyAgent.getExtractedInfo(state));
        result.put("marketAnalysis", marketingStrategyAgent.getMarketAnalysis(state));
        result.put("marketingStrategy", marketingStrategyAgent.getMarketingStrategy(state));
        result.put("marketingContent", marketingStrategyAgent.getMarketingContent(state));
        result.put("score", marketingStrategyAgent.getFinalScore(state));
        result.put("feedback", marketingStrategyAgent.getFeedback(state));
        result.put("optimizationCount", marketingStrategyAgent.getOptimizationCount(state));

        return result;
    }

    /**
     * 获取会话结果（轮询用）
     */
    public Map<String, Object> getSessionResult(String sessionId) {
        SessionState sessionState = sessions.get(sessionId);
        if (sessionState == null) {
            throw new IllegalArgumentException("会话不存在或已过期");
        }

        Boolean isCompleted = (Boolean) sessionState.extractedInfo.get("workflow_completed");
        if (Boolean.TRUE.equals(isCompleted)) {
            Object result = sessionState.extractedInfo.get("workflow_result");
            Object error = sessionState.extractedInfo.get("workflow_error");

            Map<String, Object> response = new HashMap<>();
            response.put("sessionId", sessionId);

            if (error != null) {
                response.put("status", "failed");
                response.put("error", error);
            } else if (result != null) {
                response.put("status", "completed");
                response.putAll((Map<String, Object>) result);
            } else {
                response.put("status", "processing");
            }

            return response;
        }

        // 还在处理中
        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", sessionId);
        response.put("status", "processing");
        response.put("message", "正在生成营销策略...");

        return response;
    }

    /**
     * 删除会话
     */
    public void deleteSession(String sessionId) {
        sessions.remove(sessionId);
        sessionManager.deleteSession(sessionId);
        log.info("删除营销助手会话，sessionId: {}", sessionId);
    }

    /**
     * 获取当前用户ID
     */
    private Long getUserId() {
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

    /**
     * 获取或查找营销策略机器人的botId
     */
    private String getMarketingBotId() {
        java.util.List<ChatBot> bots = chatBotService.getBotsByFunctionType(FunctionType.STRATEGY_ANALYSIS);
        if (bots != null && !bots.isEmpty()) {
            return bots.get(0).getBotId();
        }
        return null;
    }

    /**
     * 保存用户消息和助手回复到ai_message表
     */
    private void saveMessages(Long userId, String botId, String userMessage, String assistantReply) {
        if (botId == null) return;
        try {
            AiMessage userMsg = new AiMessage();
            userMsg.setUserId(userId);
            userMsg.setBotId(botId);
            userMsg.setModeType(ModeType.AGENT);
            userMsg.setFunctionType(FunctionType.STRATEGY_ANALYSIS);
            userMsg.setContent(userMessage);
            userMsg.setRole(MessageRole.USER);
            userMsg.setTokens(0);
            aiMessageMapper.insert(userMsg);

            AiMessage assistantMsg = new AiMessage();
            assistantMsg.setUserId(userId);
            assistantMsg.setBotId(botId);
            assistantMsg.setModeType(ModeType.AGENT);
            assistantMsg.setFunctionType(FunctionType.STRATEGY_ANALYSIS);
            assistantMsg.setContent(assistantReply);
            assistantMsg.setRole(MessageRole.ASSISTANT);
            assistantMsg.setTokens(0);
            aiMessageMapper.insert(assistantMsg);
        } catch (Exception e) {
            log.error("保存交互式营销消息失败", e);
        }
    }

}
