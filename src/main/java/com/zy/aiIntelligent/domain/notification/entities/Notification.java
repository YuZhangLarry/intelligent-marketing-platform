package com.zy.aiIntelligent.domain.notification.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.domain.notification.enums.NotificationType;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 消息通知实体
 *
 * @author Claude
 * @since 2026-03-24
 */
@Data
@TableName("notification")
public class Notification {

    /**
     * 通知ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 通知类型：1-系统通知，2-活动通知，3-订单通知，4-积分通知，5-互动通知
     */
    private Integer type;

    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 跳转链接
     */
    private String linkUrl;

    /**
     * 链接类型：route(路由跳转)，url(外部链接)，none(无跳转)
     */
    private String linkType;

    /**
     * 是否已读：0-未读，1-已读
     */
    private Boolean isRead;

    /**
     * 阅读时间
     */
    private LocalDateTime readAt;

    /**
     * 关联业务ID
     */
    private Long refId;

    /**
     * 关联业务类型
     */
    private String refType;

    /**
     * 扩展数据（JSON格式）
     */
    private String extraData;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    @TableLogic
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
     * 获取通知类型枚举
     */
    public NotificationType getTypeEnum() {
        return NotificationType.fromCode(this.type);
    }

    /**
     * 设置通知类型
     */
    public void setTypeEnum(NotificationType typeEnum) {
        this.type = typeEnum.getCode();
    }
}
