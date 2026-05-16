package com.zy.aiIntelligent.domain.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 聊天响应
 *
 * @author: Larry
 * @Date: 2026/02/22
 * @Description: AI 对话响应结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    /**
     * AI回复内容
     */
    private String content;

    /**
     * 会话ID（用于后续对话保持上下文）
     */
    private String conversationId;

    /**
     * 使用的模型
     */
    private String model;

    /**
     * 完成的token数（近似值）
     */
    private Integer completionTokens;

    /**
     * 提示token数（近似值）
     */
    private Integer promptTokens;

    /**
     * 总token数
     */
    private Integer totalTokens;

    /**
     * 是否来自记忆检索
     */
    private Boolean fromMemory;

    /**
     * 检索到的相关上下文
     */
    private List<String> retrievedContexts;
}
