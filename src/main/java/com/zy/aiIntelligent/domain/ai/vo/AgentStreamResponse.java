package com.zy.aiIntelligent.domain.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Agent流式响应
 * 支持思考过程、工具调用、信息请求等Agent特性
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentStreamResponse {

    /**
     * 响应类型
     * - thinking: 思考步骤更新
     * - thinking_completed: 思考完成
     * - content: 内容片段
     * - tool: 工具调用
     * - info_request: 请求更多信息
     * - result: 结构化结果
     * - error: 错误
     * - end: 结束
     */
    private String type;

    /**
     * 内容片段
     */
    private String content;

    /**
     * 会话ID
     */
    private String conversationId;

    /**
     * 会话ID（用于交互式Agent）
     */
    private String sessionId;

    /**
     * 是否结束
     */
    private Boolean isEnd;

    /**
     * 错误信息
     */
    private String error;

    // ==================== 思考相关 ====================

    /**
     * 思考步骤列表
     */
    private List<ThinkingStep> thinkingSteps;

    /**
     * 当前步骤索引
     */
    private Integer currentStepIndex;

    /**
     * 思考阶段状态
     */
    private String thinkingStatus; // starting, thinking, completed, error

    // ==================== 工具调用相关 ====================

    /**
     * 工具调用列表
     */
    private List<ToolCall> toolCalls;

    // ==================== 信息请求相关 ====================

    /**
     * 需要请求的信息字段
     */
    private List<String> missingFields;

    /**
     * 提示消息
     */
    private String promptMessage;

    /**
     * 已提取的信息
     */
    private Map<String, Object> extractedInfo;

    // ==================== 结构化结果相关 ====================

    /**
     * Agent执行结果
     */
    private AgentResult result;

    /**
     * 元数据
     */
    private Map<String, Object> metadata;

    // ==================== 静态工厂方法 ====================

    /**
     * 创建思考步骤响应
     */
    public static AgentStreamResponse thinking(int index, String title, String description, String status) {
        ThinkingStep step = ThinkingStep.builder()
                .title(title)
                .description(description)
                .status(status)
                .build();
        List<ThinkingStep> steps = new ArrayList<>();
        steps.add(step);
        return AgentStreamResponse.builder()
                .type("thinking")
                .currentStepIndex(index)
                .thinkingSteps(steps)
                .thinkingStatus("thinking")
                .isEnd(false)
                .build();
    }

    /**
     * 创建思考完成响应
     */
    public static AgentStreamResponse thinkingCompleted() {
        return AgentStreamResponse.builder()
                .type("thinking_completed")
                .thinkingStatus("completed")
                .isEnd(false)
                .build();
    }

    /**
     * 创建内容响应
     */
    public static AgentStreamResponse content(String content) {
        return AgentStreamResponse.builder()
                .type("content")
                .content(content)
                .isEnd(false)
                .build();
    }

    /**
     * 创建工具调用响应
     */
    public static AgentStreamResponse toolCall(String toolName, String status, Map<String, Object> input) {
        ToolCall toolCall = ToolCall.builder()
                .name(toolName)
                .status(status)
                .input(input)
                .build();
        List<ToolCall> tools = new ArrayList<>();
        tools.add(toolCall);
        return AgentStreamResponse.builder()
                .type("tool")
                .toolCalls(tools)
                .isEnd(false)
                .build();
    }

    /**
     * 创建工具调用结果响应（支持结构化输出：表格、文件下载等）
     */
    public static AgentStreamResponse toolResult(String toolName, String status, String outputType,
                                                  Map<String, Object> outputData) {
        ToolCall toolCall = ToolCall.builder()
                .name(toolName)
                .status(status)
                .outputType(outputType)
                .outputData(outputData)
                .build();
        List<ToolCall> tools = new ArrayList<>();
        tools.add(toolCall);
        return AgentStreamResponse.builder()
                .type("tool")
                .toolCalls(tools)
                .isEnd(false)
                .build();
    }

    /**
     * 创建信息请求响应
     */
    public static AgentStreamResponse infoRequest(List<String> missingFields, String promptMessage, Map<String, Object> extractedInfo) {
        return AgentStreamResponse.builder()
                .type("info_request")
                .missingFields(missingFields)
                .promptMessage(promptMessage)
                .extractedInfo(extractedInfo)
                .isEnd(false)
                .build();
    }

    /**
     * 创建结构化结果响应
     */
    public static AgentStreamResponse result(AgentResult result) {
        return AgentStreamResponse.builder()
                .type("result")
                .result(result)
                .isEnd(false)
                .build();
    }

    /**
     * 创建错误响应
     */
    public static AgentStreamResponse error(String error) {
        return AgentStreamResponse.builder()
                .type("error")
                .error(error)
                .isEnd(true)
                .build();
    }

    /**
     * 创建结束响应
     */
    public static AgentStreamResponse end(String sessionId) {
        return AgentStreamResponse.builder()
                .type("end")
                .sessionId(sessionId)
                .conversationId(sessionId)
                .isEnd(true)
                .build();
    }

    // ==================== 内部类 ====================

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
        private List<StepDetail> details;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class StepDetail {
            private String label;
            private String value;
        }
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
        private String displayName;
        private String status; // running, completed, error
        private Map<String, Object> input;
        private String output;
        private Long duration;
        /** 输出类型: table, file, text */
        private String outputType;
        /** 结构化输出数据（表格数据、文件下载信息等） */
        private Map<String, Object> outputData;
    }

    /**
     * Agent执行结果
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgentResult {
        /**
         * 结果状态
         */
        private String status; // success, partial, failed

        /**
         * 结果类型
         */
        private String resultType;

        /**
         * 主要内容
         */
        private String content;

        /**
         * 结构化数据
         */
        private Map<String, Object> data;

        /**
         * 评分（如果有）
         */
        private Integer score;

        /**
         * 反馈
         */
        private String feedback;

        /**
         * 元数据
         */
        private Map<String, Object> metadata;
    }

    /**
     * 转换为兼容的StreamChunkResponse（向后兼容）
     */
    public StreamChunkResponse toStreamChunkResponse() {
        StreamChunkResponse response = new StreamChunkResponse();
        response.setType(this.type);
        response.setContent(this.content);
        response.setConversationId(this.conversationId);
        response.setIsEnd(this.isEnd);
        response.setError(this.error);
        response.setCurrentStepIndex(this.currentStepIndex);

        // 转换思考步骤
        if (this.thinkingSteps != null) {
            List<StreamChunkResponse.ThinkingStep> legacySteps = this.thinkingSteps.stream()
                    .map(step -> {
                        StreamChunkResponse.ThinkingStep legacyStep = new StreamChunkResponse.ThinkingStep();
                        legacyStep.setTitle(step.getTitle());
                        legacyStep.setDescription(step.getDescription());
                        legacyStep.setStatus(step.getStatus());
                        return legacyStep;
                    })
                    .collect(Collectors.toList());
            response.setThinkingSteps(legacySteps);
        }

        // 转换工具调用
        if (this.toolCalls != null) {
            List<StreamChunkResponse.ToolCall> legacyTools = this.toolCalls.stream()
                    .map(tool -> {
                        StreamChunkResponse.ToolCall legacyTool = new StreamChunkResponse.ToolCall();
                        legacyTool.setName(tool.getName());
                        legacyTool.setStatus(tool.getStatus());
                        legacyTool.setInput(tool.getInput());
                        legacyTool.setOutput(tool.getOutput());
                        legacyTool.setOutputType(tool.getOutputType());
                        legacyTool.setOutputData(tool.getOutputData());
                        return legacyTool;
                    })
                    .collect(Collectors.toList());
            response.setToolCalls(legacyTools);
        }

        // 转换info_request相关字段
        response.setSessionId(this.sessionId);
        response.setMissingFields(this.missingFields);
        response.setPromptMessage(this.promptMessage);
        response.setExtractedInfo(this.extractedInfo);

        // 转换result
        if (this.result != null) {
            Map<String, Object> resultMap = new java.util.HashMap<>();
            resultMap.put("status", this.result.getStatus());
            resultMap.put("resultType", this.result.getResultType());
            resultMap.put("content", this.result.getContent());
            resultMap.put("data", this.result.getData());
            resultMap.put("score", this.result.getScore());
            resultMap.put("feedback", this.result.getFeedback());
            resultMap.put("metadata", this.result.getMetadata());
            response.setResult(resultMap);
        }

        return response;
    }
}
