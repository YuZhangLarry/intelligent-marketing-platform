package com.zy.aiIntelligent.infrastructure.video;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 视频处理服务测试
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@Slf4j
@SpringBootTest
public class VideoProcessingServiceTest {

    @Autowired
    private VideoProcessingService videoProcessingService;

    @Value("${file.upload.base-path:uploads}")
    private String basePath;

    /**
     * 测试从本地视频提取封面
     */
    @Test
    public void testExtractFirstFrame() {
        // 使用一个测试视频路径（需要存在）
        String testVideoPath = "D:/毕业设计/uploads/cgt-20260330020855-2vrzc.mp4";
        Long userId = 1L;

        // 检查测试视频是否存在
        if (!Paths.get(testVideoPath).toFile().exists()) {
            log.warn("测试视频文件不存在: {}, 跳过测试", testVideoPath);
            log.info("请将测试视频放在 {} 位置，或修改 testVideoPath 变量", testVideoPath);
            return;
        }

        log.info("开始测试封面提取，视频路径: {}", testVideoPath);

        String thumbnailUrl = videoProcessingService.extractFirstFrameAsThumbnail(testVideoPath, userId);

        if (thumbnailUrl != null) {
            log.info("封面提取成功！URL: {}", thumbnailUrl);
        } else {
            log.error("封面提取失败");
        }
    }

    /**
     * 测试获取视频时长
     */
    @Test
    public void testGetVideoDuration() {
        String testVideoPath = "D:/test.mp4";

        if (!Paths.get(testVideoPath).toFile().exists()) {
            log.warn("测试视频文件不存在: {}, 跳过测试", testVideoPath);
            return;
        }

        double duration = videoProcessingService.getVideoDuration(testVideoPath);
        log.info("视频时长: {} 秒", duration);
    }

    /**
     * 测试获取视频分辨率
     */
    @Test
    public void testGetVideoResolution() {
        String testVideoPath = "D:/test.mp4";

        if (!Paths.get(testVideoPath).toFile().exists()) {
            log.warn("测试视频文件不存在: {}, 跳过测试", testVideoPath);
            return;
        }

        int[] resolution = videoProcessingService.getVideoResolution(testVideoPath);
        if (resolution != null) {
            log.info("视频分辨率: {}x{}", resolution[0], resolution[1]);
        } else {
            log.error("获取分辨率失败");
        }
    }
}
