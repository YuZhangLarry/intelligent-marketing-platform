package com.zy.aiIntelligent.domain.ai.services.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static com.alibaba.cloud.ai.graph.utils.TryConsumer.log;

/**
 * 营销信息提取节点
 * 从用户输入中尽可能提取营销相关信息，所有字段均为可选。
 * - 用户提供了具体信息：调用LLM提取，缺失字段用默认值填充
 * - 用户输入模糊/泛化：跳过LLM，全部用默认值，下游节点生成通用营销经验
 * - 补充信息场景（isFollowUp）：直接使用已有状态，跳过LLM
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
            "2. company_name：公司名称（可能没有公司，独立产品也正常）\n" +
            "3. industry：所属行业\n" +
            "4. target_audience：目标受众群体\n" +
            "5. budget：营销预算（万元）\n" +
            "6. timeline：营销时间线/周期\n" +
            "7. marketing_goal：营销目标（如：品牌推广、用户增长、销售转化等）\n\n" +
            "已提取的信息（如果有）：{existing_info}\n\n" +
            "用户输入：{query}\n\n" +
            "请结合已提取信息和新的用户输入，以严格的JSON格式返回提取结果。" +
            "如果某个信息无法确定，使用 \"\" 空字符串表示。\n\n" +
            "提取结果："
    );

    private static final Pattern JSON_PATTERN = Pattern.compile("^\\s*\\{.*\\}\\s*$", Pattern.DOTALL);

    /** 所有字段及其默认值 */
    private static final Map<String, String> FIELD_DEFAULTS = new HashMap<String, String>() {{
        put("product_name", "通用产品");
        put("company_name", "独立产品");
        put("industry", "通用行业");
        put("target_audience", "大众用户");
        put("budget", "10");
        put("timeline", "1个月");
        put("marketing_goal", "品牌推广");
    }};

    private static final List<String> ALL_FIELDS = Arrays.asList(
            "product_name", "company_name", "industry", "target_audience",
            "budget", "timeline", "marketing_goal"
    );

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String query = (String) state.value("input").orElse("");
        boolean isFollowUp = Boolean.TRUE.equals(state.value("is_follow_up"));

        // ===== 补充信息回填：直接用状态中的值，跳过LLM =====
        if (isFollowUp) {
            Map<String, Object> info = buildExistingInfoMap(state);
            fillDefaults(info);
            log.info("补充信息回填，跳过LLM，产品: {}, 公司: {}",
                    info.get("product_name"), info.get("company_name"));
            return buildProceedResponse(info, query);
        }

        // ===== 首次请求 =====

        // 输入为空或过短 → 全部默认值，生成通用营销经验
        if (query == null || query.trim().length() < 2) {
            log.info("输入为空，使用全部默认值生成通用营销经验");
            Map<String, Object> info = new HashMap<>(FIELD_DEFAULTS);
            return buildProceedResponse(info, query);
        }

        // 模糊泛化请求 → 跳过LLM，全部默认值
        if (isVagueRequest(query)) {
            log.info("模糊请求，跳过LLM，使用默认值: {}", query);
            Map<String, Object> info = new HashMap<>(FIELD_DEFAULTS);
            info.put("original_query", query);
            return buildProceedResponse(info, query);
        }

        // 有具体内容 → 调LLM提取
        String existingInfoJson = buildExistingInfoJson(state);
        Map<String, Object> promptVars = new HashMap<>();
        promptVars.put("query", query);
        promptVars.put("existing_info", existingInfoJson.isEmpty() ? "无" : existingInfoJson);
        Prompt prompt = EXTRACTION_PROMPT.create(promptVars);

        String extractionResult = chatModel.call(prompt).getResult().getOutput().getText();
        log.info("营销信息提取节点完成: {}", extractionResult);

        Map<String, Object> extractedInfo = parseExtractionResult(extractionResult);

        // 缺失字段用默认值填充，不再询问
        fillDefaults(extractedInfo);

        log.info("信息提取完成，产品: {}, 公司: {}",
                extractedInfo.get("product_name"), extractedInfo.get("company_name"));
        return buildProceedResponse(extractedInfo, query);
    }

    // ==================== 核心辅助方法 ====================

    /**
     * 构建"继续执行"响应，始终通过验证
     */
    private Map<String, Object> buildProceedResponse(Map<String, Object> info, String query) {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("validation_passed", true);
        resultMap.put("flow_status", "proceed");
        resultMap.putAll(info);
        resultMap.put("original_query", query != null ? query : "");
        return resultMap;
    }

    /**
     * 填充缺失字段的默认值
     */
    private void fillDefaults(Map<String, Object> info) {
        for (Map.Entry<String, String> entry : FIELD_DEFAULTS.entrySet()) {
            String key = entry.getKey();
            Object value = info.get(key);
            if (value == null || value.toString().trim().isEmpty()) {
                info.put(key, entry.getValue());
            }
        }
    }

    /**
     * 判断是否为模糊泛化请求
     */
    private boolean isVagueRequest(String query) {
        String q = query.trim();
        if (q.length() > 60) return false;

        String[] vaguePatterns = {
            "帮我", "帮忙", "制定", "营销策略", "营销方案", "推广方案",
            "怎么营销", "如何推广", "新产品", "做营销", "做推广",
            "策略分析", "市场分析", "方案设计", "想要", "需要",
            "通用", "一般", "普通", "营销建议", "推广建议"
        };
        int matchCount = 0;
        for (String pattern : vaguePatterns) {
            if (q.contains(pattern)) matchCount++;
        }
        return matchCount >= 2;
    }

    /**
     * 从状态中构建已有信息Map
     */
    private Map<String, Object> buildExistingInfoMap(OverAllState state) {
        Map<String, Object> info = new HashMap<>();
        for (String field : ALL_FIELDS) {
            Object value = state.value(field).orElse(null);
            if (value != null && !value.toString().trim().isEmpty()) {
                info.put(field, value);
            }
        }
        return info;
    }

    /**
     * 构建已有信息的JSON字符串（给LLM作上下文）
     */
    private String buildExistingInfoJson(OverAllState state) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");

        boolean first = true;
        for (String field : ALL_FIELDS) {
            Object valueObj = state.value(field).orElse(null);
            if (valueObj == null) continue;

            String valueStr = valueObj.toString();
            if (valueStr.isEmpty()) continue;

            if ("budget".equals(field) && valueObj instanceof Number) {
                if (!first) sb.append(", ");
                sb.append("\"").append(field).append("\": ").append(valueObj);
                first = false;
            } else {
                if (!first) sb.append(", ");
                sb.append("\"").append(field).append("\": \"").append(escapeJson(valueStr)).append("\"");
                first = false;
            }
        }

        sb.append("}");
        return sb.length() > 2 ? sb.toString() : "";
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }

    // ==================== JSON解析 ====================

    private Map<String, Object> parseExtractionResult(String jsonString) {
        Map<String, Object> result = new HashMap<>();
        try {
            String cleanJson = jsonString.trim();
            // 尝试去掉 markdown 代码块包裹
            if (cleanJson.startsWith("```")) {
                int start = cleanJson.indexOf('{');
                int end = cleanJson.lastIndexOf('}');
                if (start >= 0 && end > start) {
                    cleanJson = cleanJson.substring(start, end + 1);
                }
            }

            if (JSON_PATTERN.matcher(cleanJson).matches()) {
                result.put("product_name", extractJsonValue(cleanJson, "product_name"));
                result.put("company_name", extractJsonValue(cleanJson, "company_name"));
                result.put("industry", extractJsonValue(cleanJson, "industry"));
                result.put("target_audience", extractJsonValue(cleanJson, "target_audience"));

                String budgetStr = extractJsonValue(cleanJson, "budget");
                try {
                    result.put("budget", budgetStr != null && !budgetStr.isEmpty()
                            ? Double.parseDouble(budgetStr.replaceAll("[^0-9.]", "")) : null);
                } catch (NumberFormatException e) {
                    result.put("budget", null);
                }

                result.put("timeline", extractJsonValue(cleanJson, "timeline"));
                result.put("marketing_goal", extractJsonValue(cleanJson, "marketing_goal"));
            }
        } catch (Exception e) {
            log.info("JSON解析失败，将使用默认值: {}", e.getMessage());
        }
        return result;
    }

    private String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int startIndex = json.indexOf(searchKey);
        if (startIndex == -1) return null;

        startIndex += searchKey.length();
        while (startIndex < json.length() && Character.isWhitespace(json.charAt(startIndex))) {
            startIndex++;
        }
        if (startIndex >= json.length()) return null;

        char firstChar = json.charAt(startIndex);
        if (firstChar == '"') {
            startIndex++;
            int endIndex = findJsonStringEnd(json, startIndex);
            if (endIndex == -1) return null;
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

    private int findJsonStringEnd(String json, int start) {
        int i = start;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                i += 2;
                continue;
            }
            if (c == '"') return i;
            i++;
        }
        return -1;
    }
}
