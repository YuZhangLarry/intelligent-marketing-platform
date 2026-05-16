package com.zy.aiIntelligent.infrastructure.file;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zy.aiIntelligent.infrastructure.file.entities.FileInfo;
import com.zy.aiIntelligent.infrastructure.file.mapper.FileInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;

/**
 * 文件管理服务
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileManageService {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private FileInfoMapper fileInfoMapper;

    /**
     * 上传文件（支持MD5去重）
     *
     * @param file        文件
     * @param category    分类
     * @param userId      用户ID
     * @return 文件信息
     * @throws IOException IO异常
     */
    @Transactional(rollbackFor = Exception.class)
    public FileInfo uploadWithDeduplication(MultipartFile file, String category, Long userId) throws IOException {
        // 计算文件MD5
        String md5 = calculateMD5(file);
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        long fileSize = file.getSize();

        log.info("文件上传信息：文件名={}, 大小={}, MD5={}", originalFilename, fileSize, md5);

        // 检查是否已存在相同MD5的文件
        FileInfo existingFile = fileInfoMapper.selectOne(new LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getFileMd5, md5)
                .eq(FileInfo::getFileCategory, category)
                .eq(FileInfo::getStatus, 1));

        if (existingFile != null) {
            // 文件已存在，增加引用计数
            log.info("文件已存在，直接复用：existingFileId={}, existingMd5={}", existingFile.getId(), existingFile.getFileMd5());
            fileInfoMapper.incrementReferenceCount(existingFile.getId());
            return existingFile;
        }

        // 新文件，执行上传
        String fileUrl = fileStorageService.upload(file, category, userId);
        String filePath = fileStorageService.getPhysicalPath(fileUrl);

        // 保存文件记录
        FileInfo fileInfo = FileInfo.builder()
                .fileName(originalFilename)
                .fileMd5(md5)
                .fileSize(fileSize)
                .fileType(file.getContentType())
                .fileExtension(extension)
                .filePath(filePath)
                .fileUrl(fileUrl)
                .fileCategory(category)
                .userId(userId)
                .referenceCount(1)
                .storageType("local")
                .status(1)
                .createdAt(LocalDateTime.now())
                .build();

        fileInfoMapper.insert(fileInfo);
        log.info("文件上传成功：fileId={}, fileUrl={}", fileInfo.getId(), fileUrl);

        return fileInfo;
    }

    /**
     * 计算文件的MD5值
     *
     * @param file 文件
     * @return MD5值
     * @throws IOException IO异常
     */
    private String calculateMD5(MultipartFile file) throws IOException {
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("MD5");
        } catch (Exception e) {
            throw new RuntimeException("MD5算法不可用", e);
        }

        try (InputStream is = file.getInputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }
        }

        byte[] digest = md.digest();
        return HexFormat.of().formatHex(digest).toLowerCase();
    }

    /**
     * 获取文件扩展名
     *
     * @param filename 文件名
     * @return 扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1).toLowerCase();
        }
        return "";
    }

    /**
     * 根据ID获取文件信息
     *
     * @param id 文件ID
     * @return 文件信息
     */
    public FileInfo getById(Long id) {
        return fileInfoMapper.selectById(id);
    }

    /**
     * 根据用户ID获取文件列表
     *
     * @param userId 用户ID
     * @return 文件列表
     */
    public java.util.List<FileInfo> listByUserId(Long userId) {
        return fileInfoMapper.selectList(new LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getUserId, userId)
                .eq(FileInfo::getStatus, 1)
                .orderByDesc(FileInfo::getCreatedAt));
    }

    /**
     * 获取用户的头像文件
     *
     * @param userId 用户ID
     * @return 头像文件信息
     */
    public FileInfo getUserAvatar(Long userId) {
        return fileInfoMapper.selectOne(new LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getUserId, userId)
                .eq(FileInfo::getFileCategory, "avatar")
                .eq(FileInfo::getStatus, 1)
                .orderByDesc(FileInfo::getCreatedAt)
                .last("LIMIT 1"));
    }
}
