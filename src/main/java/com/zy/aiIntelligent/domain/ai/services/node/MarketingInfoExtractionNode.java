package com.zy.aiIntelligent.domain.ai.services.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static com.alibaba.cloud.ai.graph.utils.TryConsumer.log;

/**
 * 营销信息提取节点（交互式）
 * 从用户输入中提取产品、公司、目标受众等营销相关信息
 * 支持人机交互，当信息不完整时引导用户补充
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Component
public class MarketingInfoExtractionNode implements NodeAction {

    @Autowired
    private ChatModel chatModel;

    private static final PromptTemplate EXTRACTION_PROMPT = new PromptTemplate(
            "你是一个专业的营销信息提取专家。" +
            "请从以下用户输入中提取营销相关的关键信息：\n\n" +
            "1. product_name：产品/服务名称\n" +
            "2. company_name：公司名称\n" +
            "3. industry：所属行业\n" +
            "4. target_audience：目标受众群体\n" +
            "5. budget：营销预算（万元）\n" +
            "6. timeline：营销时间线/周期\n" +
            "7. marketing_goal：营销目标（如：品牌推广、用户增长、销售转化等）\n\n" +
            "已提取的信息（如果有）：{existing_info}\n\n" +
            "用户输入：{query}\n\n" +
            "请结合已提取信息和新的用户输入，以严格的JSON格式返回提取结果。" +
            "如果某个信息仍然无法确定，使用 \"\" 空字符串表示。\n\n" +
            "提取结果："
    );

    private static final Pattern JSON_PATTERN = Pattern.compile("^\\s*\\{.*\\}\\s*$", Pattern.DOTALL);

    /**
     * 核心必填字段（必须有明确值）
     */
    private static final String[] CORE_REQUIRED_FIELDS = {
            "product_name", "company_name", "marketing_goal"
    };

    /**
     * 可选但推荐字段
     */
    private static final String[] RECOMMENDED_FIELDS = {
            "industry", "target_audience"
    };

    /**
     * 可选字段（可以默认）
     */
    private static final Map<String, String> OPTIONAL_DEFAULTS = new HashMap<String, String>() {{
        put("industry", "通用行业");
        put("target_audience", "大众用户");
        put("budget", "10");
        put("timeline", "1个月");
        put("marketing_goal", "品牌推广");
    }};

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String query = (String) state.value("input").orElse("");
        String existingInfoJson = buildExistingInfoJson(state);
        boolean isFollowUp = Boolean.TRUE.equals(state.value("is_follow_up"));

        // 检查输入是否为空或过短
        if (query == null || query.trim().length() < 2) {
            List<String> requiredFields = new ArrayList<>();
            requiredFields.add("product_name");
            return buildNeedMoreInfoResponse(requiredFields,
                    "请告诉我您想要推广的产品或服务是什么？");
        }

        // 构建提示词
        Map<String, Object> promptVars = new HashMap<>();
        promptVars.put("query", query);
        promptVars.put("existing_info", existingInfoJson.isEmpty() ? "无" : existingInfoJson);
        Prompt prompt = EXTRACTION_PROMPT.create(promptVars);

        String extractionResult = chatModel.call(prompt).getResult().getOutput().getText();
        log.info("营销信息提取节点完成: {}", extractionResult);

        Map<String, Object> extractedInfo = parseExtractionResult(extractionResult);

        // 检查核心必填字段
        List<String> missingCoreFields = checkMissingFields(extractedInfo, CORE_REQUIRED_FIELDS);

        if (!missingCoreFields.isEmpty()) {
            // 核心信息缺失，需要用户补充
            String promptMessage = buildInteractivePrompt(extractedInfo, missingCoreFields);
            return buildNeedMoreInfoResponse(extractedInfo, missingCoreFields, promptMessage);
        }

        // 核心字段都有了，检查推荐字段
        List<String> missingRecommendedFields = checkMissingFields(extractedInfo, RECOMMENDED_FIELDS);

        if (!missingRecommendedFields.isEmpty()) {
            // 推荐信息缺失，继续询问
            String promptMessage = buildInteractivePrompt(extractedInfo, missingRecommendedFields);
            return buildNeedMoreInfoResponse(extractedInfo, missingRecommendedFields, promptMessage);
        }

        // 验证通过，填充可选字段的默认值，返回完整信息
        fillOptionalDefaults(extractedInfo);

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("validation_passed", true);
        resultMap.put("flow_status", "proceed");
        resultMap.putAll(extractedInfo);
        resultMap.put("original_query", query);

        log.info("信息提取成功，产品: {}, 公司: {}", extractedInfo.get("product_name"), extractedInfo.get("company_name"));
        return resultMap;
    }

    /**
     * 构建已有信息的JSON字符串
     */
    private String buildExistingInfoJson(OverAllState state) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");

        List<String> fields = Arrays.asList("product_name", "company_name", "industry", "target_audience", "budget", "timeline", "marketing_goal");
        boolean first = true;
        for (String field : fields) {
            Object valueObj = state.value(field).orElse(null);
            if (valueObj == null) {
                continue;
            }

            String valueStr = valueObj.toString();
            // 跳过空值和默认值
            if (valueStr.isEmpty() || isDefaultValue(valueStr, field)) {
                continue;
            }

            // budget是数字类型，不添加引号
            if ("budget".equals(field) && valueObj instanceof Number) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append("\"").append(field).append("\": ").append(valueObj);
                first = false;
            } else {
                if (!first) {
                    sb.append(", ");
                }
                sb.append("\"").append(field).append("\": \"").append(escapeJson(valueStr)).append("\"");
                first = false;
            }
        }

        sb.append("}");
        return sb.length() > 2 ? sb.toString() : "{}";
    }

    /**
     * 转义JSON字符串中的特殊字符
     */
    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }

    /**
     * 检查是否是默认值
     */
    private boolean isDefaultValue(String value, String field) {
        if (value == null) {
            return false;
        }
        return value.equals("未指定产品") || value.equals("未指定公司") ||
                value.equals("大众用户") || value.equals("通用");
    }

    /**
     * 检查指定字段是否缺失
     */
    private List<String> checkMissingFields(Map<String, Object> extractedInfo, String[] fieldsToCheck) {
        List<String> missing = new ArrayList<>();
        for (String field : fieldsToCheck) {
            Object value = extractedInfo.get(field);
            if (value == null || value.toString().trim().isEmpty() ||
                isDefaultValue(value.toString(), field)) {
                missing.add(field);
            }
        }
        return missing;
    }

    /**
     * 构建交互式提示
     */
    private String buildInteractivePrompt(Map<String, Object> extractedInfo, List<String> missingFields) {
        StringBuilder prompt = new StringBuilder();

        // 获取字段的中文描述
        String productName = getStringValue(extractedInfo, "product_name");
        String companyName = getStringValue(extractedInfo, "company_name");

        // 确认已获取的信息
        if (!productName.isEmpty() && !companyName.isEmpty()) {
            prompt.append("收到，您推广的是「").append(productName)
                  .append("」（来自").append(companyName).append("）。\n\n");
        } else if (!productName.isEmpty()) {
            prompt.append("收到，您想要推广「").append(productName).append("」。\n\n");
        }

        // 一次性列出所有缺失信息
        prompt.append("为了更好地制定营销策略，请提供以下信息：\n");

        for (String field : missingFields) {
            prompt.append("- ").append(getFieldDisplayName(field)).append("：");
            prompt.append(getFieldExample(field)).append("\n");
        }

        prompt.append("\n您可以用一段话描述，我会帮您提取。");

        return prompt.toString();
    }

    /**
     * 获取字段示例
     */
    private String getFieldExample(String field) {
        return switch (field) {
            case "product_name" -> "（如：AI聊天机器人）";
            case "company_name" -> "（如：某某科技有限公司）";
            case "marketing_goal" -> "（如：品牌推广、用户增长、销售转化）";
            case "industry" -> "（如：互联网、电商、教育、医疗）";
            case "target_audience" -> "（如：年轻白领、宝妈群体、大学生）";
            case "budget" -> "（如：10万、50万）";
            case "timeline" -> "（如：1个月、3个月、半年）";
            default -> "";
        };
    }

    /**
     * 安全获取字符串值
     */
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return "";
        }
        String str = value.toString();
        return isDefaultValue(str, key) ? "" : str;
    }

    /**
     * 构建需要更多信息响应
     */
    private Map<String, Object> buildNeedMoreInfoResponse(List<String> missingFields, String promptMessage) {
        Map<String, Object> result = new HashMap<>();
        result.put("validation_passed", false);
        result.put("flow_status", "need_more_info");
        result.put("need_more_info", true);
        result.put("prompt_message", promptMessage);
        result.put("missing_fields", missingFields);
        return result;
    }

    /**
     * 构建需要更多信息响应（带已提取信息）
     */
    private Map<String, Object> buildNeedMoreInfoResponse(Map<String, Object> extractedInfo,
                                                          List<String> missingFields, String promptMessage) {
        Map<String, Object> result = new HashMap<>();
        result.put("validation_passed", false);
        result.put("flow_status", "need_more_info");
        result.put("need_more_info", true);
        result.put("prompt_message", promptMessage);
        result.put("missing_fields", missingFields);
        result.put("extracted_info", extractedInfo); // 保存已提取的信息
        return result;
    }

    /**
     * 填充可选字段的默认值
     */
    private void fillOptionalDefaults(Map<String, Object> extractedInfo) {
        for (Map.Entry<String, String> entry : OPTIONAL_DEFAULTS.entrySet()) {
            String key = entry.getKey();
            if (!extractedInfo.containsKey(key) ||
                extractedInfo.get(key) == null ||
                extractedInfo.get(key).toString().trim().isEmpty()) {
                extractedInfo.put(key, entry.getValue());
            }
        }
    }

    /**
     * 获取字段中文名称
     */
    private String getFieldDisplayName(String fieldName) {
        return switch (fieldName) {
            case "product_name" -> "产品名称";
            case "company_name" -> "公司名称";
            case "target_audience" -> "目标受众";
            case "industry" -> "所属行业";
            case "budget" -> "营销预算";
            case "timeline" -> "营销时间";
            case "marketing_goal" -> "营销目标";
            default -> fieldName;
        };
    }

    private Map<String, Object> parseExtractionResult(String jsonString) {
        Map<String, Object> result = new HashMap<>();

        try {
            String cleanJson = jsonString.trim();

            if (JSON_PATTERN.matcher(cleanJson).matches()) {
                result.put("product_name", extractJsonValue(cleanJson, "product_name"));
                result.put("company_name", extractJsonValue(cleanJson, "company_name"));
                result.put("industry", extractJsonValue(cleanJson, "industry"));
                result.put("target_audience", extractJsonValue(cleanJson, "target_audience"));

                String budgetStr = extractJsonValue(cleanJson, "budget");
                try {
                    result.put("budget", budgetStr != null && !budgetStr.isEmpty()
                            ? Double.parseDouble(budgetStr) : 10.0);
                } catch (NumberFormatException e) {
                    result.put("budget", 10.0);
                }

                result.put("timeline", extractJsonValue(cleanJson, "timeline"));
                result.put("marketing_goal", extractJsonValue(cleanJson, "marketing_goal"));
            } else {
                // 非JSON格式，尝试简单提取
                setDefaults(result);
            }
        } catch (Exception e) {
            setDefaults(result);
        }

        return result;
    }

    private void setDefaults(Map<String, Object> result) {
        result.put("product_name", "");
        result.put("company_name", "");
        result.put("industry", "");
        result.put("target_audience", "");
        result.put("budget", 10.0);
        result.put("timeline", "");
        result.put("marketing_goal", "");
    }

    private String extractJsonValue(String json, String key) {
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
            startIndex++;
            int endIndex = findJsonStringEnd(json, startIndex);
            if (endIndex == -1) {
                return null;
            }
            return json.substring(startIndex, endIndex).replace("\\\"", "\"");
        } else if (Character.isDigit(firstChar) || firstChar == '-') {
            int endIndex = startIndex;
            while (endIndex < json.length() &&
                    (Character.isDigit(json.charAt(endIndex)) || json.charAt(endIndex) == '.')) {
                endIndex++;
            }
            return json.substring(startIndex, endIndex);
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
                i += 2;
                continue;
            }
            if (c == '"') {
                return i;
            }
            i++;
        }
        return -1;
    }
}
