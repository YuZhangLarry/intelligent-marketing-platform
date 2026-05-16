package com.zy.aiIntelligent.domain.points.enums;

import lombok.Getter;

/**
 * 积分来源枚举
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Getter
public enum PointsSource {
    /**
     * 系统赠送
     */
    SYSTEM_GIFT(1, "系统赠送"),

    /**
     * 每日签到
     */
    DAILY_CHECK_IN(2, "每日签到"),

    /**
     * 连续签到
     */
    CONTINUOUS_CHECK_IN(3, "连续签到"),

    /**
     * 完成任务
     */
    TASK_COMPLETE(4, "完成任务"),

    /**
     * 邀请用户
     */
    INVITE_USER(5, "邀请用户"),

    /**
     * 内容创作
     */
    CONTENT_CREATE(6, "内容创作"),

    /**
     * 内容点赞
     */
    CONTENT_LIKE(7, "内容点赞"),

    /**
     * 内容收藏
     */
    CONTENT_FAVORITE(8, "内容收藏"),

    /**
     * 评论互动
     */
    COMMENT_INTERACT(9, "评论互动"),

    /**
     * 兑换商品
     */
    EXCHANGE_GOODS(101, "兑换商品"),

    /**
     * 兑换服务
     */
    EXCHANGE_SERVICE(102, "兑换服务"),

    /**
     * 积分过期扣减
     */
    EXPIRE_DEDUCT(103, "积分过期扣减"),

    /**
     * 充值购买
     */
    RECHARGE(10, "充值购买"),

    /**
     * AI图片生成
     */
    AI_IMAGE_GENERATE(11, "AI图片生成"),

    /**
     * AI视频生成
     */
    AI_VIDEO_GENERATE(12, "AI视频生成"),

    /**
     * AI对话
     */
    AI_CHAT(13, "AI对话"),

    /**
     * AI营销策略
     */
    AI_MARKETING(14, "AI营销策略"),

    /**
     * 管理员调整
     */
    ADMIN_ADJUST(999, "管理员调整");

    private final Integer code;
    private final String description;

    PointsSource(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PointsSource fromCode(Integer code) {
        for (PointsSource source : values()) {
            if (source.code.equals(code)) {
                return source;
            }
        }
        return null;
    }
}
