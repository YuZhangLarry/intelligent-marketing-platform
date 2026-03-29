package com.zy.aiIntelligent.domain.ai.services.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.alibaba.cloud.ai.graph.utils.TryConsumer.log;

/**
 * 营销策略评估节点
 * 对生成的营销策略和内容进行评估，决定是否需要优化
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Component
public class StrategyEvaluationNode implements NodeAction {

    @Autowired
    private ChatModel chatModel;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String productName = String.valueOf(state.value("product_name").orElse(""));
        String marketingStrategy = String.valueOf(state.value("marketing_strategy").orElse(""));
        String marketingContent = String.valueOf(state.value("marketing_content").orElse(""));
        String budget = String.valueOf(state.value("budget").orElse(""));

        String promptText = "请作为专业的营销策略评审专家，对以下营销方案进行评估（满分100分）：\n\n" +
                "产品：" + productName + "\n" +
                "预算：" + budget + "万元\n\n" +
                "营销策略：\n" + marketingStrategy + "\n\n" +
                "营销内容：\n" + marketingContent + "\n\n" +
                "评分标准：\n" +
                "1. 策略完整性（30分）：是否包含品牌定位、渠道、内容、促销、数据等完整要素\n" +
                "2. 可执行性（25分）：策略是否具体、可落地，资源分配是否合理\n" +
                "3. 创新性（20分）：是否有独特的创意点和差异化优势\n" +
                "4. 内容质量（15分）：内容是否符合平台特性，是否吸引目标受众\n" +
                "5. 预算匹配度（10分）：策略和预算是否匹配，性价比如何\n\n" +
                "请严格按照以下JSON格式返回评分结果，不要包含其他内容：\n" +
                "{\n" +
                "  \"score\": 评分分数（整数）,\n" +
                "  \"feedback\": \"详细的评审意见和建议\",\n" +
                "  \"improvement_suggestions\": [\"改进建议1\", \"改进建议2\", \"改进建议3\"]\n" +
                "}\n";

        Prompt prompt = new Prompt(new UserMessage(promptText));
        String response = chatModel.call(prompt).getResult().getOutput().getText();

        log.info("策略评估节点完成: " + response);

        Map<String, Object> evaluationResult = parseEvaluationResponse(response);

        Integer score = (Integer) evaluationResult.get("score");
        if (score != null && score >= 75) {
            evaluationResult.put("flow_status", "completed");
        } else {
            evaluationResult.put("flow_status", "optimization_needed");
        }

        evaluationResult.put("score", score);

        return evaluationResult;
    }

    /**
     * 解析评估响应
     */
    private Map<String, Object> parseEvaluationResponse(String response) {
        Map<String, Object> result = new HashMap<>();

        try {
            int scoreStart = response.indexOf("\"score\"") + 9;
            int scoreEnd = response.indexOf(",", scoreStart);
            String scoreStr = response.substring(scoreStart, scoreEnd).trim();
            result.put("score", Integer.parseInt(scoreStr));

            int feedbackStart = response.indexOf("\"feedback\"") + 12;
            int feedbackEnd = response.lastIndexOf("\"}", response.indexOf("\"feedback\"") + 12);
            if (feedbackEnd <= feedbackStart) {
                feedbackEnd = response.length() - 1;
            }
            String feedback = response.substring(feedbackStart, feedbackEnd).trim();
            if (feedback.startsWith("\"") && feedback.endsWith("\"")) {
                feedback = feedback.substring(1, feedback.length() - 1);
            }
            result.put("feedback", feedback);
            result.put("improvement_suggestions", new String[]{"加强策略完整性", "提升内容创意", "优化预算分配"});

        } catch (Exception e) {
            log.error("解析评估响应失败", e);
            result.put("score", 70);
            result.put("feedback", "策略需要进一步优化");
            result.put("improvement_suggestions", new String[]{"加强策略完整性", "提升内容创意"});
        }

        return result;
    }
}
