package com.zy.aiIntelligent.domain.asset.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import com.zy.aiIntelligent.shared.entities.BaseEntity;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * AI资产实体
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("asset")
public class Asset extends BaseEntity {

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
     * 资产类型：1-文本，2-图片，3-视频，4-音频
     */
    private Integer type;

    /**
     * 资产标题
     */
    private String title;

    /**
     * 资产内容/描述
     */
    private String content;

    /**
     * 关联文件ID（sys_file.id）
     */
    private Long fileId;

    /**
     * 资产URL
     */
    private String url;

    /**
     * 缩略图URL
     */
    @TableField("thumbnail_url")
    private String thumbnailUrl;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 宽度（图片/视频）
     */
    private Integer width;

    /**
     * 高度（图片/视频）
     */
    private Integer height;

    /**
     * 时长（视频/音频，秒）
     */
    private Integer duration;

    /**
     * 生成参数（JSON格式）
     */
    @TableField("generate_params")
    private String generateParams;

    /**
     * 使用的AI模型
     */
    private String model;

    /**
     * Token消耗量
     */
    @TableField("tokens_used")
    private Integer tokensUsed;

    /**
     * 状态：0-生成中，1-已完成，2-失败，-1-已删除
     */
    private Integer status;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 任务ID
     */
    @TableField("task_id")
    private String taskId;

    /**
     * 覆盖父类deleted字段，使@SuperBuilder正确处理默认值
     */
    @Builder.Default
    @TableLogic
    private Boolean deleted = false;

    /**
     * 获取资产类型枚举
     */
    public AssetType getTypeEnum() {
        return AssetType.fromCode(this.type);
    }

    /**
     * 设置资产类型
     */
    public void setTypeEnum(AssetType assetType) {
        if (assetType != null) {
            this.type = assetType.getCode();
        }
    }
}
