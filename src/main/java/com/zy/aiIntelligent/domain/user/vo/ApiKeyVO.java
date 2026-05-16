package com.zy.aiIntelligent.domain.user.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * API密钥VO
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiKeyVO {

    /**
     * 密钥ID
     */
    private Long id;

    /**
     * 密钥名称
     */
    private String name;

    /**
     * 密钥后缀（用于显示）
     */
    private String keySuffix;

    /**
     * 完整密钥（仅在创建时返回）
     */
    private String accessKey;

    /**
     * 权限范围
     */
    private String scopes;

    /**
     * 过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expiresAt;

    /**
     * 最后使用时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastUsedAt;

    /**
     * 使用次数
     */
    private Integer usageCount;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
