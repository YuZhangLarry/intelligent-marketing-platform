package com.zy.aiIntelligent.domain.ai.service;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.zy.aiIntelligent.domain.asset.entities.Asset;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import com.zy.aiIntelligent.domain.asset.services.AssetService;
import com.zy.aiIntelligent.infrastructure.ai.image.ImageGenerationRequest;
import com.zy.aiIntelligent.infrastructure.ai.image.ImageGenerationResponse;
import com.zy.aiIntelligent.infrastructure.ai.image.VolcengineImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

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

    /**
     * 生成图片
     */
    public ImageGenerationResponse generateImage(ImageGenerationRequest request) {
        validateRequest(request);
        ImageGenerationResponse response = volcengineImageService.generateImage(request);
        log.info("图片生成完成，count: {}", response.getData() != null ? response.getData().size() : 0);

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
    }

    /**
     * 异步保存生成的图片到资产表
     */
    @Async
    public void saveToAsset(ImageGenerationRequest request, ImageGenerationResponse response) {
        try {
            Long userId = null;
            try {
                if (StpUtil.isLogin()) {
                    userId = StpUtil.getLoginIdAsLong();
                }
            } catch (Exception e) {
                log.warn("获取用户ID失败，跳过保存资产", e);
                return;
            }

            // AI生成标题
            String title = generateTitle(request.getPrompt());

            // 保存每张生成的图片
            for (ImageGenerationResponse.ImageData imageData : response.getData()) {
                Asset asset = Asset.builder()
                        .userId(userId)
                        .type(AssetType.IMAGE.getCode())
                        .title(title)
                        .url(imageData.getUrl())
                        .width(imageData.getWidth() != null ? imageData.getWidth() : request.getWidth())
                        .height(imageData.getHeight() != null ? imageData.getHeight() : request.getHeight())
                        .model(request.getModel() != null ? request.getModel() : "doubao-seedream")
                        .build();

                assetService.save(asset);
                log.info("保存图片到资产表，userId: {}, title: {}", userId, title);
            }
        } catch (Exception e) {
            log.error("保存图片到资产表失败", e);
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
