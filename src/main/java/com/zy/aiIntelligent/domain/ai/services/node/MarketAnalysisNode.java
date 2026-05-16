package com.zy.aiIntelligent.domain.ai.services.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.alibaba.cloud.ai.graph.utils.TryConsumer.log;

/**
 * 市场分析节点
 * 分析目标市场、竞争环境和潜在机会
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Component
public class MarketAnalysisNode implements NodeAction {

    @Autowired
    private ChatModel chatModel;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String productName = String.valueOf(state.value("product_name").orElse(""));
        String companyName = String.valueOf(state.value("company_name").orElse(""));
        String industry = String.valueOf(state.value("industry").orElse(""));
        String targetAudience = String.valueOf(state.value("target_audience").orElse(""));
        String budget = String.valueOf(state.value("budget").orElse(""));

        String promptText = "你是一位专业的市场分析师，请对以下产品进行市场分析：\n\n" +
                "产品信息：\n" +
                "- 产品名称：" + productName + "\n" +
                "- 公司名称：" + companyName + "\n" +
                "- 所属行业：" + industry + "\n" +
                "- 目标受众：" + targetAudience + "\n" +
                "- 营销预算：" + budget + "万元\n\n" +
                "请从以下维度进行深入分析：\n\n" +
                "1. 市场环境分析 - 行业现状、市场规模与增长潜力、政策环境\n" +
                "2. 目标受众画像 - 核心用户特征、需求痛点、行为习惯\n" +
                "3. 竞争环境分析 - 主要竞争对手、竞争策略、差异化机会\n" +
                "4. SWOT分析 - 优势、劣势、机会、威胁\n\n" +
                "请以结构化的JSON格式返回分析结果。";

        ReactAgent analysisAgent = ReactAgent.builder()
                .name("market_analysis_agent")
                .model(chatModel)
                .systemPrompt(promptText)
                .instruction("执行市场环境分析、目标受众画像、竞争分析和SWOT分析")
                .build();

        String response = analysisAgent.call("").getText();

        log.info("市场分析节点完成: " + response);

        Map<String, Object> result = new HashMap<>();
        result.put("market_analysis", response);
        result.put("product_name", productName);
        result.put("company_name", companyName);

        return result;
    }
}
