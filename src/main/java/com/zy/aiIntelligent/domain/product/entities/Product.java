package com.zy.aiIntelligent.domain.product.entities;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体
 *
 * @author AI Assistant
 * @since 2026-05-05
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("product")
public class Product {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 商品名称 */
    @TableField("name")
    private String name;

    /** 商品描述 */
    @TableField("description")
    private String description;

    /** 价格 */
    @TableField("price")
    private BigDecimal price;

    /** 获得积分数 */
    @TableField("points")
    private Integer points;

    /** 赠送积分数 */
    @TableField("bonus")
    private Integer bonus;

    /** 销量 */
    @TableField("sales")
    @Builder.Default
    private Integer sales = 0;

    /** 图片URL */
    @TableField("image_url")
    private String imageUrl;

    /** 排序号 */
    @TableField("sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    /** 状态：1-上架，0-下架 */
    @TableField("status")
    @Builder.Default
    private Integer status = 1;

    /** 是否删除 */
    @Builder.Default
    @TableLogic
    private Boolean deleted = false;

    /** 创建时间 */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
