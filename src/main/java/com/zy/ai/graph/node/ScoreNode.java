package com.zy.ai.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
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
 * @Date: 2025 /11 /18 / 1:49
 * @Description: 评分节点，对生成的旅行攻略进行评分
 */
@Component
public class ScoreNode implements NodeAction {

    @Autowired
    private ChatModel chatModel;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // 获取旅行攻略内容
        String travelContent = state.value("travel_content", "");
        String city = state.value("city", "");

        // 构造评分提示词
        String promptText = String.format("""
            请作为专业的旅行攻略评审员，对以下%s的旅行攻略进行评分（满分100分）：
            
            %s
            
            评分标准如下：
            1. 内容完整性（30分）：是否包含行程、景点、住宿、美食等关键信息
            2. 实用性（25分）：信息是否准确、实用，是否考虑了预算和时间限制
            3. 结构清晰度（20分）：排版是否清晰，易于阅读
            4. 创意性（15分）：是否有独特的推荐或视角
            5. 语言表达（10分）：语言是否流畅、吸引人
            
            请严格按照以下JSON格式返回评分结果，不要包含其他内容：
            {
              "score": 评分分数（整数）,
              "feedback": "评分理由"
            }
            """, city, travelContent);

        // 调用大模型进行评分
        Prompt prompt = new Prompt(new UserMessage(promptText));
        String response = chatModel.call(prompt).getResult().getOutput().getText();
        // 解析评分结果
        Map<String, Object> scoreResult = parseScoreResponse(response);

        // 添加流程控制标识
        Integer score = (Integer) scoreResult.get("score");
        if (score != null && score >= 80) {
            scoreResult.put("flow_status", "completed"); // 评分>=80，结束流程
        } else {
            scoreResult.put("flow_status", "optimization_needed"); // 评分<80，需要优化
        }

        return scoreResult;
    }

    /**
     * 解析评分响应
     */
    private Map<String, Object> parseScoreResponse(String response) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 简化的解析逻辑，实际应使用JSON解析库
            int scoreStart = response.indexOf("\"score\"") + 9;
            int scoreEnd = response.indexOf(",", scoreStart);
            String scoreStr = response.substring(scoreStart, scoreEnd).trim();
            result.put("score", Integer.parseInt(scoreStr));

            int feedbackStart = response.indexOf("\"feedback\"") + 12;
            int feedbackEnd = response.lastIndexOf("\"}");
            if (feedbackEnd == -1) {
                feedbackEnd = response.length() - 1;
            }
            String feedback = response.substring(feedbackStart, feedbackEnd).trim();
            log.info("feedback节点完成" + feedback);
            // 移除首尾引号
            if (feedback.startsWith("\"") && feedback.endsWith("\"")) {
                feedback = feedback.substring(1, feedback.length() - 1);
            }
            result.put("feedback", feedback);
        } catch (Exception e) {
            // 默认评分
            result.put("score", 75);
            result.put("feedback", "默认评分，需要进一步优化");
        }

        return result;
    }
}
