package com.zy.aiIntelligent.domain.asset.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AI资产实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("asset")
public class Asset {

    /**
     * 资产ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 资产类型：1-文本，2-图片，3-视频
     */
    private Integer type;

    /**
     * 资产标题
     */
    private String title;

    /**
     * 资产URL
     */
    private String url;

    /**
     * 宽度（图片/视频）
     */
    private Integer width;

    /**
     * 高度（图片/视频）
     */
    private Integer height;

    /**
     * 使用的AI模型
     */
    private String model;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 获取资产类型枚举
     */
    public AssetType getTypeEnum() {
        return AssetType.fromCode(this.type);
    }
}
