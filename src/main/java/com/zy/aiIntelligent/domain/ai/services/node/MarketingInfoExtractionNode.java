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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static com.alibaba.cloud.ai.graph.utils.TryConsumer.log;

/**
 * 营销信息提取节点
 * 从用户输入中提取产品、公司、目标受众等营销相关信息
 * 验证关键信息是否完整，如信息缺失严重则提示用户补充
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
            "如果某个信息无法从输入中提取，请使用以下默认值：\n" +
            "- product_name: \"未指定产品\"\n" +
            "- company_name: \"未指定公司\"\n" +
            "- industry: \"通用\"\n" +
            "- target_audience: \"大众用户\"\n" +
            "- budget: 10\n" +
            "- timeline: \"1个月\"\n" +
            "- marketing_goal: \"品牌推广\"\n\n" +
            "请以严格的JSON格式返回提取结果，不要添加任何解释或额外文字。\n\n" +
            "用户输入：{query}\n\n" +
            "提取结果："
    );

    private static final Pattern JSON_PATTERN = Pattern.compile("^\\s*\\{.*\\}\\s*$", Pattern.DOTALL);

    /**
     * 必填字段列表
     */
    private static final String[] REQUIRED_FIELDS = {
            "product_name", "company_name", "target_audience"
    };

    /**
     * 需要检查是否使用默认值的字段（这些字段使用默认值时视为信息缺失）
     */
    private static final Map<String, String> DEFAULT_VALUE_INDICATORS = Map.of(
            "product_name", "未指定产品",
            "company_name", "未指定公司",
            "target_audience", "大众用户"
    );

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String query = (String) state.value("input").orElse("");

        // 检查输入是否为空或过短
        if (query == null || query.trim().length() < 3) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("validation_passed", false);
            errorResult.put("error_message", "输入信息过短，请提供更详细的产品或营销相关信息。");
            errorResult.put("flow_status", "validation_failed");
            return errorResult;
        }

        Prompt prompt = EXTRACTION_PROMPT.create(Map.of("query", query));
        String extractionResult = chatModel.call(prompt).getResult().getOutput().getText();

        log.info("营销信息提取节点完成: " + extractionResult);

        Map<String, Object> extractedInfo = parseExtractionResult(extractionResult);

        // 验证关键信息是否缺失
        Map<String, Object> validationResult = validateExtractedInfo(extractedInfo, query);

        if (!Boolean.TRUE.equals(validationResult.get("validation_passed"))) {
            // 验证失败，返回错误信息
            validationResult.put("flow_status", "validation_failed");
            return validationResult;
        }

        // 验证通过，正常返回提取的信息
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("validation_passed", true);
        resultMap.put("product_name", extractedInfo.get("product_name"));
        resultMap.put("company_name", extractedInfo.get("company_name"));
        resultMap.put("industry", extractedInfo.get("industry"));
        resultMap.put("target_audience", extractedInfo.get("target_audience"));
        resultMap.put("budget", extractedInfo.get("budget"));
        resultMap.put("timeline", extractedInfo.get("timeline"));
        resultMap.put("marketing_goal", extractedInfo.get("marketing_goal"));
        resultMap.put("original_query", query);

        return resultMap;
    }

    /**
     * 验证提取的信息是否完整
     *
     * @param extractedInfo 提取的信息
     * @param originalQuery 原始用户输入
     * @return 验证结果
     */
    private Map<String, Object> validateExtractedInfo(Map<String, Object> extractedInfo, String originalQuery) {
        Map<String, Object> result = new HashMap<>();
        List<String> missingFields = new ArrayList<>();

        // 检查必填字段是否使用了默认值（表示信息缺失）
        for (Map.Entry<String, String> entry : DEFAULT_VALUE_INDICATORS.entrySet()) {
            String fieldName = entry.getKey();
            String defaultValue = entry.getValue();
            Object value = extractedInfo.get(fieldName);

            if (value == null || defaultValue.equals(String.valueOf(value))) {
                String displayName = getFieldDisplayName(fieldName);
                missingFields.add(displayName);
            }
        }

        // 如果有缺失字段，返回验证失败
        if (!missingFields.isEmpty()) {
            result.put("validation_passed", false);
            result.put("error_message", buildMissingInfoMessage(missingFields, originalQuery));
            result.put("missing_fields", missingFields);
            return result;
        }

        result.put("validation_passed", true);
        return result;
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

    /**
     * 构建缺失信息提示消息
     */
    private String buildMissingInfoMessage(List<String> missingFields, String originalQuery) {
        StringBuilder message = new StringBuilder();
        message.append("信息缺失严重，无法生成有效的营销策略。请补充以下关键信息后重新提交：\n\n");

        for (String field : missingFields) {
            message.append("❌ ").append(field).append("\n");
        }

        message.append("\n建议输入格式示例：\n");
        message.append("\"我公司是[公司名称]，我们要推广一款[产品名称]，主要面向[目标受众群体]，");
        message.append("营销预算约[XX]万元，希望达到[营销目标]\"");

        return message.toString();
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
                    result.put("budget", budgetStr != null ? Double.parseDouble(budgetStr) : 10.0);
                } catch (NumberFormatException e) {
                    result.put("budget", 10.0);
                }

                result.put("timeline", extractJsonValue(cleanJson, "timeline"));
                result.put("marketing_goal", extractJsonValue(cleanJson, "marketing_goal"));
            } else {
                setDefaults(result);
            }
        } catch (Exception e) {
            setDefaults(result);
        }

        return result;
    }

    private void setDefaults(Map<String, Object> result) {
        result.put("product_name", "未指定产品");
        result.put("company_name", "未指定公司");
        result.put("industry", "通用");
        result.put("target_audience", "大众用户");
        result.put("budget", 10.0);
        result.put("timeline", "1个月");
        result.put("marketing_goal", "品牌推广");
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
            int endIndex = json.indexOf("\"", startIndex);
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
}
