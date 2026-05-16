package com.zy.aiIntelligent.domain.ai.orchestration;

import com.alibaba.cloud.ai.graph.OverAllState;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 节点上下文
 * 提供节点执行过程中需要的上下文信息
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Getter
public class NodeContext {

    /**
     * 原始状态
     */
    private final OverAllState state;

    /**
     * 输入数据
     */
    private final Map<String, Object> inputData;

    /**
     * 临时数据（节点间传递）
     */
    private final Map<String, Object> transientData;

    public NodeContext(OverAllState state) {
        this.state = state;
        this.inputData = new HashMap<>();
        this.transientData = new HashMap<>();

        // 从状态中复制所有数据到输入数据
        // 使用 value() 方法获取 Optional，然后检查是否有值
        for (String key : state.data().keySet()) {
            state.value(key).ifPresent(value -> inputData.put(key, value));
        }
    }

    /**
     * 获取输入值
     */
    @SuppressWarnings("unchecked")
    public <T> T getInput(String key, Class<T> type) {
        Object value = inputData.get(key);
        if (value == null) {
            return null;
        }
        return (T) value;
    }

    /**
     * 获取输入值（带默认值）
     */
    @SuppressWarnings("unchecked")
    public <T> T getInput(String key, Class<T> type, T defaultValue) {
        Object value = inputData.get(key);
        if (value == null) {
            return defaultValue;
        }
        return (T) value;
    }

    /**
     * 获取字符串输入
     */
    public String getString(String key) {
        return getString(key, "");
    }

    /**
     * 获取字符串输入（带默认值）
     */
    public String getString(String key, String defaultValue) {
        Object value = inputData.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    /**
     * 获取整数输入
     */
    public Integer getInteger(String key) {
        return getInteger(key, 0);
    }

    /**
     * 获取整数输入（带默认值）
     */
    public Integer getInteger(String key, Integer defaultValue) {
        Object value = inputData.get(key);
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
     * 获取Double输入
     */
    public Double getDouble(String key) {
        return getDouble(key, 0.0);
    }

    /**
     * 获取Double输入（带默认值）
     */
    public Double getDouble(String key, Double defaultValue) {
        Object value = inputData.get(key);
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
     * 获取布尔输入
     */
    public Boolean getBoolean(String key) {
        return getBoolean(key, false);
    }

    /**
     * 获取布尔输入（带默认值）
     */
    public Boolean getBoolean(String key, Boolean defaultValue) {
        Object value = inputData.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return Boolean.parseBoolean(value.toString());
    }

    /**
     * 设置临时数据
     */
    public void setTransient(String key, Object value) {
        transientData.put(key, value);
    }

    /**
     * 获取临时数据
     */
    @SuppressWarnings("unchecked")
    public <T> T getTransient(String key, Class<T> type) {
        Object value = transientData.get(key);
        if (value == null) {
            return null;
        }
        return (T) value;
    }

    /**
     * 从原始状态获取值
     */
    public <T> T fromState(String key, Class<T> type) {
        Optional<Object> value = state.value(key);
        if (value.isEmpty()) {
            return null;
        }
        return type.cast(value.get());
    }

    /**
     * 检查输入是否包含指定key
     */
    public boolean hasInput(String key) {
        return inputData.containsKey(key) && inputData.get(key) != null;
    }
}
