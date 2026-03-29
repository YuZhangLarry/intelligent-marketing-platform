package com.zy.aiIntelligent.domain.ai.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * AI功能类型枚举
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
public enum FunctionType {

    // ==================== 对话模式 ====================
    /**
     * 营销策略分析 - 已有产品，询问营销策略
     */
    STRATEGY_ANALYSIS("STRATEGY_ANALYSIS", "营销策略分析", ModeType.DIALOGUE),

    /**
     * 营销咨询顾问 - 创意想法，提供专业建议
     */
    CONSULTANT("CONSULTANT", "营销咨询顾问", ModeType.DIALOGUE),

    // ==================== Agent模式 ====================
    /**
     * 智能营销助手 - 全方位营销功能支持
     */
    MARKETING_ASSISTANT("MARKETING_ASSISTANT", "智能营销助手", ModeType.AGENT),

    /**
     * 智能营销素材生成 - 自动优化用户输入
     */
    MATERIAL_OPTIMIZE("MATERIAL_OPTIMIZE", "智能营销素材生成", ModeType.AGENT),

    // ==================== 创作模式 ====================
    /**
     * 营销海报生成 - 精美海报，一键生成
     */
    POSTER_GEN("POSTER_GEN", "营销海报生成", ModeType.CREATION),

    /**
     * 营销产品优化 - 智能优化产品卖点
     */
    PRODUCT_OPTIMIZE("PRODUCT_OPTIMIZE", "营销产品优化", ModeType.CREATION),

    /**
     * 营销视频生成 - 视频内容，智能创作
     */
    VIDEO_GEN("VIDEO_GEN", "营销视频生成", ModeType.CREATION);

    @EnumValue
    @JsonValue
    private final String code;

    private final String description;

    private final ModeType modeType;

    FunctionType(String code, String description, ModeType modeType) {
        this.code = code;
        this.description = description;
        this.modeType = modeType;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public ModeType getModeType() {
        return modeType;
    }

    public static FunctionType fromCode(String code) {
        for (FunctionType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown function type: " + code);
    }
}
