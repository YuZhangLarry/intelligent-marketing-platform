package com.zy.ai.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import static com.alibaba.cloud.ai.graph.utils.TryConsumer.log;

/**
 * @author: Larry
 * @Date: 2025/11/18 1:44
 * @Description: 旅行信息提取节点，从用户输入中提取城市、人数、天数和预算信息
 */
@Component
public class InformationExtractionNode implements NodeAction {
    @Autowired
    private ChatModel chatModel;

    private static final PromptTemplate _DEFAULT_PROMPT_TEMPLATE
            = new PromptTemplate("你是一个专业的旅行信息提取专家。\n" +
            "请从以下用户输入中提取旅行相关信息：\n" +
            "1. 城市(city)：旅行目的地城市\n" +
            "2. 人数(people_count)：出行人数\n" +
            "3. 天数(days)：旅行天数\n" +
            "4. 预算(budget)：总预算金额\n\n" +
            "如果某个信息无法提取，请使用以下默认值：\n" +
            "- city: \"未知城市\"\n" +
            "- people_count: 2\n" +
            "- days: 3\n" +
            "- budget: 5000\n\n" +
            "请以严格的JSON格式返回提取结果，不要添加任何解释或额外文字。\n\n" +
            "用户输入：{query}\n\n" +
            "提取结果：");

    private static final Pattern JSON_PATTERN = Pattern.compile("^\\s*\\{.*\\}\\s*$", Pattern.DOTALL);


    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String query = state.value("input", "");
        Prompt prompt = new Prompt(new UserMessage(query));
        // 使用AI提取信息
        String extractionResult = chatModel.call(prompt).getResult().getOutput().getText();
        // 解析提取结果
        log.info("extraction节点完成" + extractionResult);
        Map<String, Object> extractedInfo = parseExtractionResult(extractionResult);

        // 将提取的信息添加到状态中
        HashMap<String, Object> resultMap = new HashMap<>();
        resultMap.put("city", extractedInfo.get("city"));
        resultMap.put("people_count", extractedInfo.get("people_count"));
        resultMap.put("days", extractedInfo.get("days"));
        resultMap.put("budget", extractedInfo.get("budget"));

        // 同时保留原始查询
        resultMap.put("original_query", query);

        return resultMap;
    }

    /**
     * 解析AI返回的JSON字符串
     */
    private Map<String, Object> parseExtractionResult(String jsonString) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 清理JSON字符串
            String cleanJson = jsonString.trim();

            // 简单的JSON解析（这里使用字符串处理，实际项目中建议使用专业的JSON库如Jackson或Gson）
            if (JSON_PATTERN.matcher(cleanJson).matches()) {
                // 提取city
                String city = extractJsonValue(cleanJson, "city");
                result.put("city", city != null ? city : "未知城市");

                // 提取people_count
                String peopleCountStr = extractJsonValue(cleanJson, "people_count");
                try {
                    int peopleCount = peopleCountStr != null ? Integer.parseInt(peopleCountStr) : 2;
                    result.put("people_count", Math.max(1, peopleCount)); // 确保至少1人
                } catch (NumberFormatException e) {
                    result.put("people_count", 2);
                }

                // 提取days
                String daysStr = extractJsonValue(cleanJson, "days");
                try {
                    int days = daysStr != null ? Integer.parseInt(daysStr) : 3;
                    result.put("days", Math.max(1, days)); // 确保至少1天
                } catch (NumberFormatException e) {
                    result.put("days", 3);
                }

                // 提取budget
                String budgetStr = extractJsonValue(cleanJson, "budget");
                try {
                    double budget = budgetStr != null ? Double.parseDouble(budgetStr) : 5000.0;
                    result.put("budget", Math.max(0, budget)); // 确保预算非负
                } catch (NumberFormatException e) {
                    result.put("budget", 5000.0);
                }
            } else {
                // 如果不是有效的JSON，使用默认值
                result.put("city", "未知城市");
                result.put("people_count", 2);
                result.put("days", 3);
                result.put("budget", 5000.0);
            }
        } catch (Exception e) {
            // 解析失败时使用默认值
            result.put("city", "未知城市");
            result.put("people_count", 2);
            result.put("days", 3);
            result.put("budget", 5000.0);
        }

        return result;
    }

    /**
     * 从JSON字符串中提取指定字段的值
     */
    private String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int startIndex = json.indexOf(searchKey);
        if (startIndex == -1) {
            return null;
        }

        startIndex += searchKey.length();
        // 跳过空格
        while (startIndex < json.length() && Character.isWhitespace(json.charAt(startIndex))) {
            startIndex++;
        }

        if (startIndex >= json.length()) {
            return null;
        }

        char firstChar = json.charAt(startIndex);
        if (firstChar == '"') {
            // 字符串值
            startIndex++; // 跳过开引号
            int endIndex = json.indexOf("\"", startIndex);
            if (endIndex == -1) {
                return null;
            }
            return json.substring(startIndex, endIndex).replace("\\\"", "\"");
        } else if (Character.isDigit(firstChar) || firstChar == '-') {
            // 数字值
            int endIndex = startIndex;
            while (endIndex < json.length() &&
                    (Character.isDigit(json.charAt(endIndex)) ||
                            json.charAt(endIndex) == '.' ||
                            json.charAt(endIndex) == '-')) {
                endIndex++;
            }
            return json.substring(startIndex, endIndex);
        }

        return null;
    }
}