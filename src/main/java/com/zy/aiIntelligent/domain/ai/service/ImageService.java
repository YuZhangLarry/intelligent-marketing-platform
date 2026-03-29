package com.zy.aiIntelligent.domain.ai.service;

import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zy.aiIntelligent.domain.asset.entities.Asset;
import com.zy.aiIntelligent.domain.asset.enums.AssetStatus;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import com.zy.aiIntelligent.domain.asset.services.AssetService;
import com.zy.aiIntelligent.infrastructure.ai.image.ImageGenerationRequest;
import com.zy.aiIntelligent.infrastructure.ai.image.ImageGenerationResponse;
import com.zy.aiIntelligent.infrastructure.ai.image.VolcengineImageService;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 文生图业务服务
 *
 * @author: Larry
 * @Date: 2026/03/04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImageService {

    private final VolcengineImageService volcengineImageService;
    private final AssetService assetService;
    private final ObjectMapper objectMapper;

    /**
     * 生成图片
     *
     * @param request 文生图请求参数
     * @return 生成的图片URL列表
     */
    public ImageGenerationResponse generateImage(ImageGenerationRequest request) {
        // 参数校验
        validateRequest(request);

        // 调用火山引擎服务生成图片
        ImageGenerationResponse response = volcengineImageService.generateImage(request);

        log.info("图片生成完成，count: {}", response.getData() != null ? response.getData().size() : 0);

        // 异步保存到资产表
        if (response.getData() != null && !response.getData().isEmpty()) {
            saveToAsset(request, response);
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

        if (request.getPromptWeight() != null && (request.getPromptWeight() < 1.0 || request.getPromptWeight() > 20.0)) {
            throw new IllegalArgumentException("提示词权重必须在1.0-20.0之间");
        }
    }

    /**
     * 异步保存生成的图片到资产表
     */
    @Async
    public void saveToAsset(ImageGenerationRequest request, ImageGenerationResponse response) {
        try {
            // 获取当前用户ID
            Long userId = null;
            try {
                if (StpUtil.isLogin()) {
                    userId = StpUtil.getLoginIdAsLong();
                }
            } catch (Exception e) {
                log.warn("获取用户ID失败，跳过保存资产", e);
                return;
            }

            // 构建生成参数JSON
            Map<String, Object> params = new HashMap<>();
            params.put("prompt", request.getPrompt());
            params.put("negativePrompt", request.getNegativePrompt());
            params.put("width", request.getWidth());
            params.put("height", request.getHeight());
            params.put("style", request.getStyle());
            params.put("aspectRatio", request.getAspectRatio());
            params.put("mode", request.getMode());
            String paramsJson = objectMapper.writeValueAsString(params);

            // 保存每张生成的图片
            for (ImageGenerationResponse.ImageData imageData : response.getData()) {
                Asset asset = Asset.builder()
                        .userId(userId)
                        .type(AssetType.IMAGE.getCode())
                        .title(request.getPrompt() != null ?
                                (request.getPrompt().length() > 50 ? request.getPrompt().substring(0, 50) + "..." : request.getPrompt()) :
                                "AI生成图片")
                        .content(request.getPrompt())
                        .url(imageData.getUrl())
                        .thumbnailUrl(imageData.getUrl()) // 使用原图作为缩略图
                        .width(imageData.getWidth() != null ? imageData.getWidth() : request.getWidth())
                        .height(imageData.getHeight() != null ? imageData.getHeight() : request.getHeight())
                        .generateParams(paramsJson)
                        .model(request.getModel() != null ? request.getModel() : "doubao-seedream")
                        .tokensUsed(response.getUsage() != null ? response.getUsage().getTotalTokens() : null)
                        .status(AssetStatus.COMPLETED.getCode())
                        .build();

                assetService.save(asset);
                log.info("保存图片到资产表，userId: {}, url: {}", userId, imageData.getUrl());
            }
        } catch (Exception e) {
            log.error("保存图片到资产表失败", e);
        }
    }
}
