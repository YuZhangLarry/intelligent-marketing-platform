package com.zy.aiIntelligent.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Web搜索配置类
 * 负责配置网络搜索相关的 Bean
 *
 * @author: Larry
 * @Date: 2026/02/18
 * @Description: 配置 RestTemplate 用于网络搜索
 */
@Configuration
public class WebSearchConfig {

    /**
     * 创建 RestTemplate Bean
     * 用于调用 Metaso 搜索 API
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
