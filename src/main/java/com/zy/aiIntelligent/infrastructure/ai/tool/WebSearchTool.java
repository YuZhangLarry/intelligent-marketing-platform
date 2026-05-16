package com.zy.aiIntelligent.infrastructure.ai.tool;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 实时网络搜索工具
 * 通过 Metaso API 实现网络搜索功能
 *
 * @author: Larry
 * @Date: 2026/02/18
 * @Description: 实时网络搜索工具，调用 Metaso API 获取搜索结果
 */
@Slf4j
@Component
public class WebSearchTool implements Function<String, String> {

    @Value("${metaso.api-key:}")
    private String apiKey;

    @Value("${metaso.search-api-endpoint:https://metaso.cn/api/v1/search}")
    private String searchEndpoint;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public WebSearchTool(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 执行网络搜索
     *
     * @param query 搜索查询语句
     * @return 搜索结果字符串
     */
    @Override
    public String apply(String query) {
        if (query == null || query.trim().isEmpty()) {
            return "请提供有效的搜索关键词";
        }

        try {
            log.info("Executing web search with query: {}", query);
            List<SearchResult> results = performSearch(query);
            return formatSearchResults(results, query);
        } catch (Exception e) {
            log.error("Web search failed for query: {}", query, e);
            return "搜索失败: " + e.getMessage();
        }
    }

    /**
     * 调用 Metaso API 执行搜索
     *
     * @param query 搜索查询
     * @return 搜索结果列表
     */
    private List<SearchResult> performSearch(String query) throws JsonProcessingException {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        // 构建请求体
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("query", query);

        String jsonBody = objectMapper.writeValueAsString(requestBody);
        HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                searchEndpoint,
                HttpMethod.POST,
                entity,
                String.class
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            return parseSearchResponse(response.getBody());
        } else {
            throw new RuntimeException("Search API returned status: " + response.getStatusCode());
        }
    }

    /**
     * 解析搜索响应
     *
     * @param responseBody API响应体
     * @return 搜索结果列表
     */
    private List<SearchResult> parseSearchResponse(String responseBody) {
        List<SearchResult> results = new ArrayList<>();

        try {
            JsonNode root = objectMapper.readTree(responseBody);

            // 尝试获取 data 数组
            JsonNode items = root.get("data");
            if (items == null || !items.isArray()) {
                // 尝试获取 results 数组
                items = root.get("results");
            }

            if (items != null && items.isArray()) {
                for (JsonNode item : items) {
                    SearchResult result = new SearchResult();
                    result.setTitle(getTextValue(item, "title"));
                    result.setUrl(getTextValue(item, "url"));
                    String snippet = getTextValue(item, "snippet");
                    if (snippet == null || snippet.isEmpty()) {
                        snippet = getTextValue(item, "description");
                    }
                    result.setSnippet(snippet);
                    results.add(result);
                }
            }
        } catch (Exception e) {
            log.warn("Failed to parse search response: {}", e.getMessage());
            // 返回原始响应内容
            SearchResult fallbackResult = new SearchResult();
            fallbackResult.setTitle("搜索结果");
            fallbackResult.setSnippet(responseBody);
            results.add(fallbackResult);
        }

        return results;
    }

    private String getTextValue(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        return field != null && !field.isNull() ? field.asText() : null;
    }

    /**
     * 格式化搜索结果
     *
     * @param results 搜索结果列表
     * @param query   搜索查询
     * @return 格式化后的结果字符串
     */
    private String formatSearchResults(List<SearchResult> results, String query) {
        if (results.isEmpty()) {
            return "未找到与 \"" + query + "\" 相关的搜索结果";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("搜索查询: ").append(query).append("\n\n");
        sb.append("找到 ").append(results.size()).append(" 条相关结果:\n\n");

        for (int i = 0; i < results.size() && i < 10; i++) {
            SearchResult result = results.get(i);
            sb.append("[").append(i + 1).append("] ").append(result.getTitle()).append("\n");
            if (result.getUrl() != null) {
                sb.append("    链接: ").append(result.getUrl()).append("\n");
            }
            if (result.getSnippet() != null) {
                sb.append("    摘要: ").append(truncate(result.getSnippet(), 200)).append("\n");
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        return text.length() > maxLength ? text.substring(0, maxLength) + "..." : text;
    }

    /**
     * 搜索结果内部类
     */
    public static class SearchResult {
        private String title;
        private String url;
        private String snippet;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getSnippet() {
            return snippet;
        }

        public void setSnippet(String snippet) {
            this.snippet = snippet;
        }
    }
}
