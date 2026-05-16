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

    /**
     * 最大优化次数
     */
    private static final int MAX_OPTIMIZATION_COUNT = 3;

    /**
     * 最低合格分数
     */
    private static final int MIN_PASSING_SCORE = 75;

    @Autowired
    private ChatModel chatModel;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String productName = String.valueOf(state.value("product_name").orElse(""));
        String marketingStrategy = String.valueOf(state.value("marketing_strategy").orElse(""));
        String marketingContent = String.valueOf(state.value("marketing_content").orElse(""));
        String budget = String.valueOf(state.value("budget").orElse(""));
        int optimizationCount = (Integer) state.value("optimization_count").orElse(0);

        String promptText = "请作为专业的营销策略评审专家，对以下营销方案进行评估（满分100分）：\n\n" +
                "产品：" + productName + "\n" +
                "预算：" + budget + "万元\n" +
                "优化轮次：" + optimizationCount + "\n\n" +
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

        log.info("策略评估节点完成，优化轮次: {}, 响应: {}", optimizationCount, response);

        Map<String, Object> evaluationResult = parseEvaluationResponse(response);

        Integer score = (Integer) evaluationResult.get("score");

        // 决定是否需要继续优化
        boolean shouldOptimize = score != null && score < MIN_PASSING_SCORE && optimizationCount < MAX_OPTIMIZATION_COUNT;

        if (shouldOptimize) {
            // 需要优化
            evaluationResult.put("flow_status", "optimization_needed");
            log.info("策略评分 {} 分，低于 {} 分，需要进行第 {} 轮优化", score, MIN_PASSING_SCORE, optimizationCount + 1);
        } else {
            // 完成或达到最大优化次数
            evaluationResult.put("flow_status", "completed");
            if (optimizationCount >= MAX_OPTIMIZATION_COUNT && score != null && score < MIN_PASSING_SCORE) {
                log.info("已达到最大优化次数 {} 次，当前评分 {} 分，流程结束", MAX_OPTIMIZATION_COUNT, score);
            } else {
                log.info("策略评分 {} 分，符合要求，流程完成", score);
            }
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
            // 提取 score
            Integer score = extractJsonValue(response, "score", Integer.class);
            if (score == null) {
                // 尝试从文本中提取数字
                score = extractScoreFromText(response);
            }
            result.put("score", score != null ? score : 70);

            // 提取 feedback
            String feedback = extractJsonValue(response, "feedback", String.class);
            if (feedback == null) {
                feedback = "策略已生成，建议进一步优化";
            }
            result.put("feedback", feedback);

            // 提取 improvement_suggestions
            String suggestions = extractJsonValue(response, "improvement_suggestions", String.class);
            result.put("improvement_suggestions_text", suggestions != null ? suggestions : "加强策略完整性，提升内容创意，优化预算分配");

        } catch (Exception e) {
            log.error("解析评估响应失败", e);
            result.put("score", 70);
            result.put("feedback", "策略需要进一步优化");
            result.put("improvement_suggestions_text", "加强策略完整性，提升内容创意");
        }

        return result;
    }

    /**
     * 从JSON响应中提取指定字段的值
     */
    private <T> T extractJsonValue(String json, String key, Class<T> type) {
        try {
            String searchKey = "\"" + key + "\":";
            int startIndex = json.indexOf(searchKey);
            if (startIndex == -1) {
                return null;
            }

            startIndex += searchKey.length();
            while (startIndex < json.length() && Character.isWhitespace(json.charAt(startIndex))) {
                startIndex++;
            }

            if (startIndex >= json.length()) {
                return null;
            }

            char firstChar = json.charAt(startIndex);
            if (firstChar == '"') {
                // 字符串类型
                startIndex++;
                int endIndex = findJsonStringEnd(json, startIndex);
                if (endIndex == -1) {
                    return null;
                }
                String value = json.substring(startIndex, endIndex).replace("\\\"", "\"").replace("\\n", "\n");
                return type.cast(value);
            } else if (firstChar == '[') {
                // 数组类型 - 提取数组内容
                int endIndex = findJsonArrayEnd(json, startIndex);
                if (endIndex == -1) {
                    return null;
                }
                String arrayContent = json.substring(startIndex + 1, endIndex);
                return type.cast(arrayContent);
            } else if (Character.isDigit(firstChar) || firstChar == '-') {
                // 数字类型
                int endIndex = startIndex;
                while (endIndex < json.length() &&
                        (Character.isDigit(json.charAt(endIndex)) || json.charAt(endIndex) == '.')) {
                    endIndex++;
                }
                String numStr = json.substring(startIndex, endIndex);
                if (type == Integer.class) {
                    return type.cast(Integer.parseInt(numStr));
                } else {
                    return type.cast(Double.parseDouble(numStr));
                }
            } else if (firstChar == 't' || firstChar == 'f') {
                // 布尔类型
                int endIndex = startIndex;
                while (endIndex < json.length() && Character.isLetter(json.charAt(endIndex))) {
                    endIndex++;
                }
                String boolStr = json.substring(startIndex, endIndex);
                return type.cast(Boolean.parseBoolean(boolStr));
            }
        } catch (Exception e) {
            log.warn("提取JSON字段失败: {}", key, e);
        }
        return null;
    }

    /**
     * 查找JSON字符串的结束位置
     */
    private int findJsonStringEnd(String json, int start) {
        int i = start;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                i += 2; // 跳过转义字符
                continue;
            }
            if (c == '"') {
                return i;
            }
            i++;
        }
        return -1;
    }

    /**
     * 查找JSON数组的结束位置
     */
    private int findJsonArrayEnd(String json, int start) {
        int depth = 1;
        boolean inString = false;
        for (int i = start + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length() && inString) {
                i++;
                continue;
            }
            if (c == '"') {
                inString = !inString;
                continue;
            }
            if (!inString) {
                if (c == '[') {
                    depth++;
                } else if (c == ']') {
                    depth--;
                    if (depth == 0) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    /**
     * 从文本中提取评分
     */
    private Integer extractScoreFromText(String text) {
        // 尝试匹配类似 "评分：80分" 或 "score: 85" 等模式
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(?:评分|score|分数)\\s*[：:：]?\\s*(\\d+)");
        java.util.regex.Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                // 忽略
            }
        }
        return null;
    }
}
