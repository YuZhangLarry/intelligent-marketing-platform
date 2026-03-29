package com.zy.aiIntelligent.domain.ai.entities;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI消息实体
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@TableName("ai_message")
public class AiMessage {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 机器人ID（关联chat_bot表）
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
     * 任务ID（Agent模式异步任务追踪）
     */
    private String taskId;

    /**
     * 迭代ID（创作模式关联前次生成结果）
     */
    private String iterationId;

    /**
     * 关联资产ID（生成的图片/视频等）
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

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 逻辑删除标识
     */
    @TableLogic
    private Boolean deleted;
}
