package com.zy.aiIntelligent.shared.entities;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * 基础实体类
 * 统一所有实体表的审计字段
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@Data
@SuperBuilder
@NoArgsConstructor
public abstract class BaseEntity {

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

}
