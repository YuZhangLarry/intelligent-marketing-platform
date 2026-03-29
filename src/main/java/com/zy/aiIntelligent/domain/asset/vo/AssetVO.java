package com.zy.aiIntelligent.domain.asset.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AI资产VO
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetVO {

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
     * 资产类型描述
     */
    private String typeDesc;

    /**
     * 资产标题
     */
    private String title;

    /**
     * 资产内容/描述
     */
    private String content;

    /**
     * 资产URL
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
     * 文件大小（格式化）
     */
    private String fileSizeFormatted;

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
     * 时长格式化
     */
    private String durationFormatted;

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
     * 状态描述
     */
    private String statusDesc;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
