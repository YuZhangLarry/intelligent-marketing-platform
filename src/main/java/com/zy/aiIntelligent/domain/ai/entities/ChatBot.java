package com.zy.aiIntelligent.domain.ai.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import com.zy.aiIntelligent.shared.entities.BaseEntity;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * AI对话机器人实体
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("chat_bot")
public class ChatBot extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 机器人ID（UUID）
     */
    @TableField("bot_id")
    private String botId;

    /**
     * 机器人名称
     */
    private String name;

    /**
     * 机器人简介/描述
     */
    private String description;

    /**
     * 头像文件ID，关联sys_file.id
     */
    private Long avatar;

    /**
     * 图标背景色（前端展示用）
     */
    @TableField("icon_bg")
    private String iconBg;

    /**
     * 系统提示词
     */
    @TableField("system_prompt")
    private String systemPrompt;

    /**
     * 功能类型
     */
    @TableField("function_type")
    private FunctionType functionType;

    /**
     * 模式类型
     */
    @TableField("mode_type")
    private ModeType modeType;

    /**
     * 状态（0禁用 1启用）
     */
    private Integer status;

    /**
     * 排序序号
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 覆盖父类deleted字段，使@SuperBuilder正确处理默认值
     */
    @Builder.Default
    @TableLogic
    private Boolean deleted = false;
}
