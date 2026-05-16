package com.zy.aiIntelligent.domain.config.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.shared.entities.BaseEntity;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 系统配置实体
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("system_config")
public class SystemConfig extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 配置键
     */
    @TableField("config_key")
    private String configKey;

    /**
     * 配置值
     */
    @TableField("config_value")
    private String configValue;

    /**
     * 配置类型：STRING、INTEGER、DECIMAL、BOOLEAN、JSON
     */
    @TableField("config_type")
    private String configType;

    /**
     * 配置分组：POINTS、RECHARGE、SYSTEM、AI、LEVEL、CONTENT等
     */
    @TableField("config_group")
    private String configGroup;

    /**
     * 配置名称
     */
    @TableField("config_name")
    private String configName;

    /**
     * 配置描述
     */
    @TableField("config_desc")
    private String configDesc;

    /**
     * 是否公开（前端可获取）
     */
    @TableField("is_public")
    private Boolean isPublic;

    /**
     * 排序序号
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 覆盖父类deleted字段，使@SuperBuilder正确处理默认值
     */
    @Builder.Default
    @TableLogic
    private Boolean deleted = false;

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
