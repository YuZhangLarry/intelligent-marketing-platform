package com.zy.aiIntelligent.domain.ai.services.agent;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.zy.aiIntelligent.domain.ai.orchestration.AgentOrchestrator;
import com.zy.aiIntelligent.domain.ai.orchestration.BaseAgent;
import com.zy.aiIntelligent.domain.ai.services.node.*;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 智能营销策略Agent
 * 根据用户提供的产品、公司等信息，制定可执行的营销策略和建议
 * 使用通用编排框架重构
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@Component
public class MarketingStrategyAgent extends BaseAgent {

    @Resource
    private MarketingInfoExtractionNode infoExtractionNode;

    @Resource
    private MarketAnalysisNode marketAnalysisNode;

    @Resource
    private StrategyPlanningNode strategyPlanningNode;

    @Resource
    private MarketingContentNode marketingContentNode;

    @Resource
    private StrategyEvaluationNode evaluationNode;

    @Resource
    private StrategyOptimizationNode optimizationNode;

    /**
     * 定义Agent流程
     */
    @Override
    protected AgentOrchestrator.AgentDefinition defineAgent() {
        return AgentOrchestrator.builder("智能营销策略助手")
                .stateKeys(
                        "input", "user_id", "is_follow_up",
                        "product_name", "company_name", "industry", "target_audience",
                        "budget", "timeline", "marketing_goal",
                        "market_analysis", "marketing_strategy", "marketing_content",
                        "score", "feedback", "improvement_suggestions_text",
                        "optimization_count", "extracted_info", "original_query",
                        "flow_status", "validation_passed", "need_more_info",
                        "missing_fields", "prompt_message", "error_message"
                )
                // 添加节点
                .addNode("extract_info", infoExtractionNode)
                .addNode("market_analysis", marketAnalysisNode)
                .addNode("plan_strategy", strategyPlanningNode)
                .addNode("generate_content", marketingContentNode)
                .addNode("evaluate_strategy", evaluationNode)
                .addNode("optimize_strategy", optimizationNode)
                // 添加边（定义流程）
                .addEdge(AgentOrchestrator.START, "extract_info")
                // 条件边：验证结果决定是否继续
                .addConditionalEdge("extract_info",
                        routeByValidation(),
                        new HashMap<String, String>() {{
                            put("need_more_info", AgentOrchestrator.END);
                            put("validation_failed", AgentOrchestrator.END);
                            put("proceed", "market_analysis");
                        }})
                .addEdge("market_analysis", "plan_strategy")
                .addEdge("plan_strategy", "generate_content")
                .addEdge("generate_content", "evaluate_strategy")
                // 条件边：根据评估结果决定是否优化
                .addConditionalEdge("evaluate_strategy",
                        routeByEvaluation(),
                        new HashMap<String, String>() {{
                            put("optimization_needed", "optimize_strategy");
                            put("completed", AgentOrchestrator.END);
                        }})
                // 优化后重新评估
                .addEdge("optimize_strategy", "evaluate_strategy")
                .build();
    }

    /**
     * 运行智能营销策略助手（保持向后兼容）
     */
    public CompiledGraph runMarketingStrategyAssistant() throws GraphStateException {
        return compile();
    }

    /**
     * 根据验证结果路由到不同节点
     */
    private EdgeAction routeByValidation() {
        return state -> {
            String flowStatus = getString(state, "flow_status");
            Boolean validationPassed = getBoolean(state, "validation_passed", true);
            Boolean needMoreInfo = getBoolean(state, "need_more_info", false);

            if ("need_more_info".equals(flowStatus) || Boolean.TRUE.equals(needMoreInfo)) {
                return "need_more_info";
            }

            if ("validation_failed".equals(flowStatus) || !Boolean.TRUE.equals(validationPassed)) {
                return "validation_failed";
            }

            return "proceed";
        };
    }

    /**
     * 根据评估结果路由到不同节点
     */
    private EdgeAction routeByEvaluation() {
        return state -> routeByFlowStatus(state, "optimization_needed");
    }

    /**
     * 检查是否需要更多信息
     */
    public boolean isNeedMoreInfo(OverAllState finalState) {
        if (finalState == null) {
            return false;
        }
        return getBoolean(finalState, "need_more_info", false);
    }

    /**
     * 获取提示消息
     */
    public String getPromptMessage(OverAllState finalState) {
        if (finalState == null) {
            return null;
        }
        return getString(finalState, "prompt_message");
    }

    /**
     * 获取已提取的信息
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getExtractedInfoState(OverAllState finalState) {
        if (finalState == null) {
            return new HashMap<>();
        }
        Object info = finalState.value("extracted_info").orElse(new HashMap<>());
        if (info instanceof Map) {
            return (Map<String, Object>) info;
        }
        return new HashMap<>();
    }

    /**
     * 从最终状态中提取营销策略
     */
    public String getMarketingStrategy(OverAllState finalState) {
        if (finalState == null) {
            return "未生成策略";
        }
        return getString(finalState, "marketing_strategy");
    }

    /**
     * 从最终状态中提取营销内容
     */
    public String getMarketingContent(OverAllState finalState) {
        if (finalState == null) {
            return "未生成内容";
        }
        return getString(finalState, "marketing_content");
    }

    /**
     * 获取市场分析结果
     */
    public String getMarketAnalysis(OverAllState finalState) {
        if (finalState == null) {
            return "未完成分析";
        }
        return getString(finalState, "market_analysis");
    }

    /**
     * 获取提取的信息
     */
    public Map<String, Object> getExtractedInfo(OverAllState finalState) {
        if (finalState == null) {
            return new HashMap<>();
        }
        Map<String, Object> info = new HashMap<>();
        info.put("product_name", getString(finalState, "product_name"));
        info.put("company_name", getString(finalState, "company_name"));
        info.put("industry", getString(finalState, "industry"));
        info.put("target_audience", getString(finalState, "target_audience"));
        info.put("budget", getDouble(finalState, "budget", 0.0));
        info.put("timeline", getString(finalState, "timeline"));
        info.put("marketing_goal", getString(finalState, "marketing_goal"));
        return info;
    }

    /**
     * 获取最终评分
     */
    public Integer getFinalScore(OverAllState finalState) {
        if (finalState == null) {
            return 0;
        }
        return getInteger(finalState, "score", 0);
    }

    /**
     * 获取评审反馈
     */
    public String getFeedback(OverAllState finalState) {
        if (finalState == null) {
            return "无反馈";
        }
        return getString(finalState, "feedback");
    }

    /**
     * 获取优化轮次
     */
    public Integer getOptimizationCount(OverAllState finalState) {
        if (finalState == null) {
            return 0;
        }
        return getInteger(finalState, "optimization_count", 0);
    }

    /**
     * 检查验证是否通过
     */
    public Boolean isValidationPassed(OverAllState finalState) {
        if (finalState == null) {
            return false;
        }
        return getBoolean(finalState, "validation_passed", true);
    }

    /**
     * 获取验证错误信息
     */
    public String getValidationErrorMessage(OverAllState finalState) {
        if (finalState == null) {
            return null;
        }
        return getString(finalState, "error_message");
    }

    /**
     * 检查是否验证失败
     */
    public boolean isValidationFailed(OverAllState finalState) {
        if (finalState == null) {
            return false;
        }
        String flowStatus = getString(finalState, "flow_status");
        return "validation_failed".equals(flowStatus) || !Boolean.TRUE.equals(isValidationPassed(finalState));
    }
}
