package com.zy.aiIntelligent.domain.ai.entities;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI对话机器人实体
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@TableName("chat_bot")
public class ChatBot {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 机器人ID（UUID）
     */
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
    private String iconBg;

    /**
     * 系统提示词
     */
    private String systemPrompt;

    /**
     * 功能类型
     */
    private FunctionType functionType;

    /**
     * 模式类型
     */
    private ModeType modeType;

    /**
     * 状态（0禁用 1启用）
     */
    private Integer status;

    /**
     * 排序序号
     */
    private Integer sortOrder;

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
