package com.zy.aiIntelligent.domain.ai.services.agent;

import com.alibaba.cloud.ai.graph.*;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.zy.aiIntelligent.domain.ai.services.node.ContentNode;
import com.zy.aiIntelligent.domain.ai.services.node.ImprovementNode;
import com.zy.aiIntelligent.domain.ai.services.node.InformationExtractionNode;
import com.zy.aiIntelligent.domain.ai.services.node.ScoreNode;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.alibaba.cloud.ai.graph.StateGraph.END;
import static com.alibaba.cloud.ai.graph.action.AsyncEdgeAction.edge_async;
import static com.alibaba.cloud.ai.graph.action.AsyncNodeAction.node_async;
import static com.alibaba.cloud.ai.graph.StateGraph.START;

@Component
public class XhsTravelAgent {

    @Resource
    private ContentNode contentNode;

    @Resource
    private InformationExtractionNode informationExtractionNode;

    @Resource
    private ScoreNode scoreNode;

    @Resource
    private ImprovementNode improvementNode;

    /**
     * 运行旅行助手
     *
     * @return 最终状态
     * @throws GraphStateException 图状态异常
     */
    public CompiledGraph runTravelAssistant() throws GraphStateException {
        // 状态工厂定义
        KeyStrategyFactory stateFactory = () -> {
            Map<String, KeyStrategy> strategies = new HashMap<>();
            strategies.put("input", new ReplaceStrategy());           // 用户原始查询
            strategies.put("city", new ReplaceStrategy());            // 目标城市
            strategies.put("people_count", new ReplaceStrategy());    // 出行人数
            strategies.put("days", new ReplaceStrategy());            // 旅行天数
            strategies.put("budget", new ReplaceStrategy());          // 预算金额
            strategies.put("travel_content", new ReplaceStrategy());  // 旅行攻略内容
            strategies.put("feedback", new ReplaceStrategy());        // 评分反馈
            strategies.put("flow_status", new ReplaceStrategy());     // 流程状态
            strategies.put("improved", new ReplaceStrategy());        // 是否已改进标记
            return strategies;
        };
        // 构建状态图 - 关键：设置入口节点
        StateGraph graph = new StateGraph("小红书旅游推荐助手", stateFactory)
                .addNode("extract_info", node_async(informationExtractionNode))
                .addNode("generate_content", node_async(contentNode))
                .addNode("score_content", node_async(scoreNode))
                .addNode("improve_content", node_async(improvementNode))
                .addEdge(START, "extract_info")
                .addEdge("extract_info", "generate_content")
                .addEdge("generate_content", "score_content")
                .addConditionalEdges("score_content",
                        edge_async(this::routeByScore),
                        Map.of(
                                "optimization_needed", "improve_content",
                                "completed", END
                        ))
                .addEdge("improve_content", "score_content");

        // 编译图
        return graph.compile();
    }

    /**
     * 从最终状态中提取旅行内容
     *
     * @param finalState 最终状态
     * @return 旅行内容
     */
    public String getTravelContent(OverAllState finalState) {
        if (finalState == null) {
            return "未生成内容";
        }
        return finalState.value("travel_content", "未生成内容");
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
        return finalState.value("extracted_info", new HashMap<>());
    }

    /**
     * 获取最终评分
     *
     * @param finalState 最终状态
     * @return 评分
     */
    public Double getFinalScore(OverAllState finalState) {
        if (finalState == null) {
            return 0.0;
        }
        return finalState.value("score", 0.0);
    }
    /**
     * 根据评分结果路由到不同节点
     */
    private String routeByScore(OverAllState state) {
        String flowStatus = state.value("flow_status", "");
        return flowStatus.isEmpty() ? "optimization_needed" : flowStatus;
    }
}