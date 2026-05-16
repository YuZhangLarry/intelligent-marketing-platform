package com.zy.aiIntelligent.domain.ai.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import com.zy.aiIntelligent.shared.entities.BaseEntity;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * AI消息实体
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("ai_message")
public class AiMessage extends BaseEntity {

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
    @TableField("bot_id")
    private String botId;

    /**
     * 模式类型
     */
    @TableField("mode_type")
    private ModeType modeType;

    /**
     * 功能类型
     */
    @TableField("function_type")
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
    @TableField("task_id")
    private String taskId;

    /**
     * 迭代ID（创作模式关联前次生成结果）
     */
    @TableField("iteration_id")
    private String iterationId;

    /**
     * 关联资产ID（生成的图片/视频等）
     */
    @TableField("asset_id")
    private Long assetId;

    /**
     * Token消耗量
     */
    private Integer tokens;

    /**
     * 覆盖父类deleted字段，使@SuperBuilder正确处理默认值
     */
    @Builder.Default
    @TableLogic
    private Boolean deleted = false;
}
