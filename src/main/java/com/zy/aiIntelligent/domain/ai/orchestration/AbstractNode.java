package com.zy.aiIntelligent.domain.ai.orchestration;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

/**
 * 通用节点抽象基类
 * 提供节点执行的基础能力，包括日志记录、状态处理等
 *
 * @param <C> 上下文类型
 * @author AI Assistant
 * @since 2026-03-25
 */
@Slf4j
public abstract class AbstractNode<C extends NodeContext> implements NodeAction {

    @Autowired
    protected ChatModel chatModel;

    /**
     * 获取节点名称
     */
    public abstract String getNodeName();

    /**
     * 节点执行入口
     */
    @Override
    public final Map<String, Object> apply(OverAllState state) throws Exception {
        long startTime = System.currentTimeMillis();
        log.info("[{}] 节点开始执行", getNodeName());

        try {
            // 创建节点上下文
            C context = createContext(state);

            // 执行节点逻辑
            NodeResult result = execute(context);

            long duration = System.currentTimeMillis() - startTime;
            log.info("[{}] 节点执行完成，耗时: {}ms，状态: {}", getNodeName(), duration, result.getStatus());

            return buildOutput(result, context);

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("[{}] 节点执行失败，耗时: {}ms", getNodeName(), duration, e);
            return buildErrorOutput(e);
        }
    }

    /**
     * 创建节点上下文
     */
    protected abstract C createContext(OverAllState state);

    /**
     * 执行节点逻辑
     */
    protected abstract NodeResult execute(C context) throws Exception;

    /**
     * 构建输出
     */
    protected Map<String, Object> buildOutput(NodeResult result, C context) {
        Map<String, Object> output = new HashMap<>(result.getData());
        output.put("flow_status", result.getFlowStatus());
        return output;
    }

    /**
     * 构建错误输出
     */
    protected Map<String, Object> buildErrorOutput(Exception e) {
        Map<String, Object> output = new HashMap<>();
        output.put("flow_status", "error");
        output.put("error_message", e.getMessage());
        output.put("error_type", e.getClass().getSimpleName());
        return output;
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
}
