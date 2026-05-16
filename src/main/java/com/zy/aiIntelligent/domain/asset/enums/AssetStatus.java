package com.zy.aiIntelligent.domain.asset.enums;

import lombok.Getter;

/**
 * 资产状态枚举
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Getter
public enum AssetStatus {
    /**
     * 生成中
     */
    GENERATING(0, "生成中"),

    /**
     * 已完成
     */
    COMPLETED(1, "已完成"),

    /**
     * 生成失败
     */
    FAILED(2, "生成失败"),

    /**
     * 已删除
     */
    DELETED(-1, "已删除");

    private final Integer code;
    private final String description;

    AssetStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static AssetStatus fromCode(Integer code) {
        for (AssetStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
