package com.zy.aiIntelligent.domain.ai.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.shared.entities.BaseEntity;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * 营销会话实体
 * 用于持久化存储交互式营销助手的会话状态
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("marketing_session")
public class MarketingSession extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会话ID（UUID）
     */
    @TableField("session_id")
    private String sessionId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 提取的信息（JSON格式）
     */
    @TableField("extracted_info")
    private String extractedInfo;

    /**
     * 当前状态: collecting（信息收集中）, processing（处理中）, completed（已完成）, failed（失败）
     */
    private String status;

    /**
     * 流程结果（JSON格式）
     */
    @TableField("workflow_result")
    private String workflowResult;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 过期时间
     */
    @TableField("expire_at")
    private LocalDateTime expireAt;

    /**
     * 覆盖父类deleted字段，使@SuperBuilder正确处理默认值
     */
    @Builder.Default
    @TableLogic
    private Boolean deleted = false;
}
