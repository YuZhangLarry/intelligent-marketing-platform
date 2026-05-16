package com.zy.aiIntelligent.infrastructure.ai.image;

import lombok.Data;

/**
 * 文生图/图生图请求参数
 * 支持火山引擎 Seedream 4.0 模型
 *
 * @author: Larry
 * @Date: 2026/03/04
 */
@Data
public class ImageGenerationRequest {

    /**
     * 提示词
     */
    private String prompt;

    /**
     * 负面提示词（可选）
     */
    private String negativePrompt;

    /**
     * 图片宽度，默认1024，范围128-1536
     */
    private Integer width = 1024;

    /**
     * 图片高度，默认1024，范围128-1536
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
     * 提示词权重，默认7.0，范围1.0-20.0
     */
    private Double promptWeight = 7.0;

    /**
     * 图片风格
     * 可选值: 3d, anime, cinematic, comic, concept_art, gouache,
     *          ink_wash, oil_painting, pencil_sketch, pixel_art,
     *          pop_art, realism, watercolor
     */
    private String style;

    /**
     * 图片比例，可选值: 1:1, 3:4, 4:3, 16:9, 9:16, 21:9
     */
    private String aspectRatio = "1:1";

    /**
     * 生成模式
     * text: 文生图
     * image: 图生图
     * image_merge: 多图融合
     */
    private String mode = "text";

    /**
     * 参考图片Base64编码（图生图使用）
     */
    private String binary;

    /**
     * 参考图片URL（可选，用于多图融合）
     */
    private String imageUrl;

    /**
     * 图片重绘强度，范围0.1-1.0，图生图时使用
     */
    private Double strength = 0.7;

    /**
     * 营销风格增强提示词
     */
    private String marketingStyle;

    /**
     * 模型版本
     * 默认: doubao-seedream-4-0-250828
     */
    private String model = "doubao-seedream-4-0-250828";

    /**
     * 返回格式
     * url: 返回图片URL
     * b64_json: 返回base64编码
     */
    private String responseFormat = "url";
}
