package com.zy.aiIntelligent.domain.log.enums;

import lombok.Getter;

/**
 * 登录类型枚举
 */
@Getter
public enum LoginType {
    /**
     * 登录
     */
    LOGIN("LOGIN", "登录"),
    /**
     * 登出
     */
    LOGOUT("LOGOUT", "登出"),
    /**
     * 刷新Token
     */
    REFRESH_TOKEN("REFRESH_TOKEN", "刷新Token");

    private final String code;
    private final String description;

    LoginType(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
