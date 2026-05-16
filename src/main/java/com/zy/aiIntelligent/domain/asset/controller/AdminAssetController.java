package com.zy.aiIntelligent.domain.asset.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.asset.entities.Asset;
import com.zy.aiIntelligent.domain.asset.services.AssetService;
import com.zy.aiIntelligent.domain.asset.vo.AssetVO;
import com.zy.aiIntelligent.domain.user.entities.User;
import com.zy.aiIntelligent.domain.user.mapper.UserMapper;
import com.zy.aiIntelligent.shared.result.PageResult;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理端资产控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/asset")
@SaCheckRole("ROLE_ADMIN")
@RequiredArgsConstructor
public class AdminAssetController {

    private final AssetService assetService;
    private final UserMapper userMapper;

    /**
     * 分页查询所有资产
     */
    @GetMapping("/page")
    public Result<PageResult<AssetVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Long userId) {

        Page<Asset> assetPage = assetService.pageAllAssets(page, size, keyword, type, userId);

        List<AssetVO> voList = assetPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return Result.success(PageResult.of(voList, assetPage.getTotal(), page, size));
    }

    /**
     * 资产统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Long>> getStats() {
        return Result.success(assetService.getAllAssetStats());
    }

    /**
     * 资产详情
     */
    @GetMapping("/{id}")
    public Result<AssetVO> getById(@PathVariable Long id) {
        Asset asset = assetService.getById(id);
        if (asset == null) {
            return Result.error("资产不存在");
        }
        return Result.success(convertToVO(asset));
    }

    /**
     * 管理员删除资产
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteAsset(@PathVariable Long id) {
        assetService.adminDeleteAsset(id);
        return Result.success();
    }

    /**
     * 批量删除资产
     */
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        assetService.adminBatchDeleteAssets(ids);
        return Result.success();
    }

    private AssetVO convertToVO(Asset asset) {
        AssetVO vo = AssetVO.builder()
                .id(asset.getId())
                .userId(asset.getUserId())
                .type(asset.getType())
                .typeDesc(asset.getTypeEnum() != null ? asset.getTypeEnum().getDescription() : "")
                .title(asset.getTitle())
                .url(asset.getUrl())
                .thumbnailUrl(asset.getThumbnailUrl())
                .fileSize(asset.getFileSize())
                .duration(asset.getDuration())
                .width(asset.getWidth())
                .height(asset.getHeight())
                .model(asset.getModel())
                .createdAt(asset.getCreatedAt())
                .build();

        // 关联查询用户信息
        if (asset.getUserId() != null) {
            User user = userMapper.selectById(asset.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setNickname(user.getNickname());
            }
        }

        return vo;
    }
}
