package com.zy.aiIntelligent.domain.ai.service;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zy.aiIntelligent.config.VolcengineImageConfig;
import com.zy.aiIntelligent.domain.asset.entities.Asset;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import com.zy.aiIntelligent.domain.asset.services.AssetService;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestChain;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestContext;
import com.zy.aiIntelligent.infrastructure.video.VideoProcessingService;
import com.zy.aiIntelligent.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 视频生成服务
 * 支持文生视频、图生视频
 * 使用字节跳动 Seedance 模型
 *
 * API端点: POST https://ark.cn-beijing.volces.com/api/v3/contents/generations/tasks
 * 查询端点: GET https://ark.cn-beijing.volces.com/api/v3/contents/generations/tasks/{id}
 * API文档: https://www.volcengine.com/docs/82379/1520757
 * SDK示例: https://www.volcengine.com/docs/82379/1366799
 *
 * @author: Larry
 * @Date: 2026/03/29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoService {

    private final VolcengineImageConfig config;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AssetService assetService;
    private final DashScopeChatModel chatModel;
    private final VideoProcessingService videoProcessingService;
    private final AiRequestChain aiRequestChain;
    private final com.zy.aiIntelligent.domain.config.service.SystemConfigService systemConfigService;
    private final com.zy.aiIntelligent.domain.points.services.PointsService pointsService;

    // 文件存储配置
    @Value("${file.upload.base-path:uploads}")
    private String basePath;

    @Value("${file.upload.url-prefix:/api/file}")
    private String urlPrefix;

    // 火山方舟视频生成API endpoint (正确地址)
    private static final String VIDEO_API_URL = "https://ark.cn-beijing.volces.com/api/v3/contents/generations/tasks";
    private static final String VIDEO_BASE_URL = "https://ark.cn-beijing.volces.com/api/v3/contents/generations/tasks";

    // 任务状态缓存：避免重复请求外部API（终端状态缓存10分钟）
    private final ConcurrentHashMap<String, VideoGenerationStatusResponse> taskStatusCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL_MS = 10 * 60 * 1000; // 10分钟

    /**
     * 营销风格视频提示词模板
     */
    private static final Map<String, String> MARKETING_VIDEO_PROMPTS = new LinkedHashMap<String, String>() {{
        put("产品展示", "product showcase video, professional lighting, smooth camera movement, commercial quality, detailed product shots");
        put("品牌宣传", "brand promotional video, cinematic style, premium quality, elegant transitions, corporate video aesthetic");
        put("社交媒体", "social media video, engaging content, vertical format, trendy style, attention-grabbing");
        put("广告短片", "advertisement video, commercial style, clear message, visual impact, professional editing");
        put("美食制作", "food preparation video, appetizing presentation, cooking process style, warm and inviting");
        put("时尚展示", "fashion show video, runway style, model presentation, elegant movement, high fashion aesthetic");
        put("房产展示", "real estate video, architectural tour, interior design showcase, bright and spacious, professional walkthrough");
        put("教程演示", "tutorial video, clear demonstration, educational style, step-by-step presentation, easy to follow");
        put("活动宣传", "event promotional video, exciting atmosphere, dynamic editing, engaging content, professional coverage");
        put("旅游风景", "travel video, scenic beauty, destination showcase, cinematic landscape, immersive experience");
    }};

    /**
     * 生成视频（异步任务）
     *
     * @param request 视频生成请求参数
     * @param userId  当前用户ID（由Controller传入，避免异步线程中Sa-Token上下文丢失）
     * @return 任务ID和状态
     */
    public VideoGenerationResponse generateVideo(VideoGenerationRequest request, Long userId) {
        try {
            log.info("开始生成视频，mode: {}, prompt: {}, userId: {}", request.getMode(), request.getPrompt(), userId);

            // 违禁词检查（责任链 - 仅敏感词）
            aiRequestChain.execute(AiRequestContext.builder()
                    .userId(userId)
                    .content(request.getPrompt())
                    .build());

            // 检查积分余额
            int cost = systemConfigService.getInteger("ai.video_generate_cost", 50);
            java.math.BigDecimal costDecimal = new java.math.BigDecimal(cost);
            if (!pointsService.hasEnoughPoints(userId, costDecimal)) {
                throw new BusinessException(402, "积分不足，需要" + cost + "积分，当前余额不足，请先充值");
            }

            // 先生成视频（异步任务）
            // 构建请求体
            Map<String, Object> requestBody = buildRequestBody(request);
            String jsonBody = objectMapper.writeValueAsString(requestBody);

            log.debug("视频生成请求体: {}", jsonBody);

            // 发送请求
            String response = sendRequest(VIDEO_API_URL, buildHeaders(), jsonBody);

            // 解析响应
            VideoGenerationResponse videoResponse = parseVideoResponse(response);

            // 任务提交成功后扣减积分
            if (videoResponse.getCode() == 200 && videoResponse.getTaskId() != null) {
                pointsService.deductPoints(userId, costDecimal,
                        com.zy.aiIntelligent.domain.points.enums.PointsSource.AI_VIDEO_GENERATE,
                        videoResponse.getTaskId(), "VIDEO", "AI视频生成消耗" + cost + "积分");
            }

            return videoResponse;

        } catch (Exception e) {
            log.error("生成视频失败", e);
            throw new BusinessException("生成视频失败: " + e.getMessage());
        }
    }

    /**
     * 查询视频生成任务状态
     *
     * @param taskId 任务ID
     * @return 任务状态和结果
     */
    public VideoGenerationStatusResponse getTaskStatus(String taskId) {
        // 先检查缓存中的终端状态
        VideoGenerationStatusResponse cached = taskStatusCache.get(taskId);
        if (cached != null) {
            long cacheAge = System.currentTimeMillis() - cached.getCompletedAt();
            if (cacheAge < CACHE_TTL_MS) {
                log.debug("从缓存返回任务状态，taskId: {}, status: {}", taskId, cached.getStatus());
                return cached;
            } else {
                taskStatusCache.remove(taskId);
            }
        }

        try {
            String url = VIDEO_BASE_URL + "/" + taskId;

            String response = sendGetRequest(url, buildHeaders());

            VideoGenerationStatusResponse result = parseStatusResponse(response);

            // 终端状态写入缓存
            if (result.getStatus() != null &&
                ("succeeded".equals(result.getStatus()) ||
                 "failed".equals(result.getStatus()) ||
                 "cancelled".equals(result.getStatus()))) {
                if (result.getCompletedAt() == null) {
                    result.setCompletedAt(System.currentTimeMillis());
                }
                taskStatusCache.put(taskId, result);
                log.debug("任务终端状态缓存，taskId: {}, status: {}", taskId, result.getStatus());
            }

            return result;

        } catch (Exception e) {
            log.error("查询任务状态失败", e);
            throw new BusinessException("查询任务状态失败: " + e.getMessage());
        }
    }

    /**
     * 构建视频生成请求体
     * 使用火山引擎官方API格式: content数组结构
     */
    private Map<String, Object> buildRequestBody(VideoGenerationRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();

        // 模型名称 (使用最新版本)
        body.put("model", request.getModel() != null ? request.getModel() : "doubao-seedance-1-5-pro-251215");

        // 构建content数组
        List<Map<String, Object>> content = new ArrayList<>();

        // 1. 添加文本提示词（包含参数）
        String promptWithParams = buildPromptWithParams(request);
        Map<String, Object> textContent = new LinkedHashMap<>();
        textContent.put("type", "text");
        textContent.put("text", promptWithParams);
        content.add(textContent);

        // 2. 图生视频模式：添加图片
        if ("image".equals(request.getMode()) && request.getFrameImageUrl() != null) {
            Map<String, Object> imageContent = new LinkedHashMap<>();
            imageContent.put("type", "image_url");

            Map<String, String> imageUrl = new LinkedHashMap<>();
            imageUrl.put("url", request.getFrameImageUrl());
            imageContent.put("image_url", imageUrl);

            content.add(imageContent);
        }

        body.put("content", content);

        // 回调URL（异步通知）
        if (request.getCallbackUrl() != null) {
            body.put("callback_url", request.getCallbackUrl());
        }

        return body;
    }

    /**
     * 构建带参数的提示词
     * 格式: "描述文字 --duration 5 --ratio 16:9 --camerafixed false --watermark true"
     */
    private String buildPromptWithParams(VideoGenerationRequest request) {
        StringBuilder prompt = new StringBuilder();

        // 原始提示词（包含营销风格增强）
        String enhancedPrompt = buildEnhancedPrompt(request);
        prompt.append(enhancedPrompt);

        // 添加视频参数
        prompt.append(" --duration ").append(request.getDuration() != null ? request.getDuration() : 5);

        if (request.getAspectRatio() != null) {
            prompt.append(" --ratio ").append(request.getAspectRatio());
        }

        // 摄像机固定 (默认false，即可以有运动)
        prompt.append(" --camerafixed false");

        // 水印 (默认true)
        prompt.append(" --watermark true");

        return prompt.toString();
    }

    /**
     * 构建增强提示词（包含营销风格）
     */
    private String buildEnhancedPrompt(VideoGenerationRequest request) {
        StringBuilder prompt = new StringBuilder();

        // 原始提示词
        if (request.getPrompt() != null && !request.getPrompt().isEmpty()) {
            prompt.append(request.getPrompt());
        }

        // 添加营销风格增强
        if (request.getMarketingStyle() != null && !request.getMarketingStyle().isEmpty()) {
            String marketingPrompt = MARKETING_VIDEO_PROMPTS.get(request.getMarketingStyle());
            if (marketingPrompt != null) {
                prompt.append(", ").append(marketingPrompt);
            }
        }

        // 添加视频质量增强词
        prompt.append(", high quality video, smooth motion, professional cinematography");

        return prompt.toString();
    }

    /**
     * 构建请求头（使用API Key认证）
     */
    private Map<String, String> buildHeaders() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-Type", "application/json");

        // 获取有效的API Key
        String apiKey = config.getEffectiveApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            throw new BusinessException("未配置火山引擎 API Key，请在配置文件中设置 volcengine.visual.api-key");
        }

        // 火山方舟使用 Bearer Token 认证
        headers.put("Authorization", "Bearer " + apiKey);

        return headers;
    }

    /**
     * 发送HTTP请求 (POST)
     */
    private String sendRequest(String url, Map<String, String> headers, String body) {
        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(30000);
            factory.setReadTimeout(120000);

            RestTemplate restTemplate = new RestTemplate(factory);

            HttpEntity<String> requestEntity = new HttpEntity<>(body, convertHeaders(headers));

            ResponseEntity<String> response = restTemplate.exchange(
                    URI.create(url),
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            log.info("响应状态码: {}", response.getStatusCode());
            return response.getBody();

        } catch (Exception e) {
            log.error("发送请求失败", e);
            throw new BusinessException("发送请求失败: " + e.getMessage());
        }
    }

    /**
     * 发送HTTP GET请求 (用于查询任务状态)
     */
    private String sendGetRequest(String url, Map<String, String> headers) {
        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(30000);
            factory.setReadTimeout(120000);

            RestTemplate restTemplate = new RestTemplate(factory);

            HttpEntity<Void> requestEntity = new HttpEntity<>(convertHeaders(headers));

            ResponseEntity<String> response = restTemplate.exchange(
                    URI.create(url),
                    HttpMethod.GET,
                    requestEntity,
                    String.class
            );

            log.info("GET响应状态码: {}", response.getStatusCode());
            String body = response.getBody();
            log.debug("GET响应内容: {}", body);
            return body;

        } catch (Exception e) {
            log.error("发送GET请求失败", e);
            throw new BusinessException("发送GET请求失败: " + e.getMessage());
        }
    }

    /**
     * 转换请求头
     */
    private HttpHeaders convertHeaders(Map<String, String> headers) {
        HttpHeaders httpHeaders = new HttpHeaders();
        headers.forEach(httpHeaders::add);
        return httpHeaders;
    }

    /**
     * 解析视频生成响应
     */
    private VideoGenerationResponse parseVideoResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            log.debug("视频生成响应: {}", responseBody);

            VideoGenerationResponse response = new VideoGenerationResponse();

            // 检查是否有错误
            if (root.has("error")) {
                JsonNode error = root.get("error");
                response.setCode(error.get("code").asInt());
                response.setMessage(error.get("message").asText());
                return response;
            }

            response.setCode(200);
            response.setMessage("Success");

            // 获取任务ID
            if (root.has("id")) {
                response.setTaskId(root.get("id").asText());
            }

            // 获取任务状态
            if (root.has("status")) {
                response.setStatus(root.get("status").asText());
            }

            // 获取结果URL（如果任务已完成，火山引擎API返回 content.video_url）
            if (root.has("content") && root.get("content").has("video_url")) {
                response.setVideoUrl(root.get("content").get("video_url").asText());
            }

            return response;

        } catch (Exception e) {
            log.error("解析响应失败: {}", responseBody, e);
            throw new BusinessException("解析响应失败: " + e.getMessage());
        }
    }

    /**
     * 解析任务状态响应
     */
    private VideoGenerationStatusResponse parseStatusResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);

            VideoGenerationStatusResponse response = new VideoGenerationStatusResponse();

            // 获取任务状态（优先获取，用于判断失败情况）
            if (root.has("status")) {
                response.setStatus(root.get("status").asText());
                log.info("解析到任务状态: {}", response.getStatus());
            }

            // 检查是否有错误
            if (root.has("error")) {
                JsonNode error = root.get("error");
                response.setCode(error.get("code").asInt());
                response.setMessage(error.get("message").asText());
                // 不立即返回，继续解析其他字段
            } else {
                response.setCode(200);
            }

            // 获取任务ID
            if (root.has("id")) {
                response.setTaskId(root.get("id").asText());
            }

            // 获取模型信息
            if (root.has("model")) {
                response.setModel(root.get("model").asText());
            }

            // 获取结果URL（火山引擎API返回 content.video_url）
            if (root.has("content")) {
                JsonNode content = root.get("content");
                if (content.has("video_url")) {
                    response.setVideoUrl(content.get("video_url").asText());
                    log.info("解析到视频URL: {}", response.getVideoUrl());
                }
                if (content.has("cover_url")) {
                    response.setCoverUrl(content.get("cover_url").asText());
                }
            } else if ("succeeded".equals(response.getStatus())) {
                // 任务成功但没有content字段，这才是真正的警告
                log.warn("任务成功但响应中没有content字段，响应结构: {}", root.toString());
            } else {
                // 运行中的任务没有content字段是正常的
                log.debug("任务{}没有content字段，状态: {}", response.getStatus(), root.toString());
            }

            // 获取创建时间
            if (root.has("created_at")) {
                response.setCreatedAt(root.get("created_at").asLong());
            }

            // 获取完成时间
            if (root.has("completed_at")) {
                response.setCompletedAt(root.get("completed_at").asLong());
            }

            return response;

        } catch (Exception e) {
            log.error("解析状态响应失败: {}", responseBody, e);
            throw new BusinessException("解析状态响应失败: " + e.getMessage());
        }
    }

    /**
     * 获取营销风格列表
     */
    public static Map<String, String> getMarketingStyles() {
        return new LinkedHashMap<>(MARKETING_VIDEO_PROMPTS);
    }

    /**
     * 视频生成请求参数
     */
    @lombok.Data
    public static class VideoGenerationRequest {
        /**
         * 提示词
         */
        private String prompt;

        /**
         * 生成模式: text(文生视频), image(图生视频-URL), image_binary(图生视频-Base64)
         */
        private String mode = "text";

        /**
         * 视频时长（秒）
         */
        private Integer duration = 5;

        /**
         * 分辨率比例: 16:9, 9:16, 1:1
         */
        private String aspectRatio = "16:9";

        /**
         * 模型名称
         * 使用 doubao-seedance-1-5-pro-251215 (带日期后缀)
         */
        private String model = "doubao-seedance-1-5-pro-251215";

        /**
         * 视频风格
         */
        private String style;

        /**
         * 摄像机运动
         */
        private String cameraMovement;

        /**
         * 首帧图片URL（图生视频）
         */
        private String frameImageUrl;

        /**
         * 首帧图片Base64（图生视频）
         */
        private String frameBinary;

        /**
         * 营销风格
         */
        private String marketingStyle;

        /**
         * 回调URL
         */
        private String callbackUrl;
    }

    /**
     * 视频生成响应
     */
    @lombok.Data
    public static class VideoGenerationResponse {
        /**
         * 状态码
         */
        private Integer code;

        /**
         * 消息
         */
        private String message;

        /**
         * 任务ID
         */
        private String taskId;

        /**
         * 任务状态: processing, succeeded, failed, cancelled
         */
        private String status;

        /**
         * 视频URL（任务完成后返回）
         */
        private String videoUrl;
    }

    /**
     * 视频任务状态响应
     */
    @lombok.Data
    public static class VideoGenerationStatusResponse {
        /**
         * 状态码
         */
        private Integer code;

        /**
         * 消息
         */
        private String message;

        /**
         * 任务ID
         */
        private String taskId;

        /**
         * 任务状态
         */
        private String status;

        /**
         * 使用的模型
         */
        private String model;

        /**
         * 视频URL
         */
        private String videoUrl;

        /**
         * 封面URL
         */
        private String coverUrl;

        /**
         * 创建时间戳
         */
        private Long createdAt;

        /**
         * 完成时间戳
         */
        private Long completedAt;
    }

    /**
     * 视频下载结果
     */
    @lombok.Data
    @lombok.experimental.SuperBuilder
    @lombok.NoArgsConstructor
    public static class VideoDownloadResult {
        /**
         * 本地视频URL
         */
        private String videoUrl;

        /**
         * 本地封面URL
         */
        private String thumbnailUrl;
    }

    /**
     * 保存生成的视频到资产表（同步执行）
     * @param userId 用户ID（从外部传入，避免异步线程获取Sa-Token失败）
     */
    public void saveToAsset(Long userId, String prompt, String videoUrl, String coverUrl, String ratio, Integer duration) {
        try {
            if (userId == null) {
                log.warn("用户ID为空，跳过保存资产");
                return;
            }

            // AI生成标题
            String title = generateTitle(prompt);

            // 解析分辨率（火山引擎720p标准）
            Integer width, height;
            if ("9:16".equals(ratio)) {
                // 竖屏 720p
                width = 720;
                height = 1280;
            } else if ("1:1".equals(ratio)) {
                // 方形 720p
                width = 720;
                height = 720;
            } else {
                // 横屏 16:9 默认 720p
                width = 1280;
                height = 720;
            }

            Asset asset = Asset.builder()
                    .userId(userId)
                    .type(AssetType.VIDEO.getCode())
                    .title(title)
                    .url(videoUrl)
                    .thumbnailUrl(coverUrl)
                    .duration(duration)
                    .width(width)
                    .height(height)
                    .model("doubao-seedance-1-5-pro")
                    .build();

            assetService.save(asset);
            log.info("保存视频到资产表，userId: {}, title: {}, resolution: {}x{}", userId, title, width, height);
        } catch (Exception e) {
            log.error("保存视频到资产表失败", e);
        }
    }

    /**
     * AI生成标题（参考图片生成的逻辑）
     */
    private String generateTitle(String prompt) {
        try {
            String summaryPrompt = "请用简洁的语言（10个字以内）为以下视频描述生成一个标题，不要加标点符号：\n" + prompt;
            Message message = new UserMessage(summaryPrompt);
            Prompt aiPrompt = new Prompt(message, DashScopeChatOptions.builder().withModel("qwen-turbo").build());

            String response = chatModel.call(aiPrompt).getResult().getOutput().getText();
            // 清理可能的引号和多余字符
            response = response.replaceAll("[\"'`]", "").trim();
            if (response.isEmpty()) {
                return prompt.length() > 15 ? prompt.substring(0, 15) : prompt;
            }
            return response.length() > 30 ? response.substring(0, 30) : response;
        } catch (Exception e) {
            log.warn("AI生成标题失败，使用默认标题", e);
            return prompt.length() > 15 ? prompt.substring(0, 15) : prompt;
        }
    }

    /**
     * 从远程URL下载视频到本地，并提取封面
     *
     * @param remoteUrl 远程视频URL
     * @param userId 用户ID
     * @return 下载结果（包含视频URL和封面URL）
     */
    public VideoDownloadResult downloadVideoToLocal(String remoteUrl, Long userId) {
        try {
            log.info("开始下载视频到本地，remoteUrl: {}, userId: {}", remoteUrl, userId);

            // 构建本地存储路径: basePath/videos/userId/yyyyMM/
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
            Path targetPath = Paths.get(basePath, "videos", String.valueOf(userId), datePath);
            Files.createDirectories(targetPath);

            // 生成唯一文件名
            String fileName = UUID.randomUUID().toString().replace("-", "") + ".mp4";
            Path localFilePath = targetPath.resolve(fileName);

            // 下载远程视频
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(30000);
            factory.setReadTimeout(120000); // 视频文件可能较大，设置更长超时

            RestTemplate restTemplate = new RestTemplate(factory);
            ResponseEntity<byte[]> response = restTemplate.exchange(
                    URI.create(remoteUrl),
                    HttpMethod.GET,
                    new HttpEntity<>(new HttpHeaders()),
                    byte[].class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Files.write(localFilePath, response.getBody());
                log.info("视频下载成功，保存到: {}", localFilePath);

                // 构建访问URL
                String relativePath = String.format("videos/%s/%s/%s", userId, datePath, fileName);
                String localVideoUrl = urlPrefix + "/" + relativePath;

                log.info("视频本地访问URL: {}", localVideoUrl);

                // 提取封面
                String thumbnailUrl = videoProcessingService.extractFirstFrameAsThumbnail(
                        localFilePath.toString(), userId);

                if (thumbnailUrl != null) {
                    log.info("封面提取成功: {}", thumbnailUrl);
                } else {
                    log.warn("封面提取失败，将使用空封面");
                }

                return VideoDownloadResult.builder()
                        .videoUrl(localVideoUrl)
                        .thumbnailUrl(thumbnailUrl)
                        .build();

            } else {
                throw new BusinessException("下载视频失败，HTTP状态码: " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("下载视频到本地失败", e);
            // 下载失败时返回原始URL，让前端直接使用远程URL
            log.warn("下载失败，使用原始远程URL: {}", remoteUrl);
            return VideoDownloadResult.builder()
                    .videoUrl(remoteUrl)
                    .thumbnailUrl(null)
                    .build();
        }
    }

    /**
     * 保存生成的视频到资产表（使用本地URL）
     * @param userId 用户ID
     * @param prompt 提示词
     * @param remoteUrl 远程视频URL
     * @param coverUrl 封面URL
     * @param localUrl 本地视频URL（下载后）
     * @param ratio 分辨率比例
     * @param duration 时长
     */
    public void saveToAssetWithLocalUrl(Long userId, String prompt, String remoteUrl,
                                        String coverUrl, String localUrl, String ratio, Integer duration) {
        try {
            if (userId == null) {
                log.warn("用户ID为空，跳过保存资产");
                return;
            }

            // AI生成标题
            String title = generateTitle(prompt);

            // 解析分辨率（火山引擎720p标准）
            Integer width, height;
            if ("9:16".equals(ratio)) {
                width = 720;
                height = 1280;
            } else if ("1:1".equals(ratio)) {
                width = 720;
                height = 720;
            } else {
                width = 1280;
                height = 720;
            }

            Asset asset = Asset.builder()
                    .userId(userId)
                    .type(AssetType.VIDEO.getCode())
                    .title(title)
                    .url(localUrl) // 使用本地URL
                    .thumbnailUrl(coverUrl)
                    .duration(duration)
                    .width(width)
                    .height(height)
                    .model("doubao-seedance-1-5-pro")
                    .build();

            assetService.save(asset);
            log.info("保存视频到资产表，userId: {}, title: {}, localUrl: {}, resolution: {}x{}",
                    userId, title, localUrl, width, height);
        } catch (Exception e) {
            log.error("保存视频到资产表失败", e);
        }
    }
}
