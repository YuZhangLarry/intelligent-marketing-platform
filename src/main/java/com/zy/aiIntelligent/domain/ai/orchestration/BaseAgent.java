package com.zy.aiIntelligent.domain.ai.orchestration;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Agent基础类
 * 提供Agent的通用功能，包括状态提取、结果获取等
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Slf4j
public abstract class BaseAgent {

    @Autowired
    protected AgentOrchestrator orchestrator;

    /**
     * 定义Agent流程
     */
    protected abstract AgentOrchestrator.AgentDefinition defineAgent();

    /**
     * 编译Agent
     */
    public CompiledGraph compile() throws GraphStateException {
        return orchestrator.compile(defineAgent());
    }

    /**
     * 同步执行
     */
    public OverAllState execute(Map<String, Object> input) {
        return orchestrator.execute(defineAgent(), input);
    }

    /**
     * 异步执行
     */
    public CompletableFuture<OverAllState> executeAsync(Map<String, Object> input) {
        return orchestrator.executeAsync(defineAgent(), input);
    }

    /**
     * 从状态安全获取字符串值
     */
    protected String getString(OverAllState state, String key) {
        return state.value(key, "").toString();
    }

    /**
     * 从状态安全获取整数值
     */
    protected Integer getInteger(OverAllState state, String key, Integer defaultValue) {
        Object value = state.value(key).orElse(null);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 从状态安全获取Double值
     */
    protected Double getDouble(OverAllState state, String key, Double defaultValue) {
        Object value = state.value(key).orElse(null);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 从状态安全获取布尔值
     */
    protected Boolean getBoolean(OverAllState state, String key, Boolean defaultValue) {
        Object value = state.value(key).orElse(null);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return Boolean.parseBoolean(value.toString());
    }

    /**
     * 通用路由器：根据flow_status字段决定路由
     */
    protected String routeByFlowStatus(OverAllState state, String defaultRoute) {
        String flowStatus = getString(state, "flow_status");
        return flowStatus.isEmpty() ? defaultRoute : flowStatus;
    }

    /**
     * 通用路由器：根据评分决定是否需要优化
     */
    protected String routeByScore(OverAllState state, int passScore, int maxCount) {
        Integer score = getInteger(state, "score", 0);
        Integer count = getInteger(state, "optimization_count", 0);

        if (score >= passScore) {
            return "completed";
        } else if (count >= maxCount) {
            return "completed";
        } else {
            return "optimization_needed";
        }
    }
}
