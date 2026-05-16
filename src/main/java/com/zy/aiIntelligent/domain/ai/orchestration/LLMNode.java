package com.zy.aiIntelligent.domain.ai.orchestration;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * LLM节点基类
 * 提供基于大语言模型的节点处理能力
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Slf4j
public abstract class LLMNode extends AbstractNode<NodeContext> {

    /**
     * 执行LLM处理
     */
    protected abstract String processWithLLM(NodeContext context) throws Exception;

    /**
     * 构建系统提示词
     */
    protected abstract String buildSystemPrompt(NodeContext context);

    /**
     * 构建用户指令
     */
    protected String buildInstruction(NodeContext context) {
        return "";
    }

    @Override
    protected final NodeResult execute(NodeContext context) throws Exception {
        try {
            String result = processWithLLM(context);
            return NodeResult.success(buildResultData(result, context));
        } catch (Exception e) {
            log.error("LLM处理失败: {}", getNodeName(), e);
            return NodeResult.failure("处理失败: " + e.getMessage());
        }
    }

    /**
     * 使用ReactAgent处理
     */
    protected String processWithReactAgent(NodeContext context) {
        try {
            String systemPrompt = buildSystemPrompt(context);
            String instruction = buildInstruction(context);

            ReactAgent agent = ReactAgent.builder()
                    .name(getNodeName() + "_agent")
                    .model(chatModel)
                    .systemPrompt(systemPrompt)
                    .instruction(instruction)
                    .build();

            return agent.call("").getText();
        } catch (Exception e) {
            log.error("ReactAgent调用失败", e);
            throw new RuntimeException("ReactAgent调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建结果数据
     */
    protected Map<String, Object> buildResultData(String llmOutput, NodeContext context) {
        Map<String, Object> data = new HashMap<>();
        data.put(getOutputKey(), llmOutput);
        return data;
    }

    /**
     * 获取输出数据的键名
     */
    protected String getOutputKey() {
        return "output";
    }

    @Override
    protected final NodeContext createContext(OverAllState state) {
        return new NodeContext(state);
    }
}
