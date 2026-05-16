package com.zy.aiIntelligent.domain.ai.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * AI消息角色枚举
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
public enum MessageRole {

    /**
     * 用户消息
     */
    USER("USER", "用户"),

    /**
     * AI助手消息
     */
    ASSISTANT("ASSISTANT", "助手"),

    /**
     * 系统消息
     */
    SYSTEM("SYSTEM", "系统");

    @EnumValue
    @JsonValue
    private final String code;

    private final String description;

    MessageRole(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static MessageRole fromCode(String code) {
        for (MessageRole role : values()) {
            if (role.code.equals(code)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown message role: " + code);
    }
}
