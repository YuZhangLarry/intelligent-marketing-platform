package com.zy.aiIntelligent.domain.asset.services;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.asset.entities.Asset;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import com.zy.aiIntelligent.domain.asset.mapper.AssetMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI资产服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetMapper assetMapper;

    /**
     * 根据ID查询资产
     */
    public Asset getById(Long id) {
        return assetMapper.selectById(id);
    }

    /**
     * 根据URL查询资产
     */
    public Asset getByUrl(String url) {
        LambdaQueryWrapper<Asset> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Asset::getUrl, url);
        return assetMapper.selectOne(wrapper);
    }

    /**
     * 分页查询用户资产
     */
    public List<Asset> getUserAssets(Long userId, Integer type, int page, int size) {
        LambdaQueryWrapper<Asset> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Asset::getUserId, userId);
        if (type != null) {
            wrapper.eq(Asset::getType, type);
        }
        wrapper.orderByDesc(Asset::getCreatedAt);
        wrapper.last("LIMIT " + size + " OFFSET " + (page * size));
        return assetMapper.selectList(wrapper);
    }

    /**
     * 获取用户资产统计 [文本数量, 图片数量, 视频数量, 音频数量]
     */
    public Long[] getUserAssetStats(Long userId) {
        LambdaQueryWrapper<Asset> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Asset::getUserId, userId);

        Long textCount = assetMapper.selectCount(wrapper.eq(Asset::getType, 1));
        Long imageCount = assetMapper.selectCount(new LambdaQueryWrapper<Asset>()
                .eq(Asset::getUserId, userId).eq(Asset::getType, 2));
        Long videoCount = assetMapper.selectCount(new LambdaQueryWrapper<Asset>()
                .eq(Asset::getUserId, userId).eq(Asset::getType, 3));
        Long audioCount = assetMapper.selectCount(new LambdaQueryWrapper<Asset>()
                .eq(Asset::getUserId, userId).eq(Asset::getType, 4));

        return new Long[]{textCount, imageCount, videoCount, audioCount};
    }

    /**
     * 更新资产信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAsset(Long id, Long userId, String title) {
        Asset asset = getById(id);
        if (asset == null) {
            throw new IllegalArgumentException("资产不存在");
        }
        if (!asset.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权修改该资产");
        }
        asset.setTitle(title);
        assetMapper.updateById(asset);
        log.info("更新资产，id: {}, userId: {}, title: {}", id, userId, title);
    }

    /**
     * 批量删除资产
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteAssets(Long userId, List<Long> assetIds) {
        if (assetIds == null || assetIds.isEmpty()) {
            return;
        }
        for (Long id : assetIds) {
            deleteAsset(id, userId);
        }
        log.info("批量删除资产，userId: {}, count: {}", userId, assetIds.size());
    }

    /**
     * 统计用户资产数量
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
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteAsset(Long id, Long userId) {
        Asset asset = getById(id);
        if (asset != null && !asset.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权删除该资产");
        }
        assetMapper.deleteById(id);
        log.info("删除资产，id: {}, userId: {}", id, userId);
    }

    /**
     * 分页查询所有资产（管理端，无userId限制）
     */
    public Page<Asset> pageAllAssets(int page, int size, String keyword, Integer type, Long userId) {
        LambdaQueryWrapper<Asset> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Asset::getTitle, keyword);
        }
        if (type != null) {
            wrapper.eq(Asset::getType, type);
        }
        if (userId != null) {
            wrapper.eq(Asset::getUserId, userId);
        }
        wrapper.orderByDesc(Asset::getCreatedAt);
        return assetMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 全局资产统计
     */
    public Map<String, Long> getAllAssetStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", assetMapper.selectCount(new LambdaQueryWrapper<>()));
        stats.put("image", assetMapper.selectCount(new LambdaQueryWrapper<Asset>().eq(Asset::getType, 2)));
        stats.put("video", assetMapper.selectCount(new LambdaQueryWrapper<Asset>().eq(Asset::getType, 3)));
        return stats;
    }

    /**
     * 管理员删除资产（无权限校验）
     */
    @Transactional(rollbackFor = Exception.class)
    public void adminDeleteAsset(Long id) {
        assetMapper.deleteById(id);
        log.info("管理员删除资产，id: {}", id);
    }

    /**
     * 管理员批量删除资产
     */
    @Transactional(rollbackFor = Exception.class)
    public void adminBatchDeleteAssets(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        assetMapper.deleteBatchIds(ids);
        log.info("管理员批量删除资产，count: {}", ids.size());
    }

    /**
     * 保存资产
     */
    @Transactional(rollbackFor = Exception.class)
    public Asset save(Asset asset) {
        if (asset.getId() == null) {
            assetMapper.insert(asset);
        } else {
            assetMapper.updateById(asset);
        }
        return asset;
    }
}
