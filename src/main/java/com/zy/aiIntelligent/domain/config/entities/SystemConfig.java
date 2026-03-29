package com.zy.aiIntelligent.domain.config.entities;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 系统配置实体
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("system_config")
public class SystemConfig {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 配置键
     */
    private String configKey;

    /**
     * 配置值
     */
    private String configValue;

    /**
     * 配置类型：STRING、INTEGER、DECIMAL、BOOLEAN、JSON
     */
    private String configType;

    /**
     * 配置分组：POINTS、RECHARGE、SYSTEM、AI、LEVEL、CONTENT等
     */
    private String configGroup;

    /**
     * 配置名称
     */
    private String configName;

    /**
     * 配置描述
     */
    private String configDesc;

    /**
     * 是否公开（前端可获取）
     */
    private Boolean isPublic;

    /**
     * 排序序号
     */
    private Integer sortOrder;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 逻辑删除标识
     */
    @TableField(select = false)
    private Boolean deleted;

    /**
     * 配置类型枚举
     */
    public enum ConfigType {
        STRING, INTEGER, DECIMAL, BOOLEAN, JSON
    }

    /**
     * 配置分组枚举
     */
    public enum ConfigGroup {
        POINTS,      // 积分配置
        RECHARGE,    // 充值配置
        AI,          // AI功能配置
        SYSTEM,      // 系统配置
        LEVEL,       // 等级配置
        CONTENT      // 内容配置
    }

    /**
     * 获取字符串值
     */
    public String asString() {
        return configValue;
    }

    /**
     * 获取整数值
     */
    public Integer asInteger() {
        if (configValue == null || configValue.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(configValue);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 获取长整型值
     */
    public Long asLong() {
        if (configValue == null || configValue.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(configValue);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 获取BigDecimal值
     */
    public BigDecimal asDecimal() {
        if (configValue == null || configValue.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(configValue);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 获取布尔值
     */
    public Boolean asBoolean() {
        if (configValue == null || configValue.isEmpty()) {
            return null;
        }
        return Boolean.parseBoolean(configValue) || "1".equals(configValue);
    }
}
