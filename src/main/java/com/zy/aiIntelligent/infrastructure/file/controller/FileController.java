package com.zy.aiIntelligent.infrastructure.file.controller;

import com.zy.aiIntelligent.domain.auth.service.TokenService;
import com.zy.aiIntelligent.domain.asset.entities.Asset;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import com.zy.aiIntelligent.domain.asset.services.AssetService;
import com.zy.aiIntelligent.infrastructure.file.FileStorageService;
import com.zy.aiIntelligent.infrastructure.file.vo.UploadResult;
import com.zy.aiIntelligent.shared.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 文件上传下载控制器
 *
 * @author AI Assistant
 * @since 2026-03-04
 */
@Slf4j
@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;
    private final AssetService assetService;
    private final TokenService tokenService;

    /**
     * 上传图片
     *
     * @param file 文件
     * @return 上传结果
     */
    @PostMapping("/upload/image")
    public Result<UploadResult> uploadImage(@RequestParam("file") MultipartFile file) {
        return uploadFile(file, "images", AssetType.IMAGE);
    }

    /**
     * 上传视频
     *
     * @param file 文件
     * @return 上传结果
     */
    @PostMapping("/upload/video")
    public Result<UploadResult> uploadVideo(@RequestParam("file") MultipartFile file) {
        return uploadFile(file, "videos", AssetType.VIDEO);
    }

    /**
     * 上传音频（已废弃，不再支持音频类型资产）
     *
     * @param file 文件
     * @return 上传结果
     */
    @PostMapping("/upload/audio")
    public Result<UploadResult> uploadAudio(@RequestParam("file") MultipartFile file) {
        return Result.error("音频上传功能已下线");
    }

    /**
     * 上传文档（已废弃，不再支持文本类型资产）
     *
     * @param file 文件
     * @return 上传结果
     */
    @PostMapping("/upload/document")
    public Result<UploadResult> uploadDocument(@RequestParam("file") MultipartFile file) {
        return Result.error("文档上传功能已下线");
    }

    /**
     * 通用文件上传
     *
     * @param file       文件
     * @param category   分类
     * @param assetType  资产类型
     * @return 上传结果
     */
    private Result<UploadResult> uploadFile(MultipartFile file, String category, AssetType assetType) {
        try {
            Long userId = tokenService.getUserId();

            // 上传文件
            String fileUrl = fileStorageService.upload(file, category, userId);

            // 保存到资产表
            Asset asset = Asset.builder()
                    .userId(userId)
                    .type(assetType.getCode())
                    .title(file.getOriginalFilename())
                    .url(fileUrl)
                    .build();
            assetService.save(asset);

            UploadResult result = UploadResult.builder()
                    .url(fileUrl)
                    .filename(fileStorageService.getFileName(fileUrl))
                    .originalFilename(file.getOriginalFilename())
                    .fileSize(file.getSize())
                    .contentType(file.getContentType())
                    .assetId(asset.getId())
                    .build();

            log.info("文件上传成功，userId: {}, category: {}, url: {}", userId, category, fileUrl);
            return Result.success(result);

        } catch (IllegalArgumentException e) {
            log.warn("文件上传失败，参数错误: {}", e.getMessage());
            return Result.error(e.getMessage());
        } catch (IOException e) {
            log.error("文件上传失败，IO异常", e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 下载文件
     *
     *
     * @return 文件内容
     */
    @GetMapping("/download/**")
    public ResponseEntity<byte[]> downloadFile(
            HttpServletRequest request) {
        try {
            // 获取请求路径中的文件路径
            String requestURI = request.getRequestURI();
            String filePath = requestURI.substring("/api/file/download/".length());

            // 获取物理路径
            String physicalPath = fileStorageService.getPhysicalPath("/api/file/" + filePath);
            Path path = Paths.get(physicalPath);

            if (!Files.exists(path)) {
                return ResponseEntity.notFound().build();
            }

            // 读取文件
            byte[] fileContent = Files.readAllBytes(path);

            // 获取文件名
            String filename = path.getFileName().toString();

            // 获取Content-Type
            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(fileContent);

        } catch (IOException e) {
            log.error("文件下载失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 获取文件信息
     *
     * @param fileUrl 文件URL
     * @return 文件信息
     */
    @GetMapping("/info")
    public Result<FileInfo> getFileInfo(@RequestParam String fileUrl) {
        try {
            String physicalPath = fileStorageService.getPhysicalPath(fileUrl);
            Path path = Paths.get(physicalPath);

            if (!Files.exists(path)) {
                return Result.error("文件不存在");
            }

            FileInfo fileInfo = new FileInfo();
            fileInfo.setFilename(path.getFileName().toString());
            fileInfo.setFileSize(Files.size(path));
            fileInfo.setExists(true);
            fileInfo.setContentType(Files.probeContentType(path));

            return Result.success(fileInfo);
        } catch (IOException e) {
            log.error("获取文件信息失败", e);
            return Result.error("获取文件信息失败");
        }
    }

    /**
     * 删除文件
     *
     * @param fileUrl 文件URL
     * @return 成功响应
     */
    @DeleteMapping
    public Result<Void> deleteFile(@RequestParam String fileUrl) {
        Long userId = tokenService.getUserId();

        // 检查文件是否属于当前用户
        Asset asset = assetService.getByUrl(fileUrl);
        if (asset != null && !asset.getUserId().equals(userId)) {
            return Result.error("无权删除该文件");
        }

        boolean deleted = fileStorageService.delete(fileUrl);
        if (deleted) {
            // 同时删除资产记录
            if (asset != null) {
                assetService.deleteAsset(asset.getId(), userId);
            }
            return Result.success();
        }
        return Result.error("文件不存在或删除失败");
    }

    /**
     * 访问文件（通用端点，用于头像等静态资源访问）
     *
     * @param request HttpServletRequest
     * @return 文件内容
     */
    @GetMapping("/**")
    public ResponseEntity<byte[]> getFile(HttpServletRequest request) {

        try {
            // 获取请求路径中的文件路径
            String requestURI = request.getRequestURI();
            // 去掉 /api/file/ 前缀
            String filePath = requestURI.substring("/api/file/".length());

            // 获取物理路径
            String physicalPath = fileStorageService.getPhysicalPath("/api/file/" + filePath);
            Path path = Paths.get(physicalPath);

            if (!Files.exists(path)) {
                log.warn("文件不存在: {}", physicalPath);
                return ResponseEntity.notFound().build();
            }

            // 读取文件
            byte[] fileContent = Files.readAllBytes(path);

            // 获取Content-Type
            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                // 根据文件扩展名设置默认Content-Type
                String fileName = path.getFileName().toString();
                if (fileName.endsWith(".png")) {
                    contentType = "image/png";
                } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else if (fileName.endsWith(".gif")) {
                    contentType = "image/gif";
                } else if (fileName.endsWith(".webp")) {
                    contentType = "image/webp";
                } else if (fileName.endsWith(".svg")) {
                    contentType = "image/svg+xml";
                } else if (fileName.endsWith(".mp4")) {
                    contentType = "video/mp4";
                } else if (fileName.endsWith(".webm")) {
                    contentType = "video/webm";
                } else {
                    contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
                }
            }

            // 缓存控制：图片缓存1天，视频缓存7天，其他文件不缓存
            if (contentType.startsWith("image/")) {
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                        .body(fileContent);
            }

            if (contentType.startsWith("video/")) {
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CACHE_CONTROL, "public, max-age=604800")
                        // 添加视频播放相关响应头
                        .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                        .body(fileContent);
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(fileContent);

        } catch (IOException e) {
            log.error("文件访问失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 文件信息
     */
    @lombok.Data
    public static class FileInfo {
        private String filename;
        private Long fileSize;
        private Boolean exists;
        private String contentType;
    }
}
