package com.zy.aiIntelligent.infrastructure.ai.tool;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;

/**
 * 表格生成工具
 * 接收JSON格式的表格描述，生成结构化表格数据
 * 输入格式: {"title": "表格标题", "headers": ["列1", "列2"], "rows": [["v1", "v2"], ["v3", "v4"]]}
 *
 * @author AI Assistant
 * @since 2026-05-15
 */
@Slf4j
@Component
public class TableGenerateTool implements Function<String, String> {

    private final ObjectMapper objectMapper;

    public TableGenerateTool(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String apply(String input) {
        if (input == null || input.trim().isEmpty()) {
            return error("请提供表格数据描述");
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> params = objectMapper.readValue(input, Map.class);

            String title = (String) params.getOrDefault("title", "数据表格");
            @SuppressWarnings("unchecked")
            List<String> headers = (List<String>) params.get("headers");
            @SuppressWarnings("unchecked")
            List<List<String>> rows = (List<List<String>>) params.get("rows");

            if (headers == null || headers.isEmpty()) {
                return error("表格必须包含表头(headers)");
            }
            if (rows == null) {
                rows = Collections.emptyList();
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("type", "table");
            result.put("title", title);
            result.put("headers", headers);
            result.put("rows", rows);
            result.put("rowCount", rows.size());
            result.put("columnCount", headers.size());

            return objectMapper.writeValueAsString(result);

        } catch (JsonProcessingException e) {
            log.error("表格生成失败，输入: {}", input, e);
            return error("表格数据解析失败: " + e.getMessage());
        }
    }

    private String error(String msg) {
        try {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("type", "error");
            err.put("error", msg);
            return objectMapper.writeValueAsString(err);
        } catch (JsonProcessingException e) {
            return "{\"type\":\"error\",\"error\":\"" + msg + "\"}";
        }
    }

    /**
     * 从LLM生成的markdown表格文本中解析表格数据
     */
    public Map<String, Object> parseFromMarkdown(String markdown) {
        String[] lines = markdown.trim().split("\n");
        List<String> headers = new ArrayList<>();
        List<List<String>> rows = new ArrayList<>();
        String title = "数据表格";

        boolean inTable = false;
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("|") && line.endsWith("|")) {
                // 跳过分隔行 (|---|---|)
                if (line.matches("^\\|[\\s\\-:]+\\|.*\\|$")) {
                    continue;
                }
                String[] cells = Arrays.stream(line.split("\\|"))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toArray(String[]::new);

                if (!inTable) {
                    headers.addAll(Arrays.asList(cells));
                    inTable = true;
                } else {
                    rows.add(Arrays.asList(cells));
                }
            } else if (!line.isEmpty() && !inTable) {
                title = line.replaceAll("^#+\\s*", "");
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("type", "table");
        result.put("title", title);
        result.put("headers", headers);
        result.put("rows", rows);
        result.put("rowCount", rows.size());
        result.put("columnCount", headers.size());
        return result;
    }
}
