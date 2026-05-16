package com.zy.aiIntelligent.domain.ai.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.zy.aiIntelligent.domain.ai.service.PromptEnhancementService;
import com.zy.aiIntelligent.domain.ai.service.VideoService;
import com.zy.aiIntelligent.shared.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 视频生成控制器
 * 支持文生视频、图生视频
 *
 * @author: Larry
 * @Date: 2026/03/29
 */
@Slf4j
@Tag(name = "视频生成", description = "AI视频生成相关接口 - 支持文生视频、图生视频")
@RestController
@RequestMapping("/api/video")
public class VideoController {

    private final VideoService videoService;
    private final PromptEnhancementService promptEnhancementService;
    private final ObjectMapper sseObjectMapper;

    // 跟踪每个用户活跃的SSE会话，防止重复轮询
    private final ConcurrentHashMap<Long, SseEmitter> activeSseSessions = new ConcurrentHashMap<>();

    public VideoController(
            VideoService videoService,
            PromptEnhancementService promptEnhancementService,
            @Qualifier("sseObjectMapper") ObjectMapper sseObjectMapper) {
        this.videoService = videoService;
        this.promptEnhancementService = promptEnhancementService;
        this.sseObjectMapper = sseObjectMapper;
    }

    @Operation(summary = "生成视频", description = "支持文生视频和图生视频，返回任务ID")
    @PostMapping("/generate")
    public Result<VideoService.VideoGenerationResponse> generateVideo(@Valid @RequestBody VideoGenerateRequest request) {
        // 检查登录
        if (!StpUtil.isLogin()) {
            return Result.error(401, "请先登录");
        }

        // 转换请求参数
        VideoService.VideoGenerationRequest genRequest = new VideoService.VideoGenerationRequest();
        genRequest.setPrompt(request.getPrompt());
        genRequest.setMode(request.getMode());
        genRequest.setDuration(request.getDuration());
        genRequest.setAspectRatio(request.getAspectRatio());
        genRequest.setModel(request.getModel());
        genRequest.setStyle(request.getStyle());
        genRequest.setCameraMovement(request.getCameraMovement());
        genRequest.setFrameImageUrl(request.getFrameImageUrl());
        genRequest.setFrameBinary(request.getFrameBinary());
        genRequest.setMarketingStyle(request.getMarketingStyle());

        // 生成视频（异步任务）
        VideoService.VideoGenerationResponse response = videoService.generateVideo(genRequest, StpUtil.getLoginIdAsLong());

        return Result.success(response);
    }

    @Operation(summary = "查询视频生成任务", description = "根据任务ID查询视频生成状态")
    @GetMapping("/task/{taskId}")
    public Result<VideoService.VideoGenerationStatusResponse> getTaskStatus(
            @PathVariable String taskId) {
        // 检查登录
        if (!StpUtil.isLogin()) {
            return Result.error(401, "请先登录");
        }

        VideoService.VideoGenerationStatusResponse response = videoService.getTaskStatus(taskId);
        return Result.success(response);
    }

