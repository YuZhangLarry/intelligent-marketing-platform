package com.zy.aiIntelligent.domain.asset.controller;

import com.zy.aiIntelligent.domain.auth.service.TokenService;
import com.zy.aiIntelligent.domain.asset.entities.Asset;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import com.zy.aiIntelligent.domain.asset.services.AssetService;
import com.zy.aiIntelligent.domain.asset.vo.AssetVO;
import com.zy.aiIntelligent.shared.result.PageResult;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AI资产控制器
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@RestController
@RequestMapping("/api/asset")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;
    private final TokenService tokenService;

    /**
     * 分页查询当前用户资产
     *
     * @param type 资产类型（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 资产列表
     */
    @GetMapping("/my")
    public Result<PageResult<AssetVO>> getMyAssets(
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Long userId = tokenService.getUserId();
        log.info("查询用户资产，userId: {}, type: {}, page: {}", userId, type, page);

        List<Asset> assets = assetService.getUserAssets(userId, type, page, size);
        Long total = assetService.countUserAssets(userId, type);

        List<AssetVO> voList = assets.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return Result.success(new PageResult<>(voList, total, page, size));
    }

    /**
     * 根据ID查询资产详情
     *
     * @param id 资产ID
     * @return 资产详情
     */
    @GetMapping("/{id}")
    public Result<AssetVO> getAssetById(@PathVariable Long id) {
        Long userId = tokenService.getUserId();
        Asset asset = assetService.getById(id);
        if (!asset.getUserId().equals(userId)) {
            return Result.error("无权访问该资产");
        }
        return Result.success(convertToVO(asset));
    }

    /**
     * 获取资产统计
     *
     * @return 统计信息 [文本数量, 图片数量, 视频数量, 音频数量]
     */
    @GetMapping("/stats")
    public Result<Long[]> getAssetStats() {
        Long userId = tokenService.getUserId();
        Long[] stats = assetService.getUserAssetStats(userId);
        return Result.success(stats);
    }

    /**
     * 更新资产信息
     *
     * @param id      资产ID
     * @param title   标题
     * @param content 内容
     * @return 成功响应
     */
    @PutMapping("/{id}")
    public Result<Void> updateAsset(@PathVariable Long id,
                                     @RequestParam String title,
                                     @RequestParam(required = false) String content) {
        Long userId = tokenService.getUserId();
        assetService.updateAsset(id, userId, title, content);
        return Result.success();
    }

    /**
     * 删除资产
     *
     * @param id 资产ID
     * @return 成功响应
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteAsset(@PathVariable Long id) {
        Long userId = tokenService.getUserId();
        assetService.deleteAsset(id, userId);
        return Result.success();
    }

    /**
     * 批量删除资产
     *
     * @param assetIds 资产ID列表
     * @return 成功响应
     */
    @DeleteMapping("/batch")
    public Result<Void> batchDeleteAssets(@RequestBody List<Long> assetIds) {
        Long userId = tokenService.getUserId();
        assetService.batchDeleteAssets(userId, assetIds);
        return Result.success();
    }

    /**
     * 转换为VO
     *
     * @param asset 资产实体
     * @return 资产VO
     */
    private AssetVO convertToVO(Asset asset) {
        return AssetVO.builder()
                .id(asset.getId())
                .userId(asset.getUserId())
                .type(asset.getType())
                .typeDesc(asset.getTypeEnum() != null ? asset.getTypeEnum().getDescription() : "")
                .title(asset.getTitle())
                .content(asset.getContent())
                .url(asset.getUrl())
                .thumbnailUrl(asset.getThumbnailUrl())
                .fileSize(asset.getFileSize())
                .width(asset.getWidth())
                .height(asset.getHeight())
                .duration(asset.getDuration())
                .model(asset.getModel())
                .tokensUsed(asset.getTokensUsed())
                .status(asset.getStatus())
                .statusDesc(asset.getStatusEnum() != null ? asset.getStatusEnum().getDescription() : "")
                .errorMessage(asset.getErrorMessage())
                .createdAt(asset.getCreatedAt())
                .build();
    }
}
