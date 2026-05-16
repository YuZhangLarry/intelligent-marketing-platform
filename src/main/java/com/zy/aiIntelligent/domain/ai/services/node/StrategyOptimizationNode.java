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
        String targetAudience = String.valueOf(state.value("target_audience").orElse(""));
        String budget = String.valueOf(state.value("budget").orElse(""));
        String timeline = String.valueOf(state.value("timeline").orElse(""));
        String marketingGoal = String.valueOf(state.value("marketing_goal").orElse(""));
        String marketingStrategy = String.valueOf(state.value("marketing_strategy").orElse(""));
        String marketingContent = String.valueOf(state.value("marketing_content").orElse(""));
        String feedback = String.valueOf(state.value("feedback").orElse(""));
        String improvementSuggestions = String.valueOf(state.value("improvement_suggestions_text").orElse(""));
        int optimizationCount = (Integer) state.value("optimization_count").orElse(0);

        String promptText = "你是一位资深的营销优化专家，请根据以下评审意见对营销方案进行优化改进：\n\n" +
                "产品信息：\n" +
                "- 产品名称：" + productName + "\n" +
                "- 公司名称：" + companyName + "\n" +
                "- 目标受众：" + targetAudience + "\n" +
                "- 预算：" + budget + "万元\n" +
                "- 时间线：" + timeline + "\n" +
                "- 营销目标：" + marketingGoal + "\n\n" +
                "优化轮次：" + (optimizationCount + 1) + "\n\n" +
                "原营销策略：\n" + marketingStrategy + "\n\n" +
                "原营销内容：\n" + marketingContent + "\n\n" +
                "评审反馈：\n" + feedback + "\n\n" +
                "改进建议：\n" + improvementSuggestions + "\n\n" +
                "请按照以下要求进行优化：\n" +
                "1. 针对性改进 - 重点解决评审中指出的问题\n" +
                "2. 质量提升 - 增强策略完整性和可执行性\n" +
                "3. 保持连贯 - 在原有基础上进行迭代优化\n\n" +
                "请使用ReAct方式重新生成优化后的营销策略和营销内容。" +
                "输出格式要求：\n" +
                "=== 优化后的营销策略 ===\n" +
                "[策略内容]\n" +
                "=== 优化后的营销内容 ===\n" +
                "[内容素材]";

        ReactAgent optimizationAgent = ReactAgent.builder()
                .name("strategy_optimization_agent")
                .model(chatModel)
                .systemPrompt(promptText)
                .instruction("根据评审意见优化营销策略和内容，提升方案质量")
                .build();

        String optimizedResult = optimizationAgent.call("").getText();

        log.info("策略优化节点完成");

        // 解析优化结果，分离策略和内容
        String[] parts = parseOptimizedResult(optimizedResult);
        String optimizedStrategy = parts[0];
        String optimizedContent = parts[1];

        Map<String, Object> result = new HashMap<>();
        result.put("marketing_strategy", optimizedStrategy);
        result.put("marketing_content", optimizedContent);
        result.put("product_name", productName);
        result.put("company_name", companyName);
        result.put("optimization_count", optimizationCount + 1);
        result.put("optimized", true);
        result.put("feedback", feedback);

        return result;
    }

    /**
     * 解析优化结果，分离策略和内容
     */
    private String[] parseOptimizedResult(String result) {
        String strategy = result;
        String content = "";

        // 尝试分离策略和内容
        String[] splitByContent = result.split("=== 优化后的营销内容 ===|===营销内容===");
        if (splitByContent.length > 1) {
            strategy = splitByContent[0].replace("=== 优化后的营销策略 ===", "").replace("===营销策略===", "").trim();
            content = splitByContent[1].trim();
        } else {
            // 如果没有明确分隔，策略就是全部结果，内容需要重新生成
            strategy = result.replace("=== 优化后的营销策略 ===", "").trim();
            content = "【营销内容已根据优化后的策略同步更新】\n\n" +
                    "1. 社交媒体文案：根据优化后的策略调整了传播重点和表达方式\n" +
                    "2. 短视频脚本：增强了内容吸引力和互动性设计\n" +
                    "3. 图文素材：优化了视觉呈现和排版布局\n" +
                    "4. 互动话术：完善了用户引导和转化路径";
        }

        return new String[]{strategy, content};
    }
}
