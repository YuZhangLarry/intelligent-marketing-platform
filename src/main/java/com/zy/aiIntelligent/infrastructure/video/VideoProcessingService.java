package com.zy.aiIntelligent.infrastructure.video;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 视频处理服务
 * 使用 FFmpeg 进行视频封面抽取等操作
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoProcessingService {

    @Value("${file.upload.base-path:uploads}")
    private String basePath;

    @Value("${file.upload.url-prefix:/api/file}")
    private String urlPrefix;

    /**
     * 从本地视频文件中提取第一帧作为封面
     *
     * @param videoLocalPath 本地视频文件的物理路径
     * @param userId         用户ID
     * @return 封面图片的访问URL，失败返回null
     */
    public String extractFirstFrameAsThumbnail(String videoLocalPath, Long userId) {
        try {
            log.info("开始提取视频首帧，videoPath: {}, userId: {}", videoLocalPath, userId);

            File videoFile = new File(videoLocalPath);
            if (!videoFile.exists()) {
                log.error("视频文件不存在: {}", videoLocalPath);
                return null;
            }

            // 构建封面存储路径
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
            Path targetPath = Paths.get(basePath, "thumbnails", String.valueOf(userId), datePath);
            Files.createDirectories(targetPath);

            // 生成封面文件名
            String thumbnailFileName = UUID.randomUUID().toString().replace("-", "") + ".jpg";
            Path thumbnailPath = targetPath.resolve(thumbnailFileName);

            // 使用 FFmpeg 提取第一帧
            try (FFmpegFrameGrabber frameGrabber = new FFmpegFrameGrabber(videoFile)) {
                frameGrabber.start();

                // 跳到第一帧
                frameGrabber.setFrameNumber(0);

                // 抓取第一帧
                Frame frame = frameGrabber.grabImage();
                if (frame == null) {
                    log.error("无法从视频中提取帧: {}", videoLocalPath);
                    return null;
                }

                // 转换为 BufferedImage
                Java2DFrameConverter converter = new Java2DFrameConverter();
                BufferedImage bufferedImage = converter.convert(frame);

                if (bufferedImage == null) {
                    log.error("帧转换失败: {}", videoLocalPath);
                    return null;
                }

                // 保存为 JPG 文件
                ImageIO.write(bufferedImage, "jpg", thumbnailPath.toFile());

                log.info("封面提取成功，保存到: {}", thumbnailPath);

                // 构建访问URL
                String relativePath = String.format("thumbnails/%s/%s/%s", userId, datePath, thumbnailFileName);
                return urlPrefix + "/" + relativePath;

            } catch (Exception e) {
                log.error("提取视频封面失败", e);
                return null;
            }

        } catch (Exception e) {
            log.error("提取视频封面时发生错误", e);
            return null;
        }
    }

    /**
     * 从本地视频文件URL中提取第一帧作为封面
     *
     * @param videoUrl 本地视频文件的访问URL（如 /api/file/videos/...）
     * @param userId   用户ID
     * @return 封面图片的访问URL，失败返回null
     */
    public String extractFirstFrameFromUrl(String videoUrl, Long userId) {
        try {
            // 从URL获取物理路径
            String relativePath = videoUrl.replaceFirst(urlPrefix + "/", "");
            String physicalPath = Paths.get(basePath, relativePath).toString();

            return extractFirstFrameAsThumbnail(physicalPath, userId);

        } catch (Exception e) {
            log.error("从URL提取视频封面失败: {}", videoUrl, e);
            return null;
        }
    }

    /**
     * 获取视频文件的时长（秒）
     *
     * @param videoLocalPath 本地视频文件的物理路径
     * @return 时长（秒），失败返回-1
     */
    public double getVideoDuration(String videoLocalPath) {
        try {
            File videoFile = new File(videoLocalPath);
            if (!videoFile.exists()) {
                log.error("视频文件不存在: {}", videoLocalPath);
                return -1;
            }

            try (FFmpegFrameGrabber frameGrabber = new FFmpegFrameGrabber(videoFile)) {
                frameGrabber.start();
                double duration = frameGrabber.getLengthInTime() / 1000000.0; // 转换为秒
                log.info("视频时长: {} 秒", duration);
                return duration;
            }

        } catch (Exception e) {
            log.error("获取视频时长失败", e);
            return -1;
        }
    }

    /**
     * 获取视频文件的分辨率
     *
     * @param videoLocalPath 本地视频文件的物理路径
     * @return int数组 [宽度, 高度]，失败返回 null
     */
    public int[] getVideoResolution(String videoLocalPath) {
        try {
            File videoFile = new File(videoLocalPath);
            if (!videoFile.exists()) {
                log.error("视频文件不存在: {}", videoLocalPath);
                return null;
            }

            try (FFmpegFrameGrabber frameGrabber = new FFmpegFrameGrabber(videoFile)) {
                frameGrabber.start();
                int width = frameGrabber.getImageWidth();
                int height = frameGrabber.getImageHeight();
                log.info("视频分辨率: {}x{}", width, height);
                return new int[]{width, height};
            }

        } catch (Exception e) {
            log.error("获取视频分辨率失败", e);
            return null;
        }
    }
}
