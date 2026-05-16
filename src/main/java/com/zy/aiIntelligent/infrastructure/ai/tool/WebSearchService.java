package com.zy.aiIntelligent.infrastructure.ai.tool;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 网络搜索服务
 * 提供网络搜索功能的统一入口
 *
 * @author: Larry
 * @Date: 2026/02/18
 * @Description: 网络搜索服务，支持直接搜索和AI增强搜索
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebSearchService {

    private final WebSearchTool webSearchTool;
    private final ChatClient chatClient;

    /**
     * 直接执行网络搜索
     *
     * @param query 搜索查询
     * @return 搜索结果
     */
    public String search(String query) {
        return webSearchTool.apply(query);
    }

    /**
     * AI增强搜索
     * 先执行网络搜索，然后让AI根据搜索结果生成总结回答
     *
     * @param query 搜索查询
     * @return AI生成的回答
     */
    public String aiSearch(String query) {
        log.info("Executing AI enhanced search for query: {}", query);

        // 先执行搜索获取原始结果
        String searchResults = webSearchTool.apply(query);

        // 让AI基于搜索结果生成回答
        String prompt = """
                请根据以下网络搜索结果，回答用户的问题。

                用户问题：%s

                搜索结果：
                %s

                请基于搜索结果给出准确、全面的回答。如果搜索结果不足以回答问题，请告知用户。
                """.formatted(query, searchResults);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    /**
     * 多源搜索
     * 同时搜索多个相关查询
     *
     * @param queries 搜索查询列表
     * @return 合并的搜索结果
     */
    public String multiSearch(List<String> queries) {
        StringBuilder combinedResults = new StringBuilder();

        for (String query : queries) {
            combinedResults.append("===== 搜索: ").append(query).append(" =====\n");
            combinedResults.append(webSearchTool.apply(query));
            combinedResults.append("\n\n");
        }

        return combinedResults.toString();
    }
}
