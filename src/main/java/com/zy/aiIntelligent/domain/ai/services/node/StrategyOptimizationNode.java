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
 * 策略优化节点
 * 根据评估意见优化营销策略和内容
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Component
public class StrategyOptimizationNode implements NodeAction {

    @Autowired
    private ChatModel chatModel;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String productName = String.valueOf(state.value("product_name").orElse(""));
        String companyName = String.valueOf(state.value("company_name").orElse(""));
        String budget = String.valueOf(state.value("budget").orElse(""));
        String marketingStrategy = String.valueOf(state.value("marketing_strategy").orElse(""));
        String feedback = String.valueOf(state.value("feedback").orElse(""));
        String improvementSuggestions = String.valueOf(state.value("improvement_suggestions").orElse(""));
        int optimizationCount = (Integer) state.value("optimization_count").orElse(0);

        String promptText = "你是一位资深的营销优化专家，请根据以下评审意见对营销方案进行优化改进：\n\n" +
                "产品：" + productName + "\n" +
                "公司：" + companyName + "\n" +
                "预算：" + budget + "万元\n" +
                "优化轮次：" + (optimizationCount + 1) + "\n\n" +
                "原营销策略：\n" + marketingStrategy + "\n\n" +
                "评审反馈：\n" + feedback + "\n\n" +
                "改进建议：\n" + improvementSuggestions + "\n\n" +
                "请按照以下要求进行优化：\n" +
                "1. 针对性改进 - 重点解决评审中指出的问题\n" +
                "2. 质量提升 - 增强策略完整性和可执行性\n" +
                "3. 保持连贯 - 在原有基础上进行迭代优化\n\n" +
                "请使用ReAct方式重新生成优化后的营销策略和内容。";

        ReactAgent optimizationAgent = ReactAgent.builder()
                .name("strategy_optimization_agent")
                .model(chatModel)
                .systemPrompt(promptText)
                .instruction("根据评审意见优化营销策略和内容，提升方案质量")
                .build();

        String optimizedContent = optimizationAgent.call("").getText();

        log.info("策略优化节点完成: " + optimizedContent);

        Map<String, Object> result = new HashMap<>();
        result.put("marketing_strategy", optimizedContent);
        result.put("product_name", productName);
        result.put("company_name", companyName);
        result.put("optimization_count", optimizationCount + 1);
        result.put("optimized", true);
        result.put("feedback", feedback);

        return result;
    }
}
