package com.zy.aiIntelligent.domain.ai.services;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import cn.dev33.satoken.stp.StpUtil;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestChain;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestContext;
import com.zy.aiIntelligent.domain.ai.services.agent.MarketingStrategyAgent;
import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import com.zy.aiIntelligent.shared.exception.BusinessException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 营销策略服务
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@Service
public class MarketingService {

    @Resource
    private MarketingStrategyAgent marketingStrategyAgent;

    @Resource
    private AiRequestChain aiRequestChain;

    // 存储执行中的任务状态
    private final Map<String, OverAllState> taskStates = new ConcurrentHashMap<>();

    /**
     * 异步生成营销策略
     *
     * @param input 用户输入
     * @return 任务ID
     */
    public String generateStrategyAsync(String input) {
        String taskId = UUID.randomUUID().toString();

        try {
            // 违禁词检查 + 积分扣除（责任链）
            Long userId = getCurrentUserId();
            aiRequestChain.execute(AiRequestContext.builder()
                    .userId(userId)
                    .content(input)
                    .pointsConfigKey("ai.marketing_cost_per_request")
                    .defaultPointsCost(5)
                    .pointsSource(PointsSource.AI_MARKETING)
                    .refId(taskId)
                    .refType("MARKETING")
                    .insufficientMessage("积分不足，营销策略生成需要%d积分，请先充值")
                    .remarkTemplate("AI营销策略生成消耗%d积分")
                    .build());

            CompiledGraph graph = marketingStrategyAgent.runMarketingStrategyAssistant();

            Map<String, Object> initialState = new HashMap<>();
            initialState.put("input", input);
            initialState.put("optimization_count", 0);

            CompletableFuture.runAsync(() -> {
                try {
                    OverAllState finalState = graph.invoke(initialState).orElse(null);
                    taskStates.put(taskId, finalState);
                    log.info("营销策略生成完成，taskId: {}", taskId);
                } catch (Exception e) {
                    log.error("营销策略生成失败，taskId: {}", taskId, e);
                    Map<String, Object> errorState = new HashMap<>();
                    errorState.put("error", e.getMessage());
                    taskStates.put(taskId, new OverAllState(errorState));
                }
            });

            return taskId;

        } catch (Exception e) {
            log.error("启动营销策略生成失败", e);
            throw new RuntimeException("启动失败: " + e.getMessage(), e);
        }
    }

    /**
     * 同步生成营销策略
     *
     * @param input 用户输入
     * @return 生成结果
     */
    public Map<String, Object> generateStrategySync(String input) {
        try {
            log.info("同步生成营销策略，input: {}", input);

            // 违禁词检查 + 积分扣除（责任链）
            Long userId = getCurrentUserId();
            String taskId = UUID.randomUUID().toString();
            aiRequestChain.execute(AiRequestContext.builder()
                    .userId(userId)
                    .content(input)
                    .pointsConfigKey("ai.marketing_cost_per_request")
                    .defaultPointsCost(5)
                    .pointsSource(PointsSource.AI_MARKETING)
                    .refId(taskId)
                    .refType("MARKETING")
                    .insufficientMessage("积分不足，营销策略生成需要%d积分，请先充值")
                    .remarkTemplate("AI营销策略生成消耗%d积分")
                    .build());

            CompiledGraph graph = marketingStrategyAgent.runMarketingStrategyAssistant();

            Map<String, Object> initialState = new HashMap<>();
            initialState.put("input", input);
            initialState.put("optimization_count", 0);

            OverAllState finalState = graph.invoke(initialState).orElse(null);

            return buildResult(finalState);

        } catch (Exception e) {
            log.error("营销策略生成失败", e);
            throw new RuntimeException("生成失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取任务结果
     *
     * @param taskId 任务ID
     * @return 结果
     */
    public Map<String, Object> getTaskResult(String taskId) {
        OverAllState state = taskStates.get(taskId);

        if (state == null) {
            throw new IllegalArgumentException("任务不存在");
        }

        return buildResult(state);
    }

    /**
     * 构建结果
     *
     * @param state 状态
     * @return 结果Map
     */
    private Map<String, Object> buildResult(OverAllState state) {
        Map<String, Object> result = new HashMap<>();

        // 记录状态调试信息
        log.debug("构建结果，flow_status={}, optimization_count={}",
                state.value("flow_status").orElse("null"),
                state.value("optimization_count").orElse("null"));

        // 检查是否需要更多信息（人机交互）
        if (marketingStrategyAgent.isNeedMoreInfo(state)) {
            result.put("status", "need_more_info");
            result.put("promptMessage", marketingStrategyAgent.getPromptMessage(state));
            result.put("extractedInfo", marketingStrategyAgent.getExtractedInfoState(state));
            result.put("message", "需要更多信息");
            log.info("需要用户提供更多信息");
            return result;
        }

        // 检查是否有错误
        String error = (String) state.value("error").orElse(null);
        if (error != null) {
            result.put("status", "failed");
            result.put("error", error);
            return result;
        }

        // 检查是否验证失败
        if (marketingStrategyAgent.isValidationFailed(state)) {
            result.put("status", "validation_failed");
            result.put("message", "信息验证失败");
            result.put("error", marketingStrategyAgent.getValidationErrorMessage(state));
            return result;
        }

        // 获取优化次数
        Integer optimizationCount = marketingStrategyAgent.getOptimizationCount(state);

        // 检查是否完成（flow_status="completed" 或已达到最大优化次数）
        String flowStatus = (String) state.value("flow_status").orElse("");
        Integer score = marketingStrategyAgent.getFinalScore(state);

        // 判断是否完成：flow_status 为 completed，或者有评分说明至少经过了一轮评估
        boolean isCompleted = "completed".equals(flowStatus) ||
                (score != null && !"optimization_needed".equals(flowStatus));

        if (isCompleted) {
            result.put("status", "completed");
            result.put("extractedInfo", marketingStrategyAgent.getExtractedInfo(state));
            result.put("marketAnalysis", marketingStrategyAgent.getMarketAnalysis(state));
            result.put("marketingStrategy", marketingStrategyAgent.getMarketingStrategy(state));
            result.put("marketingContent", marketingStrategyAgent.getMarketingContent(state));
            result.put("score", score);
            result.put("feedback", marketingStrategyAgent.getFeedback(state));
            result.put("optimizationCount", optimizationCount);
            log.info("营销策略生成完成，评分: {}, 优化次数: {}", score, optimizationCount);
        } else {
            result.put("status", "processing");
            result.put("message", "策略生成中...");
            log.debug("策略仍在处理中，flow_status: {}", flowStatus);
        }

        return result;
    }

    /**
     * 获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        Object loginId = StpUtil.getLoginId();
        if (loginId == null) {
            throw new BusinessException(401, "请先登录");
        }
        if (loginId instanceof String) {
            return Long.valueOf((String) loginId);
        } else if (loginId instanceof Long) {
            return (Long) loginId;
        } else if (loginId instanceof Integer) {
            return ((Integer) loginId).longValue();
        }
        throw new BusinessException(401, "不支持的用户ID类型");
    }
}