    @Operation(summary = "对话生成视频（流式）", description = "从对话生成视频，通过SSE返回进度")
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter generateFromChat(@Valid @RequestBody ChatVideoRequest request) {
        // 检查登录
        if (!StpUtil.isLogin()) {
            SseEmitter errorEmitter = new SseEmitter(5000L);
            try {
                errorEmitter.send(SseEmitter.event()
                    .data(Map.of("type", "error", "message", "请先登录"))
                    .name("message"));
                errorEmitter.complete();
            } catch (IOException e) {
                errorEmitter.completeWithError(e);
            }
            return errorEmitter;
        }

        SseEmitter emitter = new SseEmitter(300000L); // 5分钟超时

        // 在主线程提前获取userId，避免异步线程获取失败
        Long userId = StpUtil.getLoginIdAsLong();

        // 关闭该用户之前的活跃SSE会话，防止重复轮询
        SseEmitter previousEmitter = activeSseSessions.put(userId, emitter);
        if (previousEmitter != null) {
            log.info("关闭用户 {} 之前的SSE会话", userId);
            safeComplete(previousEmitter);
        }

        // 异步处理
        new Thread(() -> {
            try {
                if (!sendEvent(emitter, "start", "正在准备生成视频...", null)) return;

                // 提取参数
                String prompt = extractPrompt(request.getMessage());
                String marketingStyle = extractMarketingStyle(request.getMessage());
                String aspectRatio = extractAspectRatio(request.getMessage());
                Integer duration = extractDuration(request.getMessage());
                String frameBinary = request.getFrameBinary(); // 获取图片数据

                // 判断是否为图生视频
                boolean isImageMode = frameBinary != null && !frameBinary.isEmpty();

                log.info("对话生成视频 - prompt: {}, ratio: {}, duration: {}, marketing: {}, mode: {}",
                    prompt, aspectRatio, duration, marketingStyle, isImageMode ? "图生视频" : "文生视频");

                // 构建请求
                VideoService.VideoGenerationRequest genRequest = new VideoService.VideoGenerationRequest();
                genRequest.setPrompt(prompt);
                genRequest.setMode(isImageMode ? "image" : "text");
                genRequest.setDuration(duration);
                genRequest.setAspectRatio(aspectRatio);
                genRequest.setMarketingStyle(marketingStyle);
                genRequest.setFrameBinary(frameBinary); // 设置图片数据

                // 发送生成中状态
                if (!sendEvent(emitter, "submitting", "正在提交任务...", null)) return;

                // 提交任务（传入在主线程获取的userId）
                VideoService.VideoGenerationResponse submitResponse = videoService.generateVideo(genRequest, userId);

                if (submitResponse.getCode() != 200 || submitResponse.getTaskId() == null) {
                    sendEvent(emitter, "error", "任务提交失败：" + submitResponse.getMessage(), null);
                    return;
                }

                String taskId = submitResponse.getTaskId();
                if (!sendEvent(emitter, "submitted", "任务已提交， taskId: " + taskId, Map.of("taskId", taskId))) return;

                // 轮询任务状态
                int maxAttempts = 60; // 最多轮询60次（5分钟）
                int attempt = 0;
                String lastStage = "";

                while (attempt < maxAttempts) {
                    Thread.sleep(5000); // 每5秒查询一次

                    VideoService.VideoGenerationStatusResponse statusResponse = videoService.getTaskStatus(taskId);
                    String status = statusResponse.getStatus();
                    log.info("轮询任务状态 - attempt: {}/{}, status: {}", attempt + 1, maxAttempts, status);

                    if ("succeeded".equals(status)) {
                        // 任务成功 - 下载视频到本地并提取封面
                        String remoteVideoUrl = statusResponse.getVideoUrl();

                        if (!sendEvent(emitter, "downloading", "正在下载视频到本地...", Map.of("taskId", taskId))) return;

                        // 下载视频到本地并提取封面
                        VideoService.VideoDownloadResult downloadResult =
                                videoService.downloadVideoToLocal(remoteVideoUrl, userId);

                        String localVideoUrl = downloadResult.getVideoUrl();
                        String localThumbnailUrl = downloadResult.getThumbnailUrl();

                        // 保存到资产表（使用本地URL）
                        videoService.saveToAssetWithLocalUrl(userId, prompt, remoteVideoUrl, localThumbnailUrl,
                                localVideoUrl, aspectRatio, duration);

                        Map<String, Object> data = new HashMap<>();
                        data.put("videoUrl", localVideoUrl); // 返回本地视频URL
                        data.put("thumbnailUrl", localThumbnailUrl); // 返回本地封面URL
                        data.put("taskId", taskId);
                        log.info("发送completed事件，本地视频URL: {}, 本地封面URL: {}", localVideoUrl, localThumbnailUrl);
                        sendEvent(emitter, "completed", "视频生成完成！", data);
                        break;
                    } else if ("failed".equals(status) || "cancelled".equals(status)) {
                        // 任务失败或取消
                        sendEvent(emitter, "error", "视频生成失败：" + statusResponse.getMessage(), null);
                        break;
                    } else {
                        // 根据实际状态发送阶段
                        String stage;
                        String stageMessage;

                        if ("in_queue".equals(status)) {
                            stage = "queued";
                            stageMessage = "任务排队中...";
                        } else if ("running".equals(status) || "generating".equals(status)) {
                            stage = "generating";
                            stageMessage = "AI正在渲染视频...";
                        } else {
                            stage = "processing";
                            stageMessage = "处理中...";
                        }

                        // 只在阶段变化时发送事件
                        if (!stage.equals(lastStage)) {
                            if (!sendEvent(emitter, stage, stageMessage, Map.of("taskId", taskId))) return;
                            lastStage = stage;
                        }
                    }

                    attempt++;
                }

                if (attempt >= maxAttempts) {
                    sendEvent(emitter, "timeout", "视频生成超时", Map.of("taskId", taskId));
                }

            } catch (Exception e) {
                log.error("对话生成视频失败", e);
                // 仅当不是客户端断开时尝试发送错误事件
                if (!isClientDisconnect(e)) {
                    sendEvent(emitter, "error", "视频生成失败：" + e.getMessage(), null);
                }
            } finally {
                safeComplete(emitter);
                // 清理活跃会话记录
                activeSseSessions.remove(userId, emitter);
            }
        }).start();

        return emitter;
    }

