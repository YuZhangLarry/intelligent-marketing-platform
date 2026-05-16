package com.zy.aiIntelligent.domain.notification.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息通知VO
 *
 * @author Claude
 * @since 2026-03-24
 */
@Data
public class NotificationVO {

    /**
     * 通知ID
     */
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
     * 通知类型名称
     */
    private String typeName;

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
     * 链接类型
     */
    private String linkType;

    /**
     * 是否已读
     */
    private Boolean isRead;

    /**
     * 阅读时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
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
     * 扩展数据
     */
    private String extraData;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
