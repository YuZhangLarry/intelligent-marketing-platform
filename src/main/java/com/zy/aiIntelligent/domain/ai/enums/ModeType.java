package com.zy.aiIntelligent.domain.ai.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * AI模式类型枚举
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
public enum ModeType {

    /**
     * 对话模式 - 多轮对话，需要上下文记忆
     */
    DIALOGUE("DIALOGUE", "对话模式"),

    /**
     * Agent模式 - 图编排，内部状态流转
     */
    AGENT("AGENT", "Agent模式"),

    /**
     * 创作模式 - AI生图、AI生视频
     */
    CREATION("CREATION", "创作模式");

    @EnumValue
    @JsonValue
    private final String code;

    private final String description;

    ModeType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static ModeType fromCode(String code) {
        for (ModeType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown mode type: " + code);
    }
}
