package com.zy.aiIntelligent.domain.ai.vo;

import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI消息VO
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
public class AiMessageVO {

    /**
     * 消息ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名（管理端展示用）
     */
    private String username;

    /**
     * 机器人ID
     */
    private String botId;

    /**
     * 模式类型
     */
    private ModeType modeType;

    /**
     * 功能类型
     */
    private FunctionType functionType;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息角色
     */
    private MessageRole role;

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 迭代ID
     */
    private String iterationId;

    /**
     * 关联资产ID
     */
    private Long assetId;

    /**
     * Token消耗量
     */
    private Integer tokens;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
