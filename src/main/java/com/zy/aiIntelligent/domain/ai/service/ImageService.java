package com.zy.aiIntelligent.domain.ai.service;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.zy.aiIntelligent.domain.asset.entities.Asset;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import com.zy.aiIntelligent.domain.asset.services.AssetService;
import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import com.zy.aiIntelligent.domain.points.services.PointsService;
import com.zy.aiIntelligent.domain.config.service.SystemConfigService;
import com.zy.aiIntelligent.infrastructure.ai.image.ImageGenerationRequest;
import com.zy.aiIntelligent.infrastructure.ai.image.ImageGenerationResponse;
import com.zy.aiIntelligent.infrastructure.ai.image.VolcengineImageService;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestChain;
import com.zy.aiIntelligent.domain.ai.chain.AiRequestContext;
import com.zy.aiIntelligent.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 文生图业务服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImageService {

    private final VolcengineImageService volcengineImageService;
    private final AssetService assetService;
    private final DashScopeChatModel chatModel;
    private final AiRequestChain aiRequestChain;
    private final SystemConfigService systemConfigService;
    private final PointsService pointsService;

    // 文件存储配置
    @Value("${file.upload.base-path:uploads}")
    private String basePath;

    @Value("${file.upload.url-prefix:/api/file}")
    private String urlPrefix;

    /**
     * 生成图片（消耗积分）
     *
     * @param request 图片生成请求参数
     * @param userId  当前用户ID（由Controller传入，避免异步线程中Sa-Token上下文丢失）
     */
    public ImageGenerationResponse generateImage(ImageGenerationRequest request, Long userId) {
        validateRequest(request);

        // 违禁词检查（责任链 - 仅敏感词）
        aiRequestChain.execute(AiRequestContext.builder()
                .userId(userId)
                .content(request.getPrompt())
                .build());

        // 检查积分余额
        int cost = systemConfigService.getInteger("ai.image_generate_cost", 10);
        java.math.BigDecimal costDecimal = new java.math.BigDecimal(cost);
        if (!pointsService.hasEnoughPoints(userId, costDecimal)) {
            throw new BusinessException(402, "积分不足，需要" + cost + "积分，当前余额不足，请先充值");
        }

        // 先生成图片
        ImageGenerationResponse response = volcengineImageService.generateImage(request);
        log.info("图片生成完成，count: {}", response.getData() != null ? response.getData().size() : 0);

        // 生成成功后扣减积分
        pointsService.deductPoints(userId, costDecimal, PointsSource.AI_IMAGE_GENERATE,
                null, "IMAGE", "AI图片生成消耗" + cost + "积分");

        if (response.getData() != null && !response.getData().isEmpty()) {
            saveToAsset(request, response, userId);
        }
        return response;
    }

    /**
     * 校验请求参数
     */
    private void validateRequest(ImageGenerationRequest request) {
        if (request.getPrompt() == null || request.getPrompt().trim().isEmpty()) {
            throw new IllegalArgumentException("提示词不能为空");
        }
        if (request.getPrompt().length() > 2000) {
            throw new IllegalArgumentException("提示词长度不能超过2000字符");
        }
        if (request.getWidth() != null && (request.getWidth() < 128 || request.getWidth() > 1536)) {
            throw new IllegalArgumentException("图片宽度必须在128-1536之间");
        }
        if (request.getHeight() != null && (request.getHeight() < 128 || request.getHeight() > 1536)) {
            throw new IllegalArgumentException("图片高度必须在128-1536之间");
        }
        if (request.getCount() != null && (request.getCount() < 1 || request.getCount() > 4)) {
            throw new IllegalArgumentException("生成数量必须在1-4之间");
        }
    }

    /**
     * 异步保存生成的图片到资产表（先下载到本地再保存）
     *
     * @param request  图片生成请求
     * @param response 图片生成响应
     * @param userId   用户ID（由调用方传入，避免异步线程中Sa-Token上下文丢失）
     */
    @Async
    public void saveToAsset(ImageGenerationRequest request, ImageGenerationResponse response, Long userId) {
        try {
            // AI生成标题
            String title = generateTitle(request.getPrompt());

            // 下载每张图片到本地存储
            for (ImageGenerationResponse.ImageData imageData : response.getData()) {
                String remoteUrl = imageData.getUrl();
                String localUrl;

                try {
                    localUrl = downloadImageToLocal(remoteUrl, userId);
                    log.info("图片已下载到本地: {}", localUrl);
                } catch (Exception e) {
                    log.error("下载图片到本地失败，回退使用远程URL: {}", remoteUrl, e);
                    localUrl = remoteUrl; // 如果下载失败，回退使用远程URL
                }

                Asset asset = Asset.builder()
                        .userId(userId)
                        .type(AssetType.IMAGE.getCode())
                        .title(title)
                        .url(localUrl)
                        .width(imageData.getWidth() != null ? imageData.getWidth() : request.getWidth())
                        .height(imageData.getHeight() != null ? imageData.getHeight() : request.getHeight())
                        .model(request.getModel() != null ? request.getModel() : "doubao-seedream")
                        .build();

                assetService.save(asset);
                log.info("保存图片到资产表，userId: {}, title: {}, url: {}", userId, title, localUrl);
            }
        } catch (Exception e) {
            log.error("保存图片到资产表失败", e);
        }
    }

    /**
     * 下载远程图片到本地存储
     *
     * @param remoteUrl 远程图片URL
     * @param userId    用户ID
     * @return 本地访问URL
     */
    private String downloadImageToLocal(String remoteUrl, Long userId) throws Exception {
        log.info("开始下载图片到本地，remoteUrl: {}, userId: {}", remoteUrl, userId);

        // 构建本地存储路径: basePath/images/userId/yyyyMM/
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        Path targetPath = Paths.get(basePath, "images", String.valueOf(userId), datePath);
        Files.createDirectories(targetPath);

        // 根据远程URL的扩展名或默认使用.png生成唯一文件名
        String extension = ".png";
        String lowerUrl = remoteUrl.toLowerCase();
        if (lowerUrl.contains(".jpg") || lowerUrl.contains(".jpeg")) {
            extension = ".jpg";
        } else if (lowerUrl.contains(".webp")) {
            extension = ".webp";
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
        Path localFilePath = targetPath.resolve(fileName);

        // 下载远程图片
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30000);
        factory.setReadTimeout(60000);

        RestTemplate restTemplate = new RestTemplate(factory);
        ResponseEntity<byte[]> resp = restTemplate.exchange(
                URI.create(remoteUrl),
                HttpMethod.GET,
                new HttpEntity<>(new HttpHeaders()),
                byte[].class
        );

        if (resp.getStatusCode() == HttpStatus.OK && resp.getBody() != null) {
            Files.write(localFilePath, resp.getBody());
            log.info("图片下载成功，大小: {} bytes, 保存到: {}", resp.getBody().length, localFilePath);

            // 构建本地访问URL: /api/file/images/userId/yyyyMM/fileName
            String relativePath = String.format("images/%s/%s/%s", userId, datePath, fileName);
            return urlPrefix + "/" + relativePath;
        } else {
            throw new RuntimeException("下载图片失败，HTTP状态码: " + resp.getStatusCode());
        }
    }

    /**
     * AI生成标题（总结用户输入）
     */
    private String generateTitle(String prompt) {
        try {
            String summaryPrompt = "请用简洁的语言（10个字以内）为以下图片描述生成一个标题，不要加标点符号：\n" + prompt;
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
}
