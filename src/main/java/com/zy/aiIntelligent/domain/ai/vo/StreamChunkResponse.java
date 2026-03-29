package com.zy.aiIntelligent.domain.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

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
     * 响应类型: content, thinking, tool, end, error
     */
    private String type;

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

    // ==================== Agent 模式相关字段 ====================

    /**
     * 思考步骤列表（Agent模式）
     */
    private List<ThinkingStep> thinkingSteps;

    /**
     * 当前思考步骤索引（Agent模式）
     */
    private Integer currentStepIndex;

    /**
     * 工具调用信息（Agent模式）
     */
    private List<ToolCall> toolCalls;

    /**
     * 创建结束响应
     */
    public static StreamChunkResponse end(String conversationId) {
        return StreamChunkResponse.builder()
                .type("end")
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
                .type("content")
                .content(content)
                .isEnd(false)
                .build();
    }

    /**
     * 创建思考步骤响应
     */
    public static StreamChunkResponse thinking(int stepIndex, String stepTitle, String stepDescription) {
        ThinkingStep step = new ThinkingStep(stepTitle, stepDescription, "active");
        List<ThinkingStep> steps = new ArrayList<>();
        steps.add(step);
        return StreamChunkResponse.builder()
                .type("thinking")
                .currentStepIndex(stepIndex)
                .thinkingSteps(steps)
                .isEnd(false)
                .build();
    }

    /**
     * 创建思考完成响应
     */
    public static StreamChunkResponse thinkingCompleted() {
        return StreamChunkResponse.builder()
                .type("thinking_completed")
                .isEnd(false)
                .build();
    }

    /**
     * 创建工具调用响应
     */
    public static StreamChunkResponse toolCall(String toolName, String status, Map<String, Object> input) {
        ToolCall toolCall = ToolCall.builder()
                .name(toolName)
                .status(status)
                .input(input)
                .build();
        List<ToolCall> tools = new ArrayList<>();
        tools.add(toolCall);
        return StreamChunkResponse.builder()
                .type("tool")
                .toolCalls(tools)
                .isEnd(false)
                .build();
    }

    /**
     * 创建错误响应
     */
    public static StreamChunkResponse error(String error) {
        return StreamChunkResponse.builder()
                .type("error")
                .error(error)
                .isEnd(true)
                .build();
    }

    /**
     * 思考步骤
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ThinkingStep {
        private String title;
        private String description;
        private String status; // pending, active, completed, error
    }

    /**
     * 工具调用
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ToolCall {
        private String name;
        private String status; // running, completed, error
        private Map<String, Object> input;
        private String output;
    }
}
