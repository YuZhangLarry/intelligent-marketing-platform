package com.zy.aiIntelligent.domain.ai.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Agent聊天请求
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentChatRequest {

    /**
     * Agent类型
     * - MARKETING_ASSISTANT: 智能营销助手
     * - MARKETING_ANALYST: 营销分析专家
     * - CONTENT_CREATOR: 内容创作助手
     * - CUSTOMER_SERVICE: 客服助手
     */
    @NotBlank(message = "Agent类型不能为空")
    private String agentType;

    /**
     * 用户消息
     */
    @NotBlank(message = "消息内容不能为空")
    private String message;

    /**
     * 会话ID（可选，用于多轮对话）
     */
    private String sessionId;

    /**
     * 会话ID（兼容旧版本）
     */
    private String conversationId;

    /**
     * 额外参数
     */
    private Map<String, Object> parameters;

    /**
     * 用户上下文信息
     */
    private Map<String, Object> context;

    /**
     * 是否启用思考过程展示（默认true）
     */
    private Boolean showThinking = true;

    /**
     * 是否启用工具调用（默认true）
     */
    private Boolean enableTools = true;

    /**
     * 超时时间（秒）
     */
    private Integer timeout = 120;
}
