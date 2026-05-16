package com.zy.aiIntelligent.domain.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API密钥状态枚举
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Getter
@AllArgsConstructor
public enum ApiKeyStatus {

    /**
     * 禁用
     */
    DISABLED(0, "禁用"),

    /**
     * 启用
     */
    ACTIVE(1, "启用");

    private final Integer code;
    private final String description;
}
