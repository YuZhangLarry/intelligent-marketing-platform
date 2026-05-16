package com.zy.aiIntelligent.domain.log.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

/**
 * 操作类型枚举
 */
@Getter
public enum OperationType {
    /**
     * 登录
     */
    LOGIN("LOGIN", "登录"),
    /**
     * 登出
     */
    LOGOUT("LOGOUT", "登出"),
    /**
     * 创建
     */
    CREATE("CREATE", "创建"),
    /**
     * 更新
     */
    UPDATE("UPDATE", "更新"),
    /**
     * 删除
     */
    DELETE("DELETE", "删除"),
    /**
     * 其他
     */
    OTHER("OTHER", "其他");

    @EnumValue
    private final String code;

    private final String description;

    OperationType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取枚举
     */
    public static OperationType fromCode(String code) {
        for (OperationType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return OTHER;
    }

    /**
     * 根据请求方法获取操作类型
     */
    public static OperationType fromMethod(String method) {
        if (method == null) {
            return OTHER;
        }
        return switch (method.toUpperCase()) {
            case "POST" -> CREATE;
            case "PUT", "PATCH" -> UPDATE;
            case "DELETE" -> DELETE;
            default -> OTHER;
        };
    }
}
