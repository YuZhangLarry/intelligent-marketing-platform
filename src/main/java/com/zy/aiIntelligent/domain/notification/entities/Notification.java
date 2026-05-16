package com.zy.aiIntelligent.domain.notification.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.domain.notification.enums.NotificationType;
import com.zy.aiIntelligent.shared.entities.BaseEntity;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * 消息通知实体
 *
 * @author Claude
 * @since 2026-03-24
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("notification")
public class Notification extends BaseEntity {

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
    @TableField("link_url")
    private String linkUrl;

    /**
     * 链接类型：route(路由跳转)，url(外部链接)，none(无跳转)
     */
    @TableField("link_type")
    private String linkType;

    /**
     * 是否已读：0-未读，1-已读
     */
    @TableField("is_read")
    private Boolean isRead;

    /**
     * 阅读时间
     */
    @TableField("read_at")
    private LocalDateTime readAt;

    /**
     * 关联业务ID
     */
    @TableField("ref_id")
    private Long refId;

    /**
     * 关联业务类型
     */
    @TableField("ref_type")
    private String refType;

    /**
     * 扩展数据（JSON格式）
     */
    @TableField("extra_data")
    private String extraData;

    /**
     * 覆盖父类deleted字段，使@SuperBuilder正确处理默认值
     */
    @Builder.Default
    @TableLogic
    private Boolean deleted = false;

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
        if (typeEnum != null) {
            this.type = typeEnum.getCode();
        }
    }
}