    @Operation(summary = "获取视频营销风格列表", description = "获取可用的视频营销风格选项")
    @GetMapping("/marketing-styles")
    public Result<Map<String, String>> getMarketingStyles() {
        Map<String, String> styles = VideoService.getMarketingStyles();
        return Result.success(styles);
    }

    @Operation(summary = "获取支持的摄像机运动类型", description = "获取支持的摄像机运动效果")
    @GetMapping("/camera-movements")
    public Result<Map<String, String>> getCameraMovements() {
        Map<String, String> movements = new LinkedHashMap<>();
        movements.put("static", "静止");
        movements.put("pan_left", "左移");
        movements.put("pan_right", "右移");
        movements.put("tilt_up", "上移");
        movements.put("tilt_down", "下移");
        movements.put("zoom_in", "放大");
        movements.put("zoom_out", "缩小");
        movements.put("dolly_in", "推进");
        movements.put("dolly_out", "拉远");
        movements.put("orbit_left", "左环绕");
        movements.put("orbit_right", "右环绕");
        return Result.success(movements);
    }

    @Operation(summary = "增强视频提示词", description = "使用AI优化用户输入的视频生成提示词")
    @PostMapping("/enhance-prompt")
    public Result<PromptEnhanceResponse> enhancePrompt(@Valid @RequestBody PromptEnhanceRequest request) {
        // 检查登录
        if (!StpUtil.isLogin()) {
            return Result.error(401, "请先登录");
        }

        try {
            String enhancedPrompt = promptEnhancementService.enhanceVideoPrompt(request.getPrompt());

            PromptEnhanceResponse response = new PromptEnhanceResponse();
            response.setEnhancedPrompt(enhancedPrompt);

            return Result.success(response);
        } catch (Exception e) {
            log.error("视频提示词增强失败", e);
            return Result.error(500, "提示词增强失败: " + e.getMessage());
        }
    }

