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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;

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
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;
    private final PromptEnhancementService promptEnhancementService;  // 新增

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
        VideoService.VideoGenerationResponse response = videoService.generateVideo(genRequest);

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

        // 异步处理
        new Thread(() -> {
            try {
                sendEvent(emitter, "start", "正在准备生成视频...", null);

                // 提取参数
                String prompt = extractPrompt(request.getMessage());
                String marketingStyle = extractMarketingStyle(request.getMessage());
                String aspectRatio = extractAspectRatio(request.getMessage());
                Integer duration = extractDuration(request.getMessage());

                log.info("对话生成视频 - prompt: {}, ratio: {}, duration: {}, marketing: {}",
                    prompt, aspectRatio, duration, marketingStyle);

                // 构建请求
                VideoService.VideoGenerationRequest genRequest = new VideoService.VideoGenerationRequest();
                genRequest.setPrompt(prompt);
                genRequest.setMode("text");
                genRequest.setDuration(duration);
                genRequest.setAspectRatio(aspectRatio);
                genRequest.setMarketingStyle(marketingStyle);

                // 发送生成中状态
                sendEvent(emitter, "submitting", "正在提交任务...", null);

                // 提交任务
                VideoService.VideoGenerationResponse submitResponse = videoService.generateVideo(genRequest);

                if (submitResponse.getCode() != 200 || submitResponse.getTaskId() == null) {
                    sendEvent(emitter, "error", "任务提交失败：" + submitResponse.getMessage(), null);
                    emitter.complete();
                    return;
                }

                String taskId = submitResponse.getTaskId();
                sendEvent(emitter, "submitted", "任务已提交， taskId: " + taskId, Map.of("taskId", taskId));

                // 轮询任务状态
                int maxAttempts = 60; // 最多轮询60次（5分钟）
                int attempt = 0;

                while (attempt < maxAttempts) {
                    Thread.sleep(5000); // 每5秒查询一次

                    VideoService.VideoGenerationStatusResponse statusResponse = videoService.getTaskStatus(taskId);

                    if ("succeeded".equals(statusResponse.getStatus())) {
                        // 任务成功
                        Map<String, Object> data = new HashMap<>();
                        data.put("videoUrl", statusResponse.getVideoUrl());
                        data.put("coverUrl", statusResponse.getCoverUrl());
                        data.put("taskId", taskId);
                        sendEvent(emitter, "completed", "视频生成完成！", data);
                        break;
                    } else if ("failed".equals(statusResponse.getStatus()) || "cancelled".equals(statusResponse.getStatus())) {
                        // 任务失败或取消
                        sendEvent(emitter, "error", "视频生成失败：" + statusResponse.getMessage(), null);
                        break;
                    } else {
                        // 任务处理中
                        sendEvent(emitter, "processing", "正在生成中... (" + (attempt + 1) + "/" + maxAttempts + ")",
                            Map.of("taskId", taskId, "progress", (attempt + 1) * 100 / maxAttempts));
                    }

                    attempt++;
                }

                if (attempt >= maxAttempts) {
                    sendEvent(emitter, "timeout", "视频生成超时，请稍后查询任务状态", Map.of("taskId", taskId));
                }

            } catch (Exception e) {
                log.error("对话生成视频失败", e);
                try {
                    sendEvent(emitter, "error", "视频生成失败：" + e.getMessage(), null);
                } catch (IOException ioException) {
                    log.error("发送错误事件失败", ioException);
                }
            } finally {
                try {
                    sendEvent(emitter, "end", null, null);
                    emitter.complete();
                } catch (Exception e) {
                    emitter.completeWithError(e);
                }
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
     * 发送SSE事件
     */
    private void sendEvent(SseEmitter emitter, String status, String message, Map<String, Object> data) throws IOException {
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("type", "video");
        eventData.put("status", status);
        eventData.put("message", message);
        if (data != null) {
            eventData.put("data", data);
        }
        emitter.send(SseEmitter.event().data(eventData).name("message"));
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
