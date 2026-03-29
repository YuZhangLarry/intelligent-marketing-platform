package com.zy.aiIntelligent.domain.asset.enums;

import lombok.Getter;

/**
 * 资产类型枚举
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Getter
public enum AssetType {
    /**
     * 文本
     */
    TEXT(1, "文本"),

    /**
     * 图片
     */
    IMAGE(2, "图片"),

    /**
     * 视频
     */
    VIDEO(3, "视频"),

    /**
     * 音频
     */
    AUDIO(4, "音频");

    private final Integer code;
    private final String description;

    AssetType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static AssetType fromCode(Integer code) {
        for (AssetType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
