package com.zy.aiIntelligent.domain.user.enums;

import lombok.Getter;

/**
 * 用户状态枚举
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Getter
public enum UserStatus {
    /**
     * 正常
     */
    NORMAL(1, "正常"),

    /**
     * 禁用
     */
    DISABLED(0, "禁用"),

    /**
     * 锁定
     */
    LOCKED(-1, "锁定"),

    /**
     * 已删除
     */
    DELETED(-2, "已删除");

    private final Integer code;
    private final String description;

    UserStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static UserStatus fromCode(Integer code) {
        for (UserStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
