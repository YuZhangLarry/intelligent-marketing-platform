package com.zy.aiIntelligent.domain.log.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

/**
 * 日志类型枚举
 */
@Getter
public enum LogType {
    /**
     * 登录日志
     */
    LOGIN("LOGIN", "登录日志"),
    /**
     * 操作日志
     */
    OPERATION("OPERATION", "操作日志");

    @EnumValue
    private final String code;

    private final String description;

    LogType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取枚举
     */
    public static LogType fromCode(String code) {
        for (LogType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
