package com.zy.aiIntelligent.domain.ai.entities;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 营销会话实体
 * 用于持久化存储交互式营销助手的会话状态
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Data
@TableName("marketing_session")
public class MarketingSession {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会话ID（UUID）
     */
    private String sessionId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 提取的信息（JSON格式）
     */
    private String extractedInfo;

    /**
     * 当前状态: collecting（信息收集中）, processing（处理中）, completed（已完成）, failed（失败）
     */
    private String status;

    /**
     * 流程结果（JSON格式）
     */
    private String workflowResult;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 是否已删除
     */
    private Boolean deleted;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 过期时间
     */
    private LocalDateTime expireAt;
}
