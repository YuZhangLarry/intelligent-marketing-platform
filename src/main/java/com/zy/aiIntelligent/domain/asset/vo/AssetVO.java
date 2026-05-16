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
     * 资产类型：1-文本，2-图片，3-视频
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
     * 时长（视频，秒）
     */
    private Integer duration;

    /**
     * 宽度（图片/视频）
     */
    private Integer width;

    /**
     * 高度（图片/视频）
     */
    private Integer height;

    /**
     * 使用的模型
     */
    private String model;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
