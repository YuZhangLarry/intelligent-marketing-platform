package com.zy.aiIntelligent.domain.points.enums;

import lombok.Getter;

/**
 * 积分类型枚举
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Getter
public enum PointsType {
    /**
     * 收入
     */
    INCOME(1, "收入"),

    /**
     * 支出
     */
    EXPENSE(2, "支出");

    private final Integer code;
    private final String description;

    PointsType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PointsType fromCode(Integer code) {
        for (PointsType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
