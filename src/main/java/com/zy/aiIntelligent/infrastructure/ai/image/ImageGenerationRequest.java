package com.zy.aiIntelligent.infrastructure.ai.image;

import lombok.Data;

/**
 * 文生图请求参数
 *
 * @author: Larry
 * @Date: 2026/03/04
 */
@Data
public
class ImageGenerationRequest {


    /**
     * 提示词
     */
    private String prompt;

    /**
     * 负面提示词（可选）
     */
    private String negativePrompt;

    /**
     * 图片宽度，默认1024
     */
    private Integer width = 1024;

    /**
     * 图片高度，默认1024
     */
    private Integer height = 1024;

    /**
     * 生成图片数量，默认1，最多4
     */
    private Integer count = 1;

    /**
     * 随机种子，用于控制生成的随机性
     */
    private Integer seed;

    /**
     * 提示词权重，默认7.0
     */
    private Double promptWeight = 7.0;

    /**
     * 图片风格，可选值: 3d_render, anime, comic, cinematic 等
     */
    private String style;

    /**
     * 图片比例，可选值: 1:1, 3:4, 4:3, 16:9, 9:16
     */
    private String aspectRatio;
}