    /**
     * 发送SSE事件（使用紧凑型ObjectMapper）
     * 返回true表示发送成功，false表示客户端已断开
     */
    private boolean sendEvent(SseEmitter emitter, String status, String message, Map<String, Object> data) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("type", "video");
            eventData.put("status", status);
            eventData.put("message", message);
            if (data != null) {
                eventData.put("data", data);
            }
            // 手动序列化为单行JSON，避免美化输出导致多行问题
            String json = sseObjectMapper.writeValueAsString(eventData);
            emitter.send(SseEmitter.event().data(json).name("message"));
            return true;
        } catch (IOException e) {
            log.warn("SSE发送失败，客户端可能已断开: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 安全完成SSE连接，忽略已关闭等异常
     */
    private void safeComplete(SseEmitter emitter) {
        try {
            emitter.complete();
        } catch (Exception e) {
            log.debug("SSE连接已完成或已断开: {}", e.getMessage());
        }
    }

    /**
     * 判断异常是否为客户端断开连接导致
     */
    private boolean isClientDisconnect(Exception e) {
        return e instanceof IOException || e instanceof java.io.UncheckedIOException;
    }

    /**
     * 从消息中提取提示词
     */
    private String extractPrompt(String message) {
        String cleaned = message;
        String[] keywords = {"生成视频", "制作视频", "文生视频", "create video", "生成短视频"};
        for (String keyword : keywords) {
            cleaned = cleaned.replaceAll("(?i)" + keyword, "");
        }
        cleaned = cleaned.replaceAll("\\s+", " ").trim();
        return cleaned.isEmpty() ? "生成视频" : cleaned;
    }

    /**
     * 从消息中提取营销风格
     */
    private String extractMarketingStyle(String message) {
        if (message.contains("产品") || message.contains("展示")) {
            return "产品展示";
        } else if (message.contains("品牌") || message.contains("宣传")) {
            return "品牌宣传";
        } else if (message.contains("社交") || message.contains("短视频")) {
            return "社交媒体";
        } else if (message.contains("广告") || message.contains("推广")) {
            return "广告短片";
        } else if (message.contains("美食") || message.contains("烹饪") || message.contains("制作")) {
            return "美食制作";
        } else if (message.contains("时尚") || message.contains("穿搭")) {
            return "时尚展示";
        } else if (message.contains("房产") || message.contains("房源")) {
            return "房产展示";
        } else if (message.contains("教程") || message.contains("教学")) {
            return "教程演示";
        } else if (message.contains("活动") || message.contains("展会")) {
            return "活动宣传";
        } else if (message.contains("旅游") || message.contains("景点")) {
            return "旅游风景";
        }
        return null;
    }

    /**
     * 从消息中提取视频比例
     */
    private String extractAspectRatio(String message) {
        if (message.contains("横版") || message.contains("16:9") || message.contains("宽屏")) {
            return "16:9";
        } else if (message.contains("竖版") || message.contains("9:16") || message.contains("竖屏") || message.contains("短视频")) {
            return "9:16";
        } else if (message.contains("方形") || message.contains("1:1")) {
            return "1:1";
        }
        return "16:9"; // 默认横版
    }

    /**
     * 从消息中提取视频时长
     */
    private Integer extractDuration(String message) {
        if (message.contains("30秒") || message.contains("30s")) {
            return 30;
        } else if (message.contains("15秒") || message.contains("15s")) {
            return 15;
        } else if (message.contains("10秒") || message.contains("10s")) {
            return 10;
        }
        return 5; // 默认5秒
    }

    /**
     * 视频生成请求DTO
     */
    @Data
    public static class VideoGenerateRequest {

        @NotBlank(message = "提示词不能为空")
        @Size(max = 2000, message = "提示词长度不能超过2000字符")
        @Parameter(description = "提示词", required = true)
        private String prompt;

        @Parameter(description = "生成模式: text(文生视频), image(图生视频-URL), image_binary(图生视频-Base64)")
        private String mode = "text";

        @Min(5) @Max(30)
        @Parameter(description = "视频时长（秒）", example = "5")
        private Integer duration = 5;

        @Pattern(regexp = "16:9|9:16|1:1", message = "视频比例只能是 16:9, 9:16, 1:1")
        @Parameter(description = "视频比例")
        private String aspectRatio = "16:9";

        @Parameter(description = "模型名称")
        private String model = "doubao-seedance-1-0-pro-250528";

        @Parameter(description = "视频风格")
        private String style;

        @Parameter(description = "摄像机运动")
        private String cameraMovement;

        @Parameter(description = "首帧图片URL（图生视频）")
        private String frameImageUrl;

        @Parameter(description = "首帧图片Base64（图生视频）")
        private String frameBinary;

        @Parameter(description = "营销风格")
        private String marketingStyle;
    }

    /**
     * 对话生成视频请求DTO
     */
    @Data
    public static class ChatVideoRequest {

        @NotBlank(message = "消息不能为空")
        @Size(max = 500, message = "消息长度不能超过500字符")
        @Parameter(description = "用户消息", required = true)
        private String message;

        @Parameter(description = "首帧图片Base64（图生视频）")
        private String frameBinary;
    }

    /**
     * 提示词增强请求DTO
     */
    @Data
    public static class PromptEnhanceRequest {

        @NotBlank(message = "提示词不能为空")
        @Size(max = 2000, message = "提示词长度不能超过2000字符")
        @Parameter(description = "原始提示词", required = true)
        private String prompt;
    }

    /**
     * 提示词增强响应DTO
     */
    @Data
    public static class PromptEnhanceResponse {

        @Parameter(description = "增强后的提示词")
        private String enhancedPrompt;
    }
}
