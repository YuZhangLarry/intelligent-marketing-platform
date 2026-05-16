package com.zy.aiIntelligent.infrastructure.file;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件存储服务接口
 *
 * @author AI Assistant
 * @since 2026-03-04
 */
public interface FileStorageService {

    /**
     * 上传文件
     *
     * @param file     文件
     * @param category 分类目录（如：images, videos, audios, documents）
     * @return 文件访问路径
     * @throws IOException IO异常
     */
    String upload(MultipartFile file, String category) throws IOException;

    /**
     * 上传文件到指定用户目录
     *
     * @param file     文件
     * @param category 分类目录
     * @param userId   用户ID
     * @return 文件访问路径
     * @throws IOException IO异常
     */
    String upload(MultipartFile file, String category, Long userId) throws IOException;

    /**
     * 删除文件
     *
     * @param fileUrl 文件访问路径
     * @return 是否删除成功
     */
    boolean delete(String fileUrl);

    /**
     * 判断文件是否存在
     *
     * @param fileUrl 文件访问路径
     * @return 是否存在
     */
    boolean exists(String fileUrl);

    /**
     * 获取文件的物理路径
     *
     * @param fileUrl 文件访问路径
     * @return 物理路径
     */
    String getPhysicalPath(String fileUrl);

    /**
     * 从访问URL中提取文件名
     *
     * @param fileUrl 文件访问路径
     * @return 文件名
     */
    String getFileName(String fileUrl);
}
