package com.zy.aiIntelligent.domain.ai.service;

import com.zy.aiIntelligent.domain.ai.chain.AiRequestChain;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

/**
 * 提示词增强服务
 * 为图片和视频生成提供AI驱动的提示词优化功能
 *
 * @author: Larry
 * @Date: 2026/03/30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromptEnhancementService {

    private final ChatClient simpleChatClient;
    private final AiRequestChain aiRequestChain;

    /**
     * 图片提示词增强系统提示词
     */
    private static final String IMAGE_ENHANCEMENT_SYSTEM_PROMPT = """
            你是一位专业的视觉设计提示词专家。你的任务是将用户输入的简单描述优化为高质量的AI图片生成提示词。

            优化原则：
            1. 识别营销类型：自动分析是否为营销场景（如电商产品、品牌宣传、社交媒体、海报广告、美食餐饮、时尚穿搭、房地产、教育培训、科技数码、旅游风景等）
            2. 增强视觉描述：补充主体细节、材质、纹理、光影、构图、色彩等视觉元素
            3. 保持简洁精炼：避免冗余描述，突出核心视觉元素
            4. 使用描述性词汇：如"柔和光线"、"专业摄影"、"景深虚化"、"4K高清"等

            营销场景增强指南：
            - 电商产品：突出产品细节、使用专业摄影术语、强调卖点
            - 品牌宣传：强调品牌调性、高端质感、优雅构图
            - 社交媒体：增加视觉吸引力、使用流行色彩、突出情感共鸣
            - 海报广告：强化视觉冲击力、明确主题层次、使用对比色
            - 美食餐饮：描述诱人细节、温暖灯光、食欲感

            非营销场景：同样按照专业视觉描述优化，确保画面质量和艺术感。

            输出要求：只输出优化后的提示词，不要解释、不要加引号、不要分段。
            """;

    /**
     * 视频提示词增强系统提示词
     */
    private static final String VIDEO_ENHANCEMENT_SYSTEM_PROMPT = """
            你是一位专业的视频脚本和视觉描述专家。你的任务是将用户输入的简单描述优化为高质量的AI视频生成提示词。

            优化原则：
            1. 识别营销类型：自动分析是否为营销场景（如产品展示、品牌宣传、社交媒体、广告短片、美食制作、时尚展示、房产展示、教程演示、活动宣传、旅游风景等）
            2. 强化脚本结构：补充场景描述、动作变化、镜头运动、画面转场等过程细节
            3. 突出动态效果：描述运动轨迹、速度变化、节奏起伏
            4. 保持叙事连贯：确保画面之间有逻辑流畅的过渡

            营销场景增强指南：
            - 产品展示：突出产品特点、360度展示、使用场景
            - 品牌宣传：营造氛围感、品牌调性、情感渲染
            - 社交媒体：快节奏、吸引眼球、前3秒抓人
            - 广告短片：完整故事线、高潮时刻、行动召唤
            - 美食制作：过程细节、食材变化、诱人呈现

            非营销场景：同样注重叙事性和视觉连贯性，确保视频流畅自然。

            输出要求：只输出优化后的提示词，不要解释、不要加引号、不要分段。
            """;

    /**
     * 增强图片生成提示词
     *
     * @param originalPrompt 原始提示词
     * @return 增强后的提示词
     */
    public String enhanceImagePrompt(String originalPrompt) {
        if (originalPrompt == null || originalPrompt.trim().isEmpty()) {
            throw new IllegalArgumentException("原始提示词不能为空");
        }
        aiRequestChain.execute(AiRequestContext.builder()
                .content(originalPrompt)
                .build());

        log.info("开始增强图片提示词，原始: {}", truncate(originalPrompt, 50));

        try {
            Prompt prompt = new Prompt(
                new SystemMessage(IMAGE_ENHANCEMENT_SYSTEM_PROMPT),
                new UserMessage("请优化以下图片生成提示词：\n" + originalPrompt)
            );

            String enhanced = simpleChatClient.prompt(prompt)
                .call()
                .content()
                .trim();

            // 清理可能的引号和多余字符
            enhanced = cleanResponse(enhanced);

            log.info("图片提示词增强完成，结果: {}", truncate(enhanced, 50));
            return enhanced;

        } catch (Exception e) {
            log.error("图片提示词增强失败", e);
            throw new RuntimeException("提示词增强失败: " + e.getMessage(), e);
        }
    }

    /**
     * 增强视频生成提示词
     *
     * @param originalPrompt 原始提示词
     * @return 增强后的提示词
     */
    public String enhanceVideoPrompt(String originalPrompt) {
        if (originalPrompt == null || originalPrompt.trim().isEmpty()) {
            throw new IllegalArgumentException("原始提示词不能为空");
        }
        aiRequestChain.execute(AiRequestContext.builder()
                .content(originalPrompt)
                .build());

        log.info("开始增强视频提示词，原始: {}", truncate(originalPrompt, 50));

        try {
            Prompt prompt = new Prompt(
                new SystemMessage(VIDEO_ENHANCEMENT_SYSTEM_PROMPT),
                new UserMessage("请优化以下视频生成提示词：\n" + originalPrompt)
            );

            String enhanced = simpleChatClient.prompt(prompt)
                .call()
                .content()
                .trim();

            // 清理可能的引号和多余字符
            enhanced = cleanResponse(enhanced);

            log.info("视频提示词增强完成，结果: {}", truncate(enhanced, 50));
            return enhanced;

        } catch (Exception e) {
            log.error("视频提示词增强失败", e);
            throw new RuntimeException("提示词增强失败: " + e.getMessage(), e);
        }
    }

    /**
     * 清理AI响应结果
     * 移除可能的引号、markdown标记等
     */
    private String cleanResponse(String response) {
        if (response == null) {
            return "";
        }
        // 移除首尾引号
        response = response.replaceAll("^\"+|\"+$", "");
        response = response.replaceAll("^'+|'+$", "");
        response = response.replaceAll("^`+|`+$", "");
        // 移除可能的markdown代码块标记
        response = response.replaceAll("^```\\w*\\n|```$", "");
        return response.trim();
    }

    /**
     * 截断字符串用于日志
     */
    private String truncate(String str, int maxLen) {
        if (str == null) {
            return "";
        }
        if (str.length() <= maxLen) {
            return str;
        }
        return str.substring(0, maxLen) + "...";
    }
}
