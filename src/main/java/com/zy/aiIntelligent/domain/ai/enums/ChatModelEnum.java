package com.zy.aiIntelligent.domain.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 聊天模型枚举
 *
 * @author: Larry
 * @Date: 2026/02/22
 * @Description: 定义支持的阿里云 DashScope 聊天模型
 */
@Getter
@AllArgsConstructor
public enum ChatModelEnum {

    /**
     * 通义千问-Max（旗舰模型，效果最强）
     */
    QWEN_MAX("qwen-max", "通义千问-Max", "旗舰模型，适用于复杂任务"),

    /**
     * 通义千问-Plus（性价比高）
     */
    QWEN_PLUS("qwen-plus", "通义千问-Plus", "高性价比模型，适用于大多数场景"),

    /**
     * 通义千问-Turbo（速度快）
     */
    QWEN_TURBO("qwen-turbo", "通义千问-Turbo", "高速响应模型，适用于简单对话"),

    /**
     * 通义千问-Long（长文本）
     */
    QWEN_LONG("qwen-long", "通义千问-Long", "长文本模型，支持30k+上下文"),

    /**
     * 通义千问-VL-Max（多模态）
     */
    QWEN_VL_MAX("qvq-max", "通义千问-VL-Max", "多模态模型，支持图文对话");

    /**
     * 模型代码
     */
    private final String code;

    /**
     * 模型名称
     */
    private final String name;

    /**
     * 模型描述
     */
    private final String description;

    /**
     * 根据代码获取枚举
     *
     * @param code 模型代码
     * @return 枚举实例
     */
    public static ChatModelEnum fromCode(String code) {
        if (code == null || code.isEmpty()) {
            return QWEN_MAX; // 默认使用 Max 模型
        }
        for (ChatModelEnum modelEnum : values()) {
            if (modelEnum.getCode().equals(code)) {
                return modelEnum;
            }
        }
        return QWEN_MAX; // 未知模型默认使用 Max
    }
}
