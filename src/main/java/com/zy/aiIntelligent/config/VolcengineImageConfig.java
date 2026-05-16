package com.zy.aiIntelligent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 火山引擎文生图配置
 *
 * @author: Larry
 * @Date: 2026/03/04
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "volcengine.visual")
public class VolcengineImageConfig {

    /**
     * API Key（火山方舟使用）
     * 格式：ark-xxxxx 或其他API Key格式
     */
    private String apiKey;

    /**
     * 访问密钥（旧版API使用）
     */
    private String accessKey;

    /**
     * 秘密密钥（旧版API使用）
     */
    private String secretKey;

    /**
     * 服务端点
     */
    private String endpoint = "ark.cn-beijing.volces.com";

    /**
     * 文生图模型
     */
    private String model = "doubao-seedream-4-0-250828";

    /**
     * 区域
     */
    private String region = "cn-beijing";

    /**
     * 获取有效的API Key
     * 优先使用 apiKey，如果为空则回退到 accessKey
     */
    public String getEffectiveApiKey() {
        if (apiKey != null && !apiKey.isEmpty()) {
            return apiKey;
        }
        // 如果没有配置 apiKey，使用 accessKey 作为回退
        // 注意：这需要确保 accessKey 实际上是有效的 API Key 格式
        return accessKey;
    }
}
