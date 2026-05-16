package com.zy.aiIntelligent.domain.ai.orchestration;

import com.alibaba.cloud.ai.graph.OverAllState;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * 优化节点基类
 * 根据评估意见优化内容
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Slf4j
public abstract class OptimizationNode extends AbstractNode<NodeContext> {

    /**
     * 最大优化次数
     */
    protected int maxOptimizationCount = 3;

    /**
     * 执行优化
     */
    protected abstract Map<String, Object> performOptimization(NodeContext context) throws Exception;

    /**
     * 获取优化轮次
     */
    protected int getOptimizationCount(NodeContext context) {
        return context.getInteger("optimization_count", 0);
    }

    /**
     * 获取原始内容
     */
    protected String getOriginalContent(NodeContext context) {
        return context.getString("original_content");
    }

    /**
     * 获取反馈意见
     */
    protected String getFeedback(NodeContext context) {
        return context.getString("feedback");
    }

    /**
     * 检查是否可以继续优化
     */
    protected boolean canOptimize(NodeContext context) {
        int count = getOptimizationCount(context);
        return count < maxOptimizationCount;
    }

    @Override
    protected final NodeContext createContext(OverAllState state) {
        return new NodeContext(state);
    }

    @Override
    protected final NodeResult execute(NodeContext context) throws Exception {
        int currentCount = getOptimizationCount(context);

        log.info("[{}] 开始第 {} 轮优化", getNodeName(), currentCount + 1);

        if (!canOptimize(context)) {
            log.warn("[{}] 已达到最大优化次数 {}", getNodeName(), maxOptimizationCount);
            return NodeResult.completed();
        }

        try {
            Map<String, Object> optimizedData = performOptimization(context);
            optimizedData.put("optimization_count", currentCount + 1);
            optimizedData.put("optimized", true);

            log.info("[{}] 第 {} 轮优化完成", getNodeName(), currentCount + 1);

            return NodeResult.success("optimization_needed", optimizedData);

        } catch (Exception e) {
            log.error("[{}] 优化失败", getNodeName(), e);
            return NodeResult.failure("优化失败: " + e.getMessage());
        }
    }

    /**
     * 设置最大优化次数
     */
    public void setMaxOptimizationCount(int maxOptimizationCount) {
        this.maxOptimizationCount = maxOptimizationCount;
    }
}
