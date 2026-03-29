package com.zy.aiIntelligent.domain.ai.services.agent;

import com.alibaba.cloud.ai.graph.*;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.zy.aiIntelligent.domain.ai.services.node.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.alibaba.cloud.ai.graph.action.AsyncEdgeAction.edge_async;
import static com.alibaba.cloud.ai.graph.action.AsyncNodeAction.node_async;
import static com.alibaba.cloud.ai.graph.StateGraph.END;
import static com.alibaba.cloud.ai.graph.StateGraph.START;

/**
 * 智能营销策略Agent
 * 根据用户提供的产品、公司等信息，制定可执行的营销策略和建议
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Component
public class MarketingStrategyAgent {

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
     * 运行智能营销策略助手
     *
     * @return 编译后的图
     * @throws GraphStateException 图状态异常
     */
    public CompiledGraph runMarketingStrategyAssistant() throws GraphStateException {
        // 状态工厂定义
        KeyStrategyFactory stateFactory = () -> {
            Map<String, KeyStrategy> strategies = new HashMap<>();
            strategies.put("input", new ReplaceStrategy());              // 用户原始输入
            strategies.put("validation_passed", new ReplaceStrategy());  // 验证是否通过
            strategies.put("error_message", new ReplaceStrategy());      // 错误信息
            strategies.put("missing_fields", new ReplaceStrategy());     // 缺失字段列表
            strategies.put("product_name", new ReplaceStrategy());       // 产品名称
            strategies.put("company_name", new ReplaceStrategy());       // 公司名称
            strategies.put("industry", new ReplaceStrategy());           // 所属行业
            strategies.put("target_audience", new ReplaceStrategy());     // 目标受众
            strategies.put("budget", new ReplaceStrategy());             // 营销预算
            strategies.put("timeline", new ReplaceStrategy());            // 营销时间线
            strategies.put("marketing_goal", new ReplaceStrategy());      // 营销目标
            strategies.put("market_analysis", new ReplaceStrategy());     // 市场分析结果
            strategies.put("marketing_strategy", new ReplaceStrategy());  // 营销策略
            strategies.put("marketing_content", new ReplaceStrategy());    // 营销内容
            strategies.put("score", new ReplaceStrategy());               // 策略评分
            strategies.put("feedback", new ReplaceStrategy());            // 评审反馈
            strategies.put("optimization_count", new ReplaceStrategy()); // 优化轮次
            strategies.put("flow_status", new ReplaceStrategy());        // 流程状态
            strategies.put("optimized", new ReplaceStrategy());           // 是否已优化
            return strategies;
        };

        // 构建状态图
        StateGraph graph = new StateGraph("智能营销策略助手", stateFactory)
                // 添加节点
                .addNode("extract_info", node_async(infoExtractionNode))
                .addNode("market_analysis", node_async(marketAnalysisNode))
                .addNode("plan_strategy", node_async(strategyPlanningNode))
                .addNode("generate_content", node_async(marketingContentNode))
                .addNode("evaluate_strategy", node_async(evaluationNode))
                .addNode("optimize_strategy", node_async(optimizationNode))

                // 添加边（定义流程）
                .addEdge(START, "extract_info")

                // 添加条件边（验证结果决定是否继续）
                .addConditionalEdges("extract_info",
                        edge_async(this::routeByValidation),
                        Map.of(
                                "validation_failed", END,
                                "proceed", "market_analysis"
                        ))

                .addEdge("market_analysis", "plan_strategy")
                .addEdge("plan_strategy", "generate_content")
                .addEdge("generate_content", "evaluate_strategy")

                // 添加条件边（根据评估结果决定是否优化）
                .addConditionalEdges("evaluate_strategy",
                        edge_async(this::routeByEvaluation),
                        Map.of(
                                "optimization_needed", "optimize_strategy",
                                "completed", END
                        ))

                // 优化后重新评估
                .addEdge("optimize_strategy", "evaluate_strategy");

        // 编译图
        return graph.compile();
    }

    /**
     * 根据验证结果路由到不同节点
     * 如果验证失败，直接结束流程并返回错误信息
     *
     * @param state 当前状态
     * @return 下一节点名称
     */
    private String routeByValidation(OverAllState state) {
        Boolean validationPassed = (Boolean) state.value("validation_passed").orElse(true);
        String flowStatus = (String) state.value("flow_status").orElse("");

        if ("validation_failed".equals(flowStatus) || !Boolean.TRUE.equals(validationPassed)) {
            return "validation_failed";
        }
        return "proceed";
    }

    /**
     * 根据评估结果路由到不同节点
     *
     * @param state 当前状态
     * @return 下一节点名称
     */
    private String routeByEvaluation(OverAllState state) {
        String flowStatus = (String) state.value("flow_status").orElse("");
        return flowStatus.isEmpty() ? "optimization_needed" : flowStatus;
    }

    /**
     * 从最终状态中提取营销策略
     *
     * @param finalState 最终状态
     * @return 营销策略
     */
    public String getMarketingStrategy(OverAllState finalState) {
        if (finalState == null) {
            return "未生成策略";
        }
        return (String) finalState.value("marketing_strategy").orElse("未生成策略");
    }

    /**
     * 从最终状态中提取营销内容
     *
     * @param finalState 最终状态
     * @return 营销内容
     */
    public String getMarketingContent(OverAllState finalState) {
        if (finalState == null) {
            return "未生成内容";
        }
        return (String) finalState.value("marketing_content").orElse("未生成内容");
    }

    /**
     * 获取市场分析结果
     *
     * @param finalState 最终状态
     * @return 市场分析
     */
    public String getMarketAnalysis(OverAllState finalState) {
        if (finalState == null) {
            return "未完成分析";
        }
        return (String) finalState.value("market_analysis").orElse("未完成分析");
    }

    /**
     * 获取提取的信息
     *
     * @param finalState 最终状态
     * @return 提取的信息
     */
    public Map<String, Object> getExtractedInfo(OverAllState finalState) {
        if (finalState == null) {
            return new HashMap<>();
        }
        Map<String, Object> info = new HashMap<>();
        info.put("product_name", finalState.value("product_name").orElse(""));
        info.put("company_name", finalState.value("company_name").orElse(""));
        info.put("industry", finalState.value("industry").orElse(""));
        info.put("target_audience", finalState.value("target_audience").orElse(""));
        info.put("budget", finalState.value("budget").orElse(""));
        info.put("timeline", finalState.value("timeline").orElse(""));
        info.put("marketing_goal", finalState.value("marketing_goal").orElse(""));
        return info;
    }

    /**
     * 获取最终评分
     *
     * @param finalState 最终状态
     * @return 评分
     */
    public Integer getFinalScore(OverAllState finalState) {
        if (finalState == null) {
            return 0;
        }
        return (Integer) finalState.value("score").orElse(0);
    }

    /**
     * 获取评审反馈
     *
     * @param finalState 最终状态
     * @return 反馈信息
     */
    public String getFeedback(OverAllState finalState) {
        if (finalState == null) {
            return "无反馈";
        }
        return (String) finalState.value("feedback").orElse("无反馈");
    }

    /**
     * 获取优化轮次
     *
     * @param finalState 最终状态
     * @return 优化轮次
     */
    public Integer getOptimizationCount(OverAllState finalState) {
        if (finalState == null) {
            return 0;
        }
        return (Integer) finalState.value("optimization_count").orElse(0);
    }

    /**
     * 检查验证是否通过
     *
     * @param finalState 最终状态
     * @return 验证是否通过
     */
    public Boolean isValidationPassed(OverAllState finalState) {
        if (finalState == null) {
            return false;
        }
        return (Boolean) finalState.value("validation_passed").orElse(true);
    }

    /**
     * 获取验证错误信息
     *
     * @param finalState 最终状态
     * @return 错误信息
     */
    public String getValidationErrorMessage(OverAllState finalState) {
        if (finalState == null) {
            return null;
        }
        return (String) finalState.value("error_message").orElse(null);
    }

    /**
     * 检查是否验证失败
     *
     * @param finalState 最终状态
     * @return 是否验证失败
     */
    public boolean isValidationFailed(OverAllState finalState) {
        if (finalState == null) {
            return false;
        }
        String flowStatus = (String) finalState.value("flow_status").orElse("");
        return "validation_failed".equals(flowStatus) || !Boolean.TRUE.equals(isValidationPassed(finalState));
    }
}
