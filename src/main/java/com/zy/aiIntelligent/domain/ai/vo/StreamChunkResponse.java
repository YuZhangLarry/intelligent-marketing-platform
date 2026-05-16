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
     * 会话ID（Agent交互模式）
     */
    private String sessionId;

    /**
     * 需要补充的字段列表（info_request类型）
     */
    private List<String> missingFields;

    /**
     * 提示消息（info_request类型）
     */
    private String promptMessage;

    /**
     * 已提取的信息（info_request类型）
     */
    private Map<String, Object> extractedInfo;

    /**
     * 结构化结果（result类型）
     */
    private Map<String, Object> result;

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
     * 创建信息请求响应（交互式Agent模式，请求用户补充信息）
     */
    public static StreamChunkResponse infoRequest(List<String> missingFields, String promptMessage, Map<String, Object> extractedInfo) {
        return StreamChunkResponse.builder()
                .type("info_request")
                .missingFields(missingFields)
                .promptMessage(promptMessage)
                .extractedInfo(extractedInfo)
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
        /** 输出类型: table, file, text */
        private String outputType;
        /** 结构化输出数据（表格数据、文件下载信息等） */
        private Map<String, Object> outputData;
    }
}
