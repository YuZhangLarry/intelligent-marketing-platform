package com.zy.aiIntelligent.infrastructure.file.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 文件存储配置属性
 *
 * @author AI Assistant
 * @since 2026-03-04
 */
@Data
@Component
@ConfigurationProperties(prefix = "file.upload")
public class FileProperties {

    /**
     * 文件上传根路径（相对于项目根目录或绝对路径）
     */
    private String basePath = "uploads";

    /**
     * 文件访问URL前缀
     */
    private String urlPrefix = "/api/file";

    /**
     * 单个文件最大大小（字节）
     */
    private Long maxFileSize = 100 * 1024 * 1024L; // 100MB

    /**
     * 总上传大小限制（字节）
     */
    private Long maxRequestSize = 500 * 1024 * 1024L; // 500MB
}
