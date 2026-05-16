package com.zy.aiIntelligent.domain.ai.orchestration;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static com.alibaba.cloud.ai.graph.StateGraph.END;
import static com.alibaba.cloud.ai.graph.StateGraph.START;
import static com.alibaba.cloud.ai.graph.action.AsyncEdgeAction.edge_async;
import static com.alibaba.cloud.ai.graph.action.AsyncNodeAction.node_async;

/**
 * 通用Agent编排器
 * 提供Agent流程的编排能力，支持节点定义、边定义、条件路由等
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Slf4j
@Component
public class AgentOrchestrator {

    /** 起始节点常量 */
    public static final String START = StateGraph.START;

    /** 结束节点常量 */
    public static final String END = StateGraph.END;

    @Autowired
    protected ChatModel chatModel;

    /**
     * Agent定义
     */
    public static class AgentDefinition {
        private final String name;
        private final List<String> stateKeys;
        private final Map<String, NodeAction> nodes = new LinkedHashMap<>();
        private final List<EdgeDefinition> edges = new ArrayList<>();
        private final List<ConditionalEdgeDefinition> conditionalEdges = new ArrayList<>();

        public AgentDefinition(String name, List<String> stateKeys) {
            this.name = name;
            this.stateKeys = stateKeys;
        }

        public void addNode(String nodeName, NodeAction node) {
            nodes.put(nodeName, node);
        }

        public void addEdge(String from, String to) {
            edges.add(new EdgeDefinition(from, to));
        }

        public void addConditionalEdge(String from, EdgeAction router,
                                      Map<String, String> routes) {
            conditionalEdges.add(new ConditionalEdgeDefinition(from, router, routes));
        }

        public String getName() {
            return name;
        }

        public List<String> getStateKeys() {
            return stateKeys;
        }

        public Map<String, NodeAction> getNodes() {
            return nodes;
        }

        public List<EdgeDefinition> getEdges() {
            return edges;
        }

        public List<ConditionalEdgeDefinition> getConditionalEdges() {
            return conditionalEdges;
        }
    }

    /**
     * 边定义
     */
    public static class EdgeDefinition {
        private final String from;
        private final String to;

        public EdgeDefinition(String from, String to) {
            this.from = from;
            this.to = to;
        }

        public String getFrom() {
            return from;
        }

        public String getTo() {
            return to;
        }
    }

    /**
     * 条件边定义
     */
    public static class ConditionalEdgeDefinition {
        private final String from;
        private final EdgeAction router;
        private final Map<String, String> routes;

        public ConditionalEdgeDefinition(String from, EdgeAction router,
                                         Map<String, String> routes) {
            this.from = from;
            this.router = router;
            this.routes = routes;
        }

        public String getFrom() {
            return from;
        }

        public EdgeAction getRouter() {
            return router;
        }

        public Map<String, String> getRoutes() {
            return routes;
        }
    }

    /**
     * 编译并执行Agent
     */
    public CompiledGraph compile(AgentDefinition definition) throws GraphStateException {
        log.info("编译Agent: {}", definition.getName());

        // 构建图 - 使用无参构造函数
        StateGraph graph = new StateGraph();

        // 添加节点
        for (Map.Entry<String, NodeAction> entry : definition.getNodes().entrySet()) {
            String name = entry.getKey();
            NodeAction node = entry.getValue();
            graph.addNode(name, node_async(node));
            log.debug("添加节点: {}", name);
        }

        // 添加边
        for (EdgeDefinition edge : definition.getEdges()) {
            if (START.equals(edge.from)) {
                graph.addEdge(START, edge.to);
            } else if (END.equals(edge.to)) {
                graph.addEdge(edge.from, END);
            } else {
                graph.addEdge(edge.from, edge.to);
            }
            log.debug("添加边: {} -> {}", edge.from, edge.to);
        }

        // 添加条件边
        for (ConditionalEdgeDefinition ce : definition.getConditionalEdges()) {
            graph.addConditionalEdges(ce.from, edge_async(ce.router), ce.routes);
            log.debug("添加条件边: {}, 路由: {}", ce.from, ce.routes);
        }

        log.info("Agent编译完成: {}, 节点数: {}", definition.getName(), definition.getNodes().size());

        return graph.compile();
    }

    /**
     * 同步执行Agent
     */
    public OverAllState execute(AgentDefinition definition, Map<String, Object> input) {
        try {
            CompiledGraph graph = compile(definition);
            return graph.invoke(input).orElse(null);
        } catch (Exception e) {
            log.error("Agent执行失败: {}", definition.getName(), e);
            throw new RuntimeException("Agent执行失败: " + e.getMessage(), e);
        }
    }

    /**
     * 异步执行Agent
     */
    public CompletableFuture<OverAllState> executeAsync(AgentDefinition definition, Map<String, Object> input) {
        return CompletableFuture.supplyAsync(() -> execute(definition, input));
    }

    /**
     * Agent构建器
     */
    public static Builder builder(String name) {
        return new Builder(name);
    }

    /**
     * Agent构建器
     */
    public static class Builder {
        private final String name;
        private final List<String> stateKeys = new ArrayList<>();
        private final Map<String, NodeAction> nodes = new LinkedHashMap<>();
        private final List<EdgeDefinition> edges = new ArrayList<>();
        private final List<ConditionalEdgeDefinition> conditionalEdges = new ArrayList<>();

        private Builder(String name) {
            this.name = name;
        }

        public Builder stateKeys(String... keys) {
            Collections.addAll(stateKeys, keys);
            return this;
        }

        public Builder addNode(String nodeName, NodeAction node) {
            nodes.put(nodeName, node);
            return this;
        }

        public Builder addEdge(String from, String to) {
            edges.add(new EdgeDefinition(from, to));
            return this;
        }

        public Builder addConditionalEdge(String from, EdgeAction router,
                                          Map<String, String> routes) {
            conditionalEdges.add(new ConditionalEdgeDefinition(from, router, routes));
            return this;
        }

        public AgentDefinition build() {
            AgentDefinition definition = new AgentDefinition(name, new ArrayList<>(stateKeys));
            definition.nodes.putAll(nodes);
            definition.edges.addAll(edges);
            definition.conditionalEdges.addAll(conditionalEdges);
            return definition;
        }
    }
}
