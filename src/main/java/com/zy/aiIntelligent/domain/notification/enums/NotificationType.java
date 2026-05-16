package com.zy.aiIntelligent.domain.notification.enums;

import lombok.Getter;

/**
 * 通知类型枚举
 *
 * @author Claude
 * @since 2026-03-24
 */
@Getter
public enum NotificationType {

    SYSTEM(1, "系统通知"),
    ACTIVITY(2, "活动通知"),
    ORDER(3, "订单通知"),
    POINTS(4, "积分通知"),
    INTERACTION(5, "互动通知"),
    AI_ASSET(6, "AI资产通知"),
    MARKETING(7, "营销策略通知");

    private final Integer code;
    private final String desc;

    NotificationType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static NotificationType fromCode(Integer code) {
        if (code == null) {
            return SYSTEM;
        }
        for (NotificationType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return SYSTEM;
    }
}
