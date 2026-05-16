package com.zy.aiIntelligent.infrastructure.file.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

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
        // 获取上传目录的绝对路径
        Path uploadPath = Paths.get(fileProperties.getBasePath()).toAbsolutePath().normalize();

        // 修复Windows路径问题：将反斜杠转换为正斜杠，并确保URL格式正确

        String resourceLocation = "file:/" + uploadPath.toString().replace("\\", "/") + "/";

        registry.addResourceHandler(fileProperties.getUrlPrefix() + "/**")
                .addResourceLocations(resourceLocation);

        System.out.println("文件静态资源映射: " + fileProperties.getUrlPrefix() + "/** -> " + resourceLocation);
        System.out.println("上传目录绝对路径: " + uploadPath);
    }
}
