package com.zy.aiIntelligent.domain.ai.vo;

import com.zy.aiIntelligent.domain.ai.enums.ChatModelEnum;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 聊天请求
 *
 * @author: Larry
 * @Date: 2026/02/22
 * @Description: AI 对话请求参数
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    /**
     * 用户消息
     */
    @NotBlank(message = "消息内容不能为空")
    @Size(min = 1, max = 8000, message = "消息内容长度必须在1-8000之间")
    private String message;

    /**
     * 会话ID（用于保持多轮对话上下文）
     * 首次对话时为空，后续对话传入之前返回的 conversationId
     */
    private String conversationId;

    /**
     * 模型选择（不传则使用默认模型 qwen-max）
     */
    private String model;

    /**
     * 系统提示词（用于设置AI的角色和行为）
     */
    private String systemPrompt;

    /**
     * 温度参数（0-1，越高越随机）
     */
    private Double temperature;

    /**
     * 最大token数
     */
    private Integer maxTokens;

    /**
     * 是否启用记忆功能（使用向量数据库存储对话历史）
     */
    private Boolean enableMemory;

    /**
     * 是否启用流式响应
     */
    private Boolean stream;

    /**
     * 额外参数
     */
    private Map<String, Object> extraParams;

    /**
     * 模式类型（DIALOGUE/AGENT）
     * 用于区分不同的AI交互模式
     */
    private String modeType;

    /**
     * 功能类型（如STRATEGY_ANALYSIS、CONSULTANT等）
     * 在营销模式下用于指定具体的营销功能
     */
    private String functionType;

    /**
     * 机器人ID（指定与哪个机器人对话）
     * 用于根据botId+userId获取历史消息
     */
    private String botId;

    /**
     * 已收集的信息（AGENT模式下，用于补充信息请求的回传）
     */
    private Map<String, Object> collectedInfo;
}
