// ImprovementNode.java
package com.zy.ai.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.alibaba.cloud.ai.graph.utils.TryConsumer.log;

/**
 * @author: Larry
 * @Date: 2025 /11 /18 / 1:49
 * @Description: 改进节点，对评分较低的旅行攻略进行优化改进
 */
@Component
public class ImprovementNode implements NodeAction {

    @Autowired
    private ChatModel chatModel;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // 从状态中获取原始信息和需要改进的内容
        // 显式转换为String，避免类型不匹配
        String city = String.valueOf(state.value("city", ""));
        String peopleCount = String.valueOf(state.value("people_count", ""));
        String days = String.valueOf(state.value("days", ""));
        String budget = String.valueOf(state.value("budget", ""));
        String originalContent = String.valueOf(state.value("travel_content", ""));
        String feedback = String.valueOf(state.value("feedback", ""));

        // 构造改进提示词
        String improvementPrompt = String.format("""
            你是一位专业的旅行规划师，请根据以下反馈意见对旅行攻略进行改进和优化：
            
            🎯 原始旅行信息：
            - 目的地：%s
            - 出行人数：%s人
            - 旅行天数：%s天
            - 预算：%s元
            
            📝 原始攻略内容：
            %s
            
            ❌ 评审反馈：
            %s
            
            请按照以下要求重新生成一份更优质的旅行攻略：
            
            1. 🎯 针对性改进：
               - 重点解决评审反馈中指出的问题
               - 弥补原攻略中的不足和遗漏
               
            2. ✨ 内容优化：
               - 提升内容完整性和准确性
               - 增强实用性和可操作性
               - 优化结构和排版，提高可读性
               
            3. 🔄 格式要求：
               - 保持小红书风格的文章格式
               - 使用丰富的emoji表情和清晰的标题
               - 确保内容结构包括：行程概览、详细日程、景点推荐、住宿建议、美食推荐、实用贴士等部分
               
            请输出改进后的完整旅行攻略：
            """, city, peopleCount, days, budget, originalContent, feedback);

        // 使用ReactAgent生成改进后的内容
        ReactAgent improvementAgent = ReactAgent.builder()
                .name("improvement_agent")
                .model(chatModel)
                .systemPrompt(improvementPrompt)
                .instruction("根据反馈意见对旅行攻略进行针对性改进，生成更优质的内容")
                .build();

        String improvedContent = improvementAgent.call("").getText();
        log.info("improve节点完成" + improvedContent);
        // 构造返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("travel_content", improvedContent);
        result.put("city", city);
        result.put("people_count", peopleCount);
        result.put("days", days);
        result.put("budget", budget);
        result.put("improved", true); // 标记这是改进后的内容

        return result;
    }
}
