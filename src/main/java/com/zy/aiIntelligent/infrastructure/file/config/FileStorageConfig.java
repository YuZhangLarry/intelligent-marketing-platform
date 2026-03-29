package com.zy.aiIntelligent.infrastructure.file.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 文件存储配置
 *
 * @author AI Assistant
 * @since 2026-03-04
 */
@Configuration
@EnableConfigurationProperties(FileProperties.class)
public class FileStorageConfig implements WebMvcConfigurer {

    private final FileProperties fileProperties;

    public FileStorageConfig(FileProperties fileProperties) {
        this.fileProperties = fileProperties;
    }

    /**
     * 配置静态资源映射，使上传的文件可以通过HTTP访问
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射 /api/file/** 到本地文件系统路径
        String resourceLocation = "file:" + fileProperties.getBasePath() + "/";
        registry.addResourceHandler(fileProperties.getUrlPrefix() + "/**")
                .addResourceLocations(resourceLocation);
    }
}
