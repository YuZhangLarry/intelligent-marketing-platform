package com.zy.aiIntelligent.domain.asset.entities;

import com.zy.aiIntelligent.domain.asset.enums.AssetStatus;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AI资产实体
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Asset {

    /**
     * 资产ID
     */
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
     * 资产URL（图片、视频、音频的存储地址）
     */
    private String url;

    /**
     * 缩略图URL
     */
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
     * 生成参数（JSON格式存储）
     */
    private String generateParams;

    /**
     * 使用的模型
     */
    private String model;

    /**
     * Token消耗量
     */
    private Integer tokensUsed;

    /**
     * 状态：0-生成中，1-已完成，2-失败，-1-已删除
     */
    private Integer status;

    /**
     * 错误信息（生成失败时记录）
     */
    private String errorMessage;

    /**
     * 任务ID（用于异步生成）
     */
    private String taskId;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    @Builder.Default
    private Boolean deleted = false;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 删除时间
     */
    private LocalDateTime deletedAt;

    /**
     * 获取资产类型枚举
     */
    public AssetType getTypeEnum() {
        return AssetType.fromCode(this.type);
    }

    /**
     * 获取资产状态枚举
     */
    public AssetStatus getStatusEnum() {
        return AssetStatus.fromCode(this.status);
    }
}
