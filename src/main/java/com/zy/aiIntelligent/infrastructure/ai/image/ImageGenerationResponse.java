package com.zy.aiIntelligent.infrastructure.ai.image;

import lombok.Data;

import java.util.List;

/**
 * 文生图响应结果
 *
 * @author: Larry
 * @Date: 2026/03/04
 */
@Data
public class ImageGenerationResponse {

    /**
     * 响应状态码
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 请求ID
     */
    private String requestId;

    /**
     * 生成的图片列表
     */
    private List<ImageData> data;

    /**
     * 使用量信息
     */
    private Usage usage;

    @Data
    public static class ImageData {
        /**
         * 图片URL
         */
        private String url;

        /**
         * 图片Base64编码（可选）
         */
        private String b64Image;

        /**
         * 图片索引
         */
        private Integer index;

        /**
         * AI优化后的提示词
         */
        private String revisedPrompt;

        /**
         * 图片宽度
         */
        private Integer width;

        /**
         * 图片高度
         */
        private Integer height;
    }

    @Data
    public static class Usage {
        /**
         * 提示词token数
         */
        private Integer promptTokens;

        /**
         * 总token数
         */
        private Integer totalTokens;
    }
}
