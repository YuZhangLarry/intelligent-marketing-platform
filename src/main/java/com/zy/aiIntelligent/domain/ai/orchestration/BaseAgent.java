package com.zy.aiIntelligent.domain.ai.orchestration;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import jakarta.annotation.PostConstruct;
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
     * 缓存的编译后图（只编译一次，线程安全复用）
     */
    private CompiledGraph cachedGraph;

    /**
     * 定义Agent流程
     */
    protected abstract AgentOrchestrator.AgentDefinition defineAgent();

    /**
     * 初始化：编译Agent图（只执行一次）
     */
    @PostConstruct
    public void init() {
        try {
            AgentOrchestrator.AgentDefinition definition = defineAgent();
            this.cachedGraph = orchestrator.compile(definition);
            log.info("Agent图预编译完成: {}", definition.getName());
        } catch (GraphStateException e) {
            log.error("Agent图预编译失败", e);
            throw new RuntimeException("Agent图预编译失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取编译后的Agent图（返回缓存实例）
     */
    public CompiledGraph compile() throws GraphStateException {
        if (cachedGraph == null) {
            // 降级：如果初始化失败，尝试重新编译
            init();
        }
        return cachedGraph;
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
