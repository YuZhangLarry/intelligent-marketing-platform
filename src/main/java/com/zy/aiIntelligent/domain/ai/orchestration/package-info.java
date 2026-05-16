/**
 * Agent编排层（Agent Orchestration Layer）
 *
 * <p>本包提供了一套通用的Agent编排框架，支持构建复杂的AI工作流。</p>
 *
 * <h2>核心组件</h2>
 * <ul>
 *   <li>{@link com.zy.aiIntelligent.domain.ai.orchestration.AgentOrchestrator} - 通用Agent编排器</li>
 *   <li>{@link com.zy.aiIntelligent.domain.ai.orchestration.BaseAgent} - Agent基类</li>
 *   <li>{@link com.zy.aiIntelligent.domain.ai.orchestration.AbstractNode} - 节点抽象基类</li>
 *   <li>{@link com.zy.aiIntelligent.domain.ai.orchestration.NodeContext} - 节点上下文</li>
 *   <li>{@link com.zy.aiIntelligent.domain.ai.orchestration.NodeResult} - 节点执行结果</li>
 * </ul>
 *
 * <h2>专用节点基类</h2>
 * <ul>
 *   <li>{@link com.zy.aiIntelligent.domain.ai.orchestration.LLMNode} - LLM处理节点</li>
 *   <li>{@link com.zy.aiIntelligent.domain.ai.orchestration.ExtractionNode} - 信息提取节点</li>
 *   <li>{@link com.zy.aiIntelligent.domain.ai.orchestration.OptimizationNode} - 优化节点</li>
 * </ul>
 *
 * <h2>使用示例</h2>
 * <pre>{@code
 * // 1. 创建节点
 * @Component
 * public class MyNode extends LLMNode {
 *     @Override
 *     public String getNodeName() {
 *         return "my_node";
 *     }
 *
 *     @Override
 *     protected String buildSystemPrompt(NodeContext context) {
 *         return "你是一个助手";
 *     }
 * }
 *
 * // 2. 定义Agent
 * @Component
 * public class MyAgent extends BaseAgent {
 *     @Resource
 *     private MyNode myNode;
 *
 *     @Override
 *     protected AgentDefinition defineAgent() {
 *         return AgentOrchestrator.builder("我的Agent")
 *             .stateKeys("input", "output")
 *             .addNode("process", myNode)
 *             .addEdge(START, "process")
 *             .addEdge("process", END)
 *             .build();
 *     }
 * }
 *
 * // 3. 执行Agent
 * OverAllState result = myAgent.execute(Map.of("input", "用户输入"));
 * }</pre>
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
package com.zy.aiIntelligent.domain.ai.orchestration;
