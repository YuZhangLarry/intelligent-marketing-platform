package com.zy.aiIntelligent.domain.ai.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.zy.aiIntelligent.infrastructure.ai.image.ImageGenerationRequest;
import com.zy.aiIntelligent.infrastructure.ai.image.ImageGenerationResponse;
import com.zy.aiIntelligent.domain.ai.service.ImageService;
import com.zy.aiIntelligent.domain.ai.service.PromptEnhancementService;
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

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 图片生成控制器
 * 支持文生图、图生图、营销风格增强
 *
 * @author: Larry
 * @Date: 2026/03/04
 */
@Slf4j
@Tag(name = "图片生成", description = "AI图片生成相关接口 - 支持文生图、图生图")
@RestController
@RequestMapping("/api/image")
public class ImageController {

    private final ImageService imageService;
    private final PromptEnhancementService promptEnhancementService;
    private final ObjectMapper sseObjectMapper;

    public ImageController(
            ImageService imageService,
            PromptEnhancementService promptEnhancementService,
            @Qualifier("sseObjectMapper") ObjectMapper sseObjectMapper) {
        this.imageService = imageService;
        this.promptEnhancementService = promptEnhancementService;
        this.sseObjectMapper = sseObjectMapper;
    }

    @Operation(summary = "生成图片", description = "支持文生图和图生图")
    @PostMapping("/generate")
    public Result<List<ImageGenerationResponse.ImageData>> generateImage(@Valid @RequestBody ImageGenerateRequest request) {
        // 转换请求参数
        ImageGenerationRequest genRequest = new ImageGenerationRequest();
        genRequest.setPrompt(request.getPrompt());
        genRequest.setNegativePrompt(request.getNegativePrompt());
        genRequest.setWidth(request.getWidth());
        genRequest.setHeight(request.getHeight());
        genRequest.setCount(request.getCount());
        genRequest.setSeed(request.getSeed());
        genRequest.setPromptWeight(request.getPromptWeight());
        genRequest.setStyle(request.getStyle());
        genRequest.setAspectRatio(request.getAspectRatio());
        genRequest.setMode(request.getMode());
        genRequest.setBinary(request.getBinary());
        genRequest.setStrength(request.getStrength());
        genRequest.setMarketingStyle(request.getMarketingStyle());
        genRequest.setModel(request.getModel());

        // 生成图片（传入 userId）
        ImageGenerationResponse response = imageService.generateImage(genRequest, StpUtil.getLoginIdAsLong());

        // 直接返回图片数据数组，符合前端期望
        return Result.success(response.getData());
    }

