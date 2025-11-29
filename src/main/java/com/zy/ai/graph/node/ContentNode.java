package com.zy.ai.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;

import java.util.Map;

/**
 * @author: Larry
 * @Date: 2025 /11 /18 / 1:46
 * @Description:
 */

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.alibaba.cloud.ai.graph.utils.TryConsumer.log;

/**
 * @author: Larry
 * @Date: 2025 /11 /18 / 1:46
 * @Description: 内容生成节点，基于提取的信息生成旅行攻略
 */
@Component
public class ContentNode implements NodeAction {

    @Autowired
    private ChatModel chatModel;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // 从状态中获取旅行信息
        // 从状态中获取旅行信息时，显式转为String
        String city = String.valueOf(state.value("city", ""));
        String peopleCount = String.valueOf(state.value("people_count", ""));
        String days = String.valueOf(state.value("days", ""));
        String budget = String.valueOf(state.value("budget", ""));

        // 构造ReAct提示词
        String promptText = String.format("""
            你是一位专业的旅行规划师，请根据以下信息为用户制定一份详细的旅行攻略，格式类似于小红书文章风格：
            
            🎯 旅行信息：
            - 目的地：%s
            - 出行人数：%s人
            - 旅行天数：%s天
            - 预算：%s元
            
            请按照ReAct（Reasoning + Action）方式完成以下任务：
            
            1. 🧠 Reasoning阶段：
               - 分析该城市的特色和必游景点
               - 根据预算和天数合理分配时间和费用
               - 考虑出行人数对住宿和交通的影响
            
            2. 🎯 Action阶段：
               - 推荐每日行程安排
               - 推荐必去景点和特色美食
               - 推荐性价比高的住宿选择
               - 提供实用的旅行小贴士
            
            请输出一篇结构清晰、内容丰富的旅行攻略，包含以下要素：
            - 📋 行程概览（简洁明了）
            - 🗓️ 详细行程安排（按天数划分）
            - 🏞️ 景点推荐（附简要介绍和门票信息）
            - 🏨 住宿推荐（不同价位选择）
            - 🍜 美食推荐（当地特色小吃和餐厅）
            - 💡 实用贴士（交通、天气、注意事项等）
            
            文章风格要求：
            - 亲切友好的语气
            - 丰富的emoji表情
            - 清晰的标题和分段
            - 实用性强的建议
            """, city, peopleCount, days, budget);

        // 调用大模型生成内容
        ReactAgent contentAgent = ReactAgent.builder()
                .name("content_agent")
                .model(chatModel)
                .systemPrompt(promptText)
                .instruction("最多执行3次工具调用后必须给出最终答案")
                .build();
         String content =contentAgent.call("").getText();
         log.info("content节点完成" + content);
        // 构造返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("travel_content", content);
        result.put("city", city);
        result.put("people_count", peopleCount);
        result.put("days", days);
        result.put("budget", budget);
        return result;
    }
}

