package com.zy.aiIntelligent.domain.asset.services;

import com.zy.aiIntelligent.domain.asset.entities.Asset;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 视频资产测试用例
 * 用于将生成的视频添加到admin用户的资产表
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@Slf4j
@SpringBootTest
class VideoAssetTest {

    @Autowired
    private AssetService assetService;

    /**
     * 将冰红茶广告视频添加到admin资产表
     * admin用户ID = 1
     */
    @Test
    void testAddIceTeaVideoToAdminAssets() {
        // admin用户ID
        Long adminUserId = 1L;

        // 视频URL（生成的冰红茶广告）
        String videoUrl = "https://ark-content-generation-cn-beijing.tos-cn-beijing.volces.com/doubao-seedance-1-5-pro/02177481264312600000000000000000000ffffac177e7d709001.mp4?X-Tos-Algorithm=TOS4-HMAC-SHA256&X-Tos-Credential=REDACTED_VOLC_AK%2F20260329%2Fcn-beijing%2Ftos%2Frequest&X-Tos-Date=20260329T193124Z&X-Tos-Expires=86400&X-Tos-Signature=REDACTED&X-Tos-SignedHeaders=host";

        // 创建资产对象
        Asset asset = Asset.builder()
                .userId(adminUserId)
                .type(AssetType.VIDEO.getCode())
                .title("敌敌畏广告")
                .url(videoUrl)
                .width(1280)
                .height(720)
                .model("doubao-seedance-1-5-pro")
                .build();

        // 保存到数据库
        Asset savedAsset = assetService.save(asset);

        log.info("视频已保存到admin资产表");
        log.info("资产ID: {}", savedAsset.getId());
        log.info("用户ID: {}", savedAsset.getUserId());
        log.info("标题: {}", savedAsset.getTitle());
        log.info("类型: {}", savedAsset.getType());
        log.info("分辨率: {}x{}", savedAsset.getWidth(), savedAsset.getHeight());
        log.info("模型: {}", savedAsset.getModel());
        log.info("创建时间: {}", savedAsset.getCreatedAt());
    }

    /**
     * 查询admin的所有视频资产
     */
    @Test
    void testQueryAdminVideoAssets() {
        Long adminUserId = 1L;
        var assets = assetService.getUserAssets(adminUserId, AssetType.VIDEO.getCode(), 0, 20);

        log.info("admin用户共有 {} 个视频资产", assets.size());
        assets.forEach(asset -> {
            log.info(" - ID: {}, 标题: {}, 分辨率: {}x{}, 创建时间: {}",
                    asset.getId(), asset.getTitle(), asset.getWidth(), asset.getHeight(), asset.getCreatedAt());
        });
    }

    /**
     * 查询admin资产统计
     */
    @Test
    void testGetAdminAssetStats() {
        Long adminUserId = 1L;
        Long[] stats = assetService.getUserAssetStats(adminUserId);

        log.info("admin用户资产统计:");
        log.info(" - 文本数量: {}", stats[0]);
        log.info(" - 图片数量: {}", stats[1]);
        log.info(" - 视频数量: {}", stats[2]);
        log.info(" - 音频数量: {}", stats[3]);
    }
}
