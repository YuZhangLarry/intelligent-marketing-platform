package com.zy.aiIntelligent.domain.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流式响应块
 *
 * @author: Larry
 * @Date: 2026/02/22
 * @Description: SSE流式响应的每一块数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StreamChunkResponse {

    /**
     * 内容片段
     */
    private String content;

    /**
     * 会话ID（第一次返回时包含）
     */
    private String conversationId;

    /**
     * 是否为结束标记
     */
    private Boolean isEnd;

    /**
     * 错误信息（如果有错误）
     */
    private String error;

    /**
     * 创建结束响应
     */
    public static StreamChunkResponse end(String conversationId) {
        return StreamChunkResponse.builder()
                .content("")
                .conversationId(conversationId)
                .isEnd(true)
                .build();
    }

    /**
     * 创建内容响应
     */
    public static StreamChunkResponse content(String content) {
        return StreamChunkResponse.builder()
                .content(content)
                .isEnd(false)
                .build();
    }

    /**
     * 创建错误响应
     */
    public static StreamChunkResponse error(String error) {
        return StreamChunkResponse.builder()
                .error(error)
                .isEnd(true)
                .build();
    }
}
