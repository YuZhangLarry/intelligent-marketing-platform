package com.zy.aiIntelligent.domain.ai.services.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.alibaba.cloud.ai.graph.utils.TryConsumer.log;

/**
 * 营销策略规划节点
 * 基于市场分析结果制定详细的营销策略
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Component
public class StrategyPlanningNode implements NodeAction {

    @Autowired
    private ChatModel chatModel;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String productName = String.valueOf(state.value("product_name").orElse(""));
        String companyName = String.valueOf(state.value("company_name").orElse(""));
        String industry = String.valueOf(state.value("industry").orElse(""));
        String targetAudience = String.valueOf(state.value("target_audience").orElse(""));
        String budget = String.valueOf(state.value("budget").orElse(""));
        String timeline = String.valueOf(state.value("timeline").orElse(""));
        String marketingGoal = String.valueOf(state.value("marketing_goal").orElse(""));
        String marketAnalysis = String.valueOf(state.value("market_analysis").orElse(""));

        String promptText = "你是一位资深的营销策划专家，请基于市场分析结果，为以下产品制定详细的营销策略：\n\n" +
                "产品信息：\n" +
                "- 产品名称：" + productName + "\n" +
                "- 公司名称：" + companyName + "\n" +
                "- 所属行业：" + industry + "\n" +
                "- 目标受众：" + targetAudience + "\n" +
                "- 营销预算：" + budget + "万元\n" +
                "- 营销时间：" + timeline + "\n" +
                "- 营销目标：" + marketingGoal + "\n\n" +
                "市场分析参考：\n" + marketAnalysis + "\n\n" +
                "请按照ReAct（Reasoning + Action）方式制定完整的营销策略：\n\n" +
                "1. Reasoning阶段：分析产品核心卖点、制定资源分配方案、选择营销渠道组合\n" +
                "2. Action阶段：制定品牌定位、设计渠道策略、规划内容日历、设计用户获取路径\n\n" +
                "策略框架要求：\n" +
                "品牌定位策略 - 核心价值主张、品牌个性和调性、差异化定位\n" +
                "渠道策略 - 线上渠道组合、线下渠道、预算分配\n" +
                "内容策略 - 主题规划、形式创意、发布安排\n" +
                "促销策略 - 优惠活动、用户运营、口碑传播\n" +
                "数据指标 - 品牌指标、获客指标、转化指标、留存指标";

        ReactAgent planningAgent = ReactAgent.builder()
                .name("strategy_planning_agent")
                .model(chatModel)
                .systemPrompt(promptText)
                .instruction("制定详细、可执行的营销策略，包含品牌定位、渠道策略、内容策略、促销策略和数据指标")
                .build();

        String strategy = planningAgent.call("").getText();

        log.info("策略规划节点完成: " + strategy);

        Map<String, Object> result = new HashMap<>();
        result.put("marketing_strategy", strategy);
        result.put("product_name", productName);
        result.put("company_name", companyName);
        result.put("budget", budget);
        result.put("timeline", timeline);

        return result;
    }
}
