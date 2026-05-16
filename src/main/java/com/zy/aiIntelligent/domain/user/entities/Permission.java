package com.zy.aiIntelligent.domain.user.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.domain.user.enums.PermissionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 权限实体
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("permission")
public class Permission {

    /**
     * 权限ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 父权限ID，0表示根节点
     */
    @TableField("parent_id")
    @Builder.Default
    private Long parentId = 0L;

    /**
     * 权限编码
     */
    @TableField("permission_code")
    private String permissionCode;

    /**
     * 权限名称
     */
    @TableField("permission_name")
    private String permissionName;

    /**
     * 权限类型：1-菜单，2-按钮，3-接口，4-数据
     */
    @TableField("permission_type")
    private Integer permissionType;

    /**
     * 权限路径（接口路径或菜单路径）
     */
    private String path;

    /**
     * 权限标识（用于权限校验）
     */
    private String perms;

    /**
     * 图标
     */
    private String icon;

    /**
     * 排序号
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    @Builder.Default
    @TableLogic
    private Boolean deleted = false;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * 删除时间
     */
    @TableField("deleted_at")
    private LocalDateTime deletedAt;
}
