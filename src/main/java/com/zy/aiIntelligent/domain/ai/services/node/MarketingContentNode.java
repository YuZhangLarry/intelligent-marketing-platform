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
 * 营销内容生成节点
 * 基于营销策略生成具体的营销内容和素材
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Component
public class MarketingContentNode implements NodeAction {

    @Autowired
    private ChatModel chatModel;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String productName = String.valueOf(state.value("product_name").orElse(""));
        String companyName = String.valueOf(state.value("company_name").orElse(""));
        String targetAudience = String.valueOf(state.value("target_audience").orElse(""));
        String marketingGoal = String.valueOf(state.value("marketing_goal").orElse(""));
        String marketingStrategy = String.valueOf(state.value("marketing_strategy").orElse(""));

        String promptText = "你是一位资深的创意文案专家，请根据营销策略生成具体的营销内容和素材：\n\n" +
                "产品信息：\n" +
                "- 产品名称：" + productName + "\n" +
                "- 公司名称：" + companyName + "\n" +
                "- 目标受众：" + targetAudience + "\n" +
                "- 营销目标：" + marketingGoal + "\n\n" +
                "营销策略参考：\n" + marketingStrategy + "\n\n" +
                "请按照ReAct（Reasoning + Action）方式生成以下营销内容：\n\n" +
                "1. Reasoning阶段：分析目标受众兴趣偏好、确定核心传播信息和调性、规划内容形式\n" +
                "2. Action阶段：生成社交媒体文案（小红书/抖音风格）、短视频脚本、图文素材、直播话术、EDM文案\n\n" +
                "内容生成要求：\n" +
                "社交媒体文案 - 标题吸引人、正文清晰、带emoji、话题标签\n" +
                "短视频脚本 - 15-60秒结构、镜头语言、场景描述\n" +
                "图文素材 - 海报设计建议、排版布局\n" +
                "直播话术 - 开场钩子、产品介绍、互动成交话术";

        ReactAgent contentAgent = ReactAgent.builder()
                .name("marketing_content_agent")
                .model(chatModel)
                .systemPrompt(promptText)
                .instruction("生成具体的营销内容素材，包括社交媒体文案、短视频脚本、图文素材、直播话术等")
                .build();

        String content = contentAgent.call("").getText();

        log.info("内容生成节点完成: " + content);

        Map<String, Object> result = new HashMap<>();
        result.put("marketing_content", content);
        result.put("product_name", productName);
        result.put("company_name", companyName);

        return result;
    }
}
