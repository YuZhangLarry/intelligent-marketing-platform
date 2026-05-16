package com.zy.aiIntelligent.infrastructure.file;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 本地文件存储服务实现
 *
 * @author AI Assistant
 * @since 2026-03-04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LocalFileStorageService implements FileStorageService {

    /**
     * 文件上传根路径
     */
    @Value("${file.upload.base-path:uploads}")
    private String basePath;

    /**
     * 文件访问URL前缀
     */
    @Value("${file.upload.url-prefix:/api/file}")
    private String urlPrefix;

    /**
     * 允许上传的图片格式
     */
    private static final List<String> IMAGE_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"
    );

    /**
     * 允许上传的视频格式
     */
    private static final List<String> VIDEO_EXTENSIONS = Arrays.asList(
            ".mp4", ".avi", ".mov", ".wmv", ".flv", ".mkv"
    );

    /**
     * 允许上传的音频格式
     */
    private static final List<String> AUDIO_EXTENSIONS = Arrays.asList(
            ".mp3", ".wav", ".flac", ".aac", ".ogg", ".m4a"
    );

    /**
     * 允许上传的文档格式
     */
    private static final List<String> DOCUMENT_EXTENSIONS = Arrays.asList(
            ".txt", ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx"
    );

    @Override
    public String upload(MultipartFile file, String category) throws IOException {
        return upload(file, category, null);
    }

    @Override
    public String upload(MultipartFile file, String category, Long userId) throws IOException {
        // 验证文件
        validateFile(file, category);

        // 生成文件名
        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);
        String newFileName = generateFileName(extension);

        // 构建存储路径: basePath/category/yyyyMM/fileName 或 basePath/category/userId/yyyyMM/fileName
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        Path targetPath;
        if (userId != null) {
            targetPath = Paths.get(basePath, category, String.valueOf(userId), datePath);
        } else {
            targetPath = Paths.get(basePath, category, datePath);
        }

        // 确保目录存在
        Files.createDirectories(targetPath);

        // 保存文件
        Path filePath = targetPath.resolve(newFileName);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }

        // 构建访问URL: /api/file/category/fileName 或 /api/file/category/userId/yyyyMM/fileName
        String relativePath = userId != null
                ? String.format("%s/%s/%s/%s", category, userId, datePath, newFileName)
                : String.format("%s/%s/%s", category, datePath, newFileName);

        String fileUrl = urlPrefix + "/" + relativePath;

        log.info("文件上传成功，原始文件名: {}, 存储路径: {}, 访问URL: {}",
                originalFilename, filePath, fileUrl);

        return fileUrl;
    }

    @Override
    public boolean delete(String fileUrl) {
        try {
            String physicalPath = getPhysicalPath(fileUrl);
            Path path = Paths.get(physicalPath);
            if (Files.exists(path)) {
                Files.delete(path);
                log.info("文件删除成功: {}", fileUrl);
                return true;
            }
            log.warn("文件不存在，无需删除: {}", fileUrl);
            return false;
        } catch (IOException e) {
            log.error("删除文件失败: {}", fileUrl, e);
            return false;
        }
    }

    @Override
    public boolean exists(String fileUrl) {
        String physicalPath = getPhysicalPath(fileUrl);
        return Files.exists(Paths.get(physicalPath));
    }

    @Override
    public String getPhysicalPath(String fileUrl) {
        // 从URL中提取相对路径
        String relativePath = fileUrl.replaceFirst(urlPrefix + "/", "");
        return Paths.get(basePath, relativePath).toString();
    }

    @Override
    public String getFileName(String fileUrl) {
        String[] parts = fileUrl.split("/");
        return parts[parts.length - 1];
    }

    /**
     * 验证文件
     *
     * @param file     文件
     * @param category 分类
     */
    private void validateFile(MultipartFile file, String category) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        String extension = getExtension(originalFilename).toLowerCase();

        // 根据分类验证文件类型
        List<String> allowedExtensions;
        switch (category.toLowerCase()) {
            case "images":
            case "image":
            case "avatar":
                allowedExtensions = IMAGE_EXTENSIONS;
                break;
            case "videos":
            case "video":
                allowedExtensions = VIDEO_EXTENSIONS;
                break;
            case "audios":
            case "audio":
                allowedExtensions = AUDIO_EXTENSIONS;
                break;
            case "documents":
            case "document":
                allowedExtensions = DOCUMENT_EXTENSIONS;
                break;
            default:
                allowedExtensions = DOCUMENT_EXTENSIONS;
        }

        if (!allowedExtensions.contains(extension)) {
            throw new IllegalArgumentException(
                    String.format("不支持的文件格式: %s，支持的格式: %s", extension, allowedExtensions)
            );
        }
    }

    /**
     * 获取文件扩展名
     *
     * @param filename 文件名
     * @return 扩展名（包含点号）
     */
    private String getExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }

    /**
     * 生成唯一文件名
     *
     * @param extension 文件扩展名
     * @return 唯一文件名
     */
    private String generateFileName(String extension) {
        return UUID.randomUUID().toString().replace("-", "") + extension;
    }
}
