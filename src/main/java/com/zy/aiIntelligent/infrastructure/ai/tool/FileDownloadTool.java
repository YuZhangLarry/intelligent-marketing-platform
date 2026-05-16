package com.zy.aiIntelligent.infrastructure.ai.tool;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;

/**
 * 文件下载工具
 * 接收文本内容和文件名，生成Base64编码的可下载文件数据
 * 输入格式: {"fileName": "文件名", "content": "文件内容", "format": "txt|md|json|csv|html"}
 *
 * @author AI Assistant
 * @since 2026-05-15
 */
@Slf4j
@Component
public class FileDownloadTool implements Function<String, String> {

    private final ObjectMapper objectMapper;

    private static final Map<String, String> MIME_TYPES = new LinkedHashMap<>();

    static {
        MIME_TYPES.put("txt", "text/plain;charset=UTF-8");
        MIME_TYPES.put("md", "text/markdown;charset=UTF-8");
        MIME_TYPES.put("json", "application/json;charset=UTF-8");
        MIME_TYPES.put("csv", "text/csv;charset=UTF-8");
        MIME_TYPES.put("html", "text/html;charset=UTF-8");
        MIME_TYPES.put("xml", "application/xml;charset=UTF-8");
        MIME_TYPES.put("yaml", "text/yaml;charset=UTF-8");
    }

    public FileDownloadTool(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String apply(String input) {
        if (input == null || input.trim().isEmpty()) {
            return error("请提供文件内容");
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> params = objectMapper.readValue(input, Map.class);

            String fileName = (String) params.getOrDefault("fileName", "download.txt");
            String content = (String) params.get("content");
            String format = (String) params.getOrDefault("format", detectFormat(fileName));

            if (content == null || content.isEmpty()) {
                return error("文件内容不能为空");
            }

            // 确保文件名有正确的扩展名
            if (!fileName.contains(".")) {
                fileName = fileName + "." + format;
            }

            String mimeType = MIME_TYPES.getOrDefault(format, "application/octet-stream");
            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            String base64Content = Base64.getEncoder().encodeToString(bytes);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("type", "file");
            result.put("fileName", fileName);
            result.put("format", format);
            result.put("mimeType", mimeType);
            result.put("size", bytes.length);
            result.put("sizeFormatted", formatSize(bytes.length));
            result.put("base64Content", base64Content);
            result.put("textContent", content);

            return objectMapper.writeValueAsString(result);

        } catch (JsonProcessingException e) {
            log.error("文件下载工具处理失败，输入: {}", input, e);
            return error("文件数据处理失败: " + e.getMessage());
        }
    }

    /**
     * 直接生成文件下载数据（程序化调用）
     */
    public String generateDownloadData(String content, String fileName, String format) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("content", content);
        params.put("fileName", fileName);
        params.put("format", format);
        try {
            return apply(objectMapper.writeValueAsString(params));
        } catch (JsonProcessingException e) {
            log.error("序列化下载参数失败", e);
            return error("参数序列化失败");
        }
    }

    private String detectFormat(String fileName) {
        if (fileName.endsWith(".md")) return "md";
        if (fileName.endsWith(".json")) return "json";
        if (fileName.endsWith(".csv")) return "csv";
        if (fileName.endsWith(".html")) return "html";
        if (fileName.endsWith(".xml")) return "xml";
        if (fileName.endsWith(".yaml") || fileName.endsWith(".yml")) return "yaml";
        return "txt";
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024));
    }

    private String error(String msg) {
        try {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("type", "error");
            err.put("error", msg);
            return objectMapper.writeValueAsString(err);
        } catch (JsonProcessingException e) {
            return "{\"type\":\"error\",\"error\":\"" + msg + "\"}";
        }
    }
}