    @Operation(summary = "对话生成图片（流式）", description = "从用户对话中提取图片生成意图并生成，通过SSE返回")
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter generateFromChat(@Valid @RequestBody ChatImageRequest request) {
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

        SseEmitter emitter = new SseEmitter(60000L);

        // 在主线程提前获取userId，避免异步线程获取失败
        Long userId = StpUtil.getLoginIdAsLong();

        // 异步处理
        new Thread(() -> {
            try {
                // 发送开始事件
                sendEvent(emitter, "start", "正在准备生成图片...", null);

                // 提取参数
                String prompt = extractPrompt(request.getMessage());
                String style = extractStyle(request.getMessage());
                String aspectRatio = extractAspectRatio(request.getMessage());
                String marketingStyle = extractMarketingStyle(request.getMessage());

                log.info("对话生成图片 - prompt: {}, style: {}, ratio: {}, marketing: {}",
                    prompt, style, aspectRatio, marketingStyle);

                // 构建请求
                ImageGenerationRequest genRequest = new ImageGenerationRequest();
                genRequest.setPrompt(prompt);
                genRequest.setStyle(style);
                genRequest.setAspectRatio(aspectRatio);
                genRequest.setMarketingStyle(marketingStyle);
                genRequest.setCount(1);
                genRequest.setMode("text");

                // 设置尺寸
                switch (aspectRatio) {
                    case "16:9" -> {
                        genRequest.setWidth(1024);
                        genRequest.setHeight(576);
                    }
                    case "9:16" -> {
                        genRequest.setWidth(576);
                        genRequest.setHeight(1024);
                    }
                    case "4:3" -> {
                        genRequest.setWidth(1024);
                        genRequest.setHeight(768);
                    }
                    default -> { // 1:1
                        genRequest.setWidth(1024);
                        genRequest.setHeight(1024);
                    }
                }

                // 发送生成中状态
                sendEvent(emitter, "generating", "AI正在创作中，预计需要10-20秒...", null);

                // 调用图片生成服务（传入在主线程获取的userId）
                ImageGenerationResponse response = imageService.generateImage(genRequest, userId);

                if (response.getCode() == 200 && response.getData() != null && !response.getData().isEmpty()) {
                    ImageGenerationResponse.ImageData imageData = response.getData().get(0);

                    Map<String, Object> data = new HashMap<>();
                    data.put("url", imageData.getUrl());
                    data.put("prompt", prompt);
                    data.put("width", genRequest.getWidth());
                    data.put("height", genRequest.getHeight());
                    data.put("style", style);
                    data.put("revisedPrompt", imageData.getRevisedPrompt());

                    sendEvent(emitter, "completed", "图片生成完成！", data);
                } else {
                    sendEvent(emitter, "error", "图片生成失败：" + (response.getMessage() != null ? response.getMessage() : "未知错误"), null);
                }

            } catch (Exception e) {
                log.error("对话生成图片失败", e);
                try {
                    sendEvent(emitter, "error", "图片生成失败：" + e.getMessage(), null);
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

    @Operation(summary = "获取营销风格列表", description = "获取可用的营销风格选项")
    @GetMapping("/marketing-styles")
    public Result<Map<String, String>> getMarketingStyles() {
        Map<String, String> styles = new LinkedHashMap<>();
        styles.put("电商产品", "专业的产品摄影，影棚灯光，干净背景，商业摄影风格");
        styles.put("社交媒体", "鲜艳的色彩，吸引眼球，社交媒体优化，时尚风格");
        styles.put("品牌宣传", "高级质感，品牌美学，专业构图，优雅精致");
        styles.put("海报广告", "大胆的构图，广告风格，视觉冲击力强");
        styles.put("美食餐饮", "诱人的呈现，美食摄影风格，温暖灯光");
        styles.put("时尚穿搭", "时尚摄影风格，编辑质感，潮流时尚");
        styles.put("房地产", "建筑摄影风格，专业房产展示，明亮宽敞");
        styles.put("教育培训", "教育插图风格，清晰信息丰富，亲切友好");
        styles.put("科技数码", "科技产品风格，时尚设计，现代科技美学");
        styles.put("旅游风景", "旅游摄影风格，风景优美，令人向往的目的地");
        return Result.success(styles);
    }

    @Operation(summary = "增强图片提示词", description = "使用AI优化用户输入的图片生成提示词")
    @PostMapping("/enhance-prompt")
    public Result<PromptEnhanceResponse> enhancePrompt(@Valid @RequestBody PromptEnhanceRequest request) {
        // 检查登录
        if (!StpUtil.isLogin()) {
            return Result.error(401, "请先登录");
        }

        try {
            String enhancedPrompt = promptEnhancementService.enhanceImagePrompt(request.getPrompt());

            PromptEnhanceResponse response = new PromptEnhanceResponse();
            response.setEnhancedPrompt(enhancedPrompt);

            return Result.success(response);
        } catch (Exception e) {
            log.error("图片提示词增强失败", e);
            return Result.error(500, "提示词增强失败: " + e.getMessage());
        }
    }

    /**
     * 发送SSE事件（使用紧凑型ObjectMapper）
     */
    private void sendEvent(SseEmitter emitter, String status, String message, Map<String, Object> data) throws IOException {
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("type", "image");
        eventData.put("status", status);
        eventData.put("message", message);
        if (data != null) {
            eventData.put("data", data);
        }
        // 手动序列化为单行JSON，避免美化输出导致多行问题
        String json = sseObjectMapper.writeValueAsString(eventData);
        emitter.send(SseEmitter.event().data(json).name("message"));
    }

    /**
     * 从消息中提取提示词
     */
    private String extractPrompt(String message) {
        String cleaned = message;
        // 移除常见的图片生成关键词
        String[] keywords = {"画", "生成图片", "生成图像", "画一张", "帮我画", "创建图片", "create image",
            "draw", "generate image", "paint", "sketch", "设计图", "海报", "banner", "icon",
            "插图", "配图", "封面图", "一张", "一张", "的", "图片", "图像"};
        for (String keyword : keywords) {
            cleaned = cleaned.replaceAll("(?i)" + keyword, "");
        }
        cleaned = cleaned.replaceAll("\\s+", " ").trim();
        return cleaned.isEmpty() ? "生成图片" : cleaned;
    }

    /**
     * 从消息中提取风格
     */
    private String extractStyle(String message) {
        Map<String, String> styleMap = new HashMap<>();
        styleMap.put("动漫", "anime");
        styleMap.put("二次元", "anime");
        styleMap.put("卡通", "anime");
        styleMap.put("写实", "realism");
        styleMap.put("照片", "realism");
        styleMap.put("真实", "realism");
        styleMap.put("水彩", "watercolor");
        styleMap.put("油画", "oil_painting");
        styleMap.put("3d", "3d");
        styleMap.put("立体", "3d");
        styleMap.put("电影", "cinematic");
        styleMap.put("素描", "pencil_sketch");
        styleMap.put("像素", "pixel_art");
        styleMap.put("波普", "pop_art");
        styleMap.put("概念", "concept_art");

        for (Map.Entry<String, String> entry : styleMap.entrySet()) {
            if (message.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return "realism"; // 默认写实风格
    }

    /**
     * 从消息中提取比例
     */
    private String extractAspectRatio(String message) {
        if (message.contains("横版") || message.contains("16:9") || message.contains("宽屏")) {
            return "16:9";
        } else if (message.contains("竖版") || message.contains("9:16") || message.contains("竖屏")) {
            return "9:16";
        } else if (message.contains("4:3")) {
            return "4:3";
        }
        return "1:1"; // 默认方形
    }

    /**
     * 从消息中提取营销风格
     */
    private String extractMarketingStyle(String message) {
        if (message.contains("电商") || message.contains("产品")) {
            return "电商产品";
        } else if (message.contains("社交") || message.contains("朋友圈") || message.contains("小红书")) {
            return "社交媒体";
        } else if (message.contains("品牌") || message.contains("宣传")) {
            return "品牌宣传";
        } else if (message.contains("海报") || message.contains("广告")) {
            return "海报广告";
        } else if (message.contains("美食") || message.contains("餐饮")) {
            return "美食餐饮";
        } else if (message.contains("时尚") || message.contains("穿搭")) {
            return "时尚穿搭";
        } else if (message.contains("房产") || message.contains("装修")) {
            return "房地产";
        } else if (message.contains("教育") || message.contains("培训")) {
            return "教育培训";
        } else if (message.contains("科技") || message.contains("数码")) {
            return "科技数码";
        } else if (message.contains("旅游") || message.contains("风景")) {
            return "旅游风景";
        }
        return null;
    }

    /**
     * 图片生成请求DTO
     */
    @Data
    public static class ImageGenerateRequest {

        @NotBlank(message = "提示词不能为空")
        @Size(max = 2000, message = "提示词长度不能超过2000字符")
        @Parameter(description = "提示词", required = true)
        private String prompt;

        @Size(max = 2000, message = "负面提示词长度不能超过2000字符")
        @Parameter(description = "负面提示词")
        private String negativePrompt;

        @Min(128) @Max(1536)
        @Parameter(description = "图片宽度", example = "1024")
        private Integer width = 1024;

        @Min(128) @Max(1536)
        @Parameter(description = "图片高度", example = "1024")
        private Integer height = 1024;

        @Min(1) @Max(4)
        @Parameter(description = "生成数量")
        private Integer count = 1;

        @Parameter(description = "随机种子")
        private Integer seed;

        @DecimalMin("1.0") @DecimalMax("20.0")
        @Parameter(description = "提示词权重")
        private Double promptWeight = 7.0;

        @Parameter(description = "图片风格: anime, realism, watercolor, oil_painting, 3d, cinematic, pencil_sketch, pixel_art, pop_art, concept_art")
        private String style;

        @Parameter(description = "图片比例: 1:1, 3:4, 4:3, 16:9, 9:16, 21:9")
        private String aspectRatio = "1:1";

        @Parameter(description = "生成模式: text(文生图), image(图生图)")
        private String mode = "text";

        @Parameter(description = "参考图片Base64编码(图生图)")
        private String binary;

        @DecimalMin("0.1") @DecimalMax("1.0")
        @Parameter(description = "图片重绘强度(图生图)")
        private Double strength = 0.7;

        @Parameter(description = "营销风格: 电商产品, 社交媒体, 品牌宣传, 海报广告, 美食餐饮, 时尚穿搭, 房地产, 教育培训, 科技数码, 旅游风景")
        private String marketingStyle;

        @Parameter(description = "模型名称")
        private String model = "doubao-seedream-4-0-250828";
    }

    /**
     * 对话生成图片请求DTO
     */
    @Data
    public static class ChatImageRequest {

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
