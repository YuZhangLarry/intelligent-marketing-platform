package com.zy.aiIntelligent.domain.asset.services;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.asset.entities.Asset;
import com.zy.aiIntelligent.domain.asset.enums.AssetStatus;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import com.zy.aiIntelligent.domain.asset.mapper.AssetMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI资产服务
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetMapper assetMapper;

    /**
     * 根据ID查询资产
     *
     * @param id 资产ID
     * @return 资产
     */
    public Asset getById(Long id) {
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new IllegalArgumentException("资产不存在");
        }
        return asset;
    }

    /**
     * 根据任务ID查询资产
     *
     * @param taskId 任务ID
     * @return 资产
     */
    public Asset getByTaskId(String taskId) {
        return assetMapper.selectByTaskId(taskId);
    }

    /**
     * 创建资产（生成中状态）
     *
     * @param userId    用户ID
     * @param type      资产类型
     * @param title     标题
     * @param content   内容描述
     * @param model     使用的模型
     * @param taskId    任务ID
     * @param params    生成参数
     * @return 资产
     */
    @Transactional(rollbackFor = Exception.class)
    public Asset createAsset(Long userId, AssetType type, String title, String content,
                             String model, String taskId, String params) {
        LocalDateTime now = LocalDateTime.now();
        Asset asset = Asset.builder()
                .userId(userId)
                .type(type.getCode())
                .title(title)
                .content(content)
                .model(model)
                .taskId(taskId)
                .generateParams(params)
                .status(AssetStatus.GENERATING.getCode())
                .deleted(false)
                .createdAt(now)
                .updatedAt(now)
                .build();
        assetMapper.insert(asset);
        log.info("创建资产，userId: {}, type: {}, taskId: {}", userId, type, taskId);
        return asset;
    }

    /**
     * 更新资产为完成状态
     *
     * @param id           资产ID
     * @param url          资产URL
     * @param thumbnailUrl 缩略图URL
     * @param fileSize     文件大小
     * @param width        宽度
     * @param height       高度
     * @param duration     时长
     * @param tokensUsed   Token消耗量
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeAsset(Long id, String url, String thumbnailUrl, Long fileSize,
                               Integer width, Integer height, Integer duration, Integer tokensUsed) {
        // 先获取资产更新其他字段
        Asset asset = getById(id);
        asset.setUrl(url);
        asset.setThumbnailUrl(thumbnailUrl);
        asset.setFileSize(fileSize);
        asset.setWidth(width);
        asset.setHeight(height);
        asset.setDuration(duration);
        asset.setTokensUsed(tokensUsed);
        asset.setStatus(AssetStatus.COMPLETED.getCode());
        asset.setUpdatedAt(LocalDateTime.now());
        assetMapper.updateById(asset);
        log.info("资产生成完成，id: {}, url: {}", id, url);
    }

    /**
     * 更新资产为失败状态
     *
     * @param id           资产ID
     * @param errorMessage 错误信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void failAsset(Long id, String errorMessage) {
        assetMapper.updateStatus(id, AssetStatus.FAILED.getCode(), null, null, errorMessage, LocalDateTime.now());
        log.info("资产生成失败，id: {}, error: {}", id, errorMessage);
    }

    /**
     * 分页查询用户资产
     *
     * @param userId 用户ID
     * @param type   资产类型（可选）
     * @param page   页码
     * @param size   每页大小
     * @return 资产列表
     */
    public List<Asset> getUserAssets(Long userId, Integer type, int page, int size) {
        LambdaQueryWrapper<Asset> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Asset::getUserId, userId);
        if (type != null) {
            wrapper.eq(Asset::getType, type);
        }
        wrapper.orderByDesc(Asset::getCreatedAt);

        Page<Asset> pageResult = assetMapper.selectPage(new Page<>(page, size), wrapper);
        return pageResult.getRecords();
    }

    /**
     * 统计用户资产数量
     *
     * @param userId 用户ID
     * @param type   资产类型（可选）
     * @return 数量
     */
    public Long countUserAssets(Long userId, Integer type) {
        LambdaQueryWrapper<Asset> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Asset::getUserId, userId);
        if (type != null) {
            wrapper.eq(Asset::getType, type);
        }
        return assetMapper.selectCount(wrapper);
    }

    /**
     * 删除资产
     *
     * @param id     资产ID
     * @param userId 用户ID（用于权限验证）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteAsset(Long id, Long userId) {
        Asset asset = getById(id);
        if (!asset.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权删除该资产");
        }
        assetMapper.deleteById(id);
        log.info("删除资产，id: {}, userId: {}", id, userId);
    }

    /**
     * 批量删除资产
     *
     * @param userId   用户ID
     * @param assetIds 资产ID列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteAssets(Long userId, List<Long> assetIds) {
        assetMapper.batchDeleteByIds(userId, assetIds, LocalDateTime.now());
        log.info("批量删除资产，userId: {}, count: {}", userId, assetIds.size());
    }

    /**
     * 更新资产信息
     *
     * @param id     资产ID
     * @param userId 用户ID
     * @param title  标题
     * @param content 内容
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAsset(Long id, Long userId, String title, String content) {
        Asset asset = getById(id);
        if (!asset.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权修改该资产");
        }
        asset.setTitle(title);
        asset.setContent(content);
        asset.setUpdatedAt(LocalDateTime.now());
        assetMapper.updateById(asset);
        log.info("更新资产信息，id: {}, title: {}", id, title);
    }

    /**
     * 获取用户资产统计
     *
     * @param userId 用户ID
     * @return 统计信息 [文本数量, 图片数量, 视频数量, 音频数量]
     */
    public Long[] getUserAssetStats(Long userId) {
        Long textCount = countUserAssets(userId, AssetType.TEXT.getCode());
        Long imageCount = countUserAssets(userId, AssetType.IMAGE.getCode());
        Long videoCount = countUserAssets(userId, AssetType.VIDEO.getCode());
        Long audioCount = countUserAssets(userId, AssetType.AUDIO.getCode());
        return new Long[]{textCount, imageCount, videoCount, audioCount};
    }

    /**
     * 根据URL查询资产
     *
     * @param url 资产URL
     * @return 资产
     */
    public Asset getByUrl(String url) {
        LambdaQueryWrapper<Asset> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Asset::getUrl, url);
        return assetMapper.selectOne(wrapper);
    }

    /**
     * 保存资产
     *
     * @param asset 资产
     * @return 保存后的资产
     */
    @Transactional(rollbackFor = Exception.class)
    public Asset save(Asset asset) {
        if (asset.getId() == null) {
            asset.setCreatedAt(LocalDateTime.now());
            asset.setUpdatedAt(LocalDateTime.now());
            assetMapper.insert(asset);
        } else {
            asset.setUpdatedAt(LocalDateTime.now());
            assetMapper.updateById(asset);
        }
        return asset;
    }
}
