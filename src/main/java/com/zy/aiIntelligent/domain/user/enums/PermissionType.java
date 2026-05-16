package com.zy.aiIntelligent.domain.user.enums;

import lombok.Getter;

/**
 * 权限类型枚举
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Getter
public enum PermissionType {
    /**
     * 菜单权限
     */
    MENU(1, "菜单"),

    /**
     * 按钮权限
     */
    BUTTON(2, "按钮"),

    /**
     * 接口权限
     */
    API(3, "接口"),

    /**
     * 数据权限
     */
    DATA(4, "数据");

    private final Integer code;
    private final String description;

    PermissionType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PermissionType fromCode(Integer code) {
        for (PermissionType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
