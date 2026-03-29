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

import java.util.List;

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
     * 分页查询用户资产
     */
    public Page<Asset> getUserAssets(Long userId, Integer type, int page, int size) {
        LambdaQueryWrapper<Asset> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Asset::getUserId, userId);
        if (type != null) {
            wrapper.eq(Asset::getType, type);
        }
        wrapper.orderByDesc(Asset::getCreatedAt);
        return assetMapper.selectPage(new Page<>(page, size), wrapper);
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
