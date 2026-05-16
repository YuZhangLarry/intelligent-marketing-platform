package com.zy.aiIntelligent.domain.user.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.shared.entities.BaseEntity;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * API密钥实体
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("api_key")
public class ApiKey extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 密钥名称
     */
    private String name;

    /**
     * 密钥（加密存储）
     */
    @TableField("access_key")
    private String accessKey;

    /**
     * 密钥后缀（用于显示）
     */
    @TableField("key_suffix")
    private String keySuffix;

    /**
     * 权限范围
     */
    private String scopes;

    /**
     * 过期时间（null表示永不过期）
     */
    @TableField("expires_at")
    private LocalDateTime expiresAt;

    /**
     * 最后使用时间
     */
    @TableField("last_used_at")
    private LocalDateTime lastUsedAt;

    /**
     * 使用次数
     */
    @TableField("usage_count")
    private Integer usageCount;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 覆盖父类deleted字段，使@SuperBuilder正确处理默认值
     */
    @Builder.Default
    @TableLogic
    private Boolean deleted = false;
}
