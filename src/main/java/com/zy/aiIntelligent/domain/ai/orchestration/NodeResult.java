package com.zy.aiIntelligent.domain.ai.orchestration;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 节点执行结果
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Getter
public class NodeResult {

    /**
     * 状态类型
     */
    public enum Status {
        /** 成功 */
        SUCCESS,
        /** 失败 */
        FAILURE,
        /** 需要更多信息 */
        NEED_MORE_INFO,
        /** 需要优化 */
        NEED_OPTIMIZATION,
        /** 完成 */
        COMPLETED,
        /** 跳过 */
        SKIPPED
    }

    /**
     * 执行状态
     */
    private final Status status;

    /**
     * 流程状态（用于条件路由）
     */
    private final String flowStatus;

    /**
     * 输出数据
     */
    private final Map<String, Object> data;

    /**
     * 错误消息
     */
    private final String errorMessage;

    private NodeResult(Status status, String flowStatus, Map<String, Object> data, String errorMessage) {
        this.status = status;
        this.flowStatus = flowStatus;
        this.data = data != null ? data : new HashMap<>();
        this.errorMessage = errorMessage;
    }

    /**
     * 创建成功结果
     */
    public static NodeResult success() {
        return new NodeResult(Status.SUCCESS, "proceed", new HashMap<>(), null);
    }

    /**
     * 创建成功结果（带数据）
     */
    public static NodeResult success(Map<String, Object> data) {
        return new NodeResult(Status.SUCCESS, "proceed", data, null);
    }

    /**
     * 创建成功结果（带数据和流程状态）
     */
    public static NodeResult success(String flowStatus, Map<String, Object> data) {
        return new NodeResult(Status.SUCCESS, flowStatus, data, null);
    }

    /**
     * 创建需要更多信息结果
     */
    public static NodeResult needMoreInfo(String promptMessage) {
        Map<String, Object> data = new HashMap<>();
        data.put("prompt_message", promptMessage);
        data.put("need_more_info", true);
        return new NodeResult(Status.NEED_MORE_INFO, "need_more_info", data, null);
    }

    /**
     * 创建需要更多信息结果（带已提取信息）
     */
    public static NodeResult needMoreInfo(String promptMessage, Map<String, Object> extractedInfo) {
        Map<String, Object> data = new HashMap<>();
        data.put("prompt_message", promptMessage);
        data.put("need_more_info", true);
        data.put("extracted_info", extractedInfo);
        return new NodeResult(Status.NEED_MORE_INFO, "need_more_info", data, null);
    }

    /**
     * 创建需要优化结果
     */
    public static NodeResult needOptimization(Map<String, Object> data) {
        return new NodeResult(Status.NEED_OPTIMIZATION, "optimization_needed", data, null);
    }

    /**
     * 创建完成结果
     */
    public static NodeResult completed() {
        return new NodeResult(Status.COMPLETED, "completed", new HashMap<>(), null);
    }

    /**
     * 创建完成结果（带数据）
     */
    public static NodeResult completed(Map<String, Object> data) {
        return new NodeResult(Status.COMPLETED, "completed", data, null);
    }

    /**
     * 创建失败结果
     */
    public static NodeResult failure(String errorMessage) {
        Map<String, Object> data = new HashMap<>();
        data.put("error_message", errorMessage);
        return new NodeResult(Status.FAILURE, "error", data, errorMessage);
    }

    /**
     * 创建跳过结果
     */
    public static NodeResult skipped() {
        return new NodeResult(Status.SKIPPED, "skipped", new HashMap<>(), null);
    }

    /**
     * 添加数据
     */
    public NodeResult addData(String key, Object value) {
        this.data.put(key, value);
        return this;
    }

    /**
     * 合并数据
     */
    public NodeResult mergeData(Map<String, Object> additionalData) {
        if (additionalData != null) {
            this.data.putAll(additionalData);
        }
        return this;
    }

    /**
     * 是否成功
     */
    public boolean isSuccess() {
        return status == Status.SUCCESS || status == Status.COMPLETED;
    }

    /**
     * 是否失败
     */
    public boolean isFailure() {
        return status == Status.FAILURE;
    }

    /**
     * 是否需要更多信息
     */
    public boolean isNeedMoreInfo() {
        return status == Status.NEED_MORE_INFO;
    }

    /**
     * 是否需要优化
     */
    public boolean isNeedOptimization() {
        return status == Status.NEED_OPTIMIZATION;
    }

    /**
     * 是否完成
     */
    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }
}
