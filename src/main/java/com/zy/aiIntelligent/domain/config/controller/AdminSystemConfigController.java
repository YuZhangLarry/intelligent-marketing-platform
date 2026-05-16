package com.zy.aiIntelligent.domain.config.controller;

import com.zy.aiIntelligent.domain.config.entities.SystemConfig;
import com.zy.aiIntelligent.domain.config.service.SystemConfigService;
import com.zy.aiIntelligent.domain.config.vo.ConfigUpdateRequest;
import com.zy.aiIntelligent.domain.config.vo.SystemConfigVO;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import cn.dev33.satoken.annotation.SaCheckRole;
import jakarta.validation.Valid;
import java.util.List;

/**
 * 系统配置管理控制器（管理员）
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@RestController
@RequestMapping("/api/admin/config")
@SaCheckRole("ROLE_ADMIN")
@RequiredArgsConstructor
public class AdminSystemConfigController {

    private final SystemConfigService systemConfigService;

    /**
     * 获取所有配置
     *
     * @return 所有配置列表
     */
    @GetMapping
    public Result<List<SystemConfigVO>> getAllConfigs() {
        return Result.success(systemConfigService.getAllConfigs());
    }

    /**
     * 根据分组获取配置
     *
     * @param configGroup 配置分组
     * @return 配置列表
     */
    @GetMapping("/group/{configGroup}")
    public Result<List<SystemConfigVO>> getConfigsByGroup(@PathVariable String configGroup) {
        return Result.success(systemConfigService.getConfigsByGroup(configGroup));
    }

    /**
     * 获取单个配置
     *
     * @param configKey 配置键
     * @return 配置信息
     */
    @GetMapping("/{configKey}")
    public Result<SystemConfigVO> getConfig(@PathVariable String configKey) {
        SystemConfig config = systemConfigService.getByKey(configKey);
        if (config == null) {
            return Result.error("配置不存在");
        }
        return Result.success(convertToVO(config));
    }

    /**
     * 转换为VO
     */
    private SystemConfigVO convertToVO(SystemConfig config) {
        return SystemConfigVO.builder()
                .id(config.getId())
                .configKey(config.getConfigKey())
                .configValue(config.getConfigValue())
                .configType(config.getConfigType())
                .configGroup(config.getConfigGroup())
                .configName(config.getConfigName())
                .configDesc(config.getConfigDesc())
                .isPublic(config.getIsPublic())
                .sortOrder(config.getSortOrder())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .build();
    }

    /**
     * 更新配置值
     *
     * @param request 更新请求
     * @return 操作结果
     */
    @PutMapping
    public Result<Void> updateConfig(@Valid @RequestBody ConfigUpdateRequest request) {
        systemConfigService.updateValue(request.getConfigKey(), request.getConfigValue());
        return Result.success();
    }

    /**
     * 批量更新配置
     *
     * @param requests 更新请求列表
     * @return 操作结果
     */
    @PutMapping("/batch")
    public Result<Void> batchUpdateConfig(@Valid @RequestBody List<ConfigUpdateRequest> requests) {
        for (ConfigUpdateRequest request : requests) {
            systemConfigService.updateValue(request.getConfigKey(), request.getConfigValue());
        }
        return Result.success();
    }

    /**
     * 创建新配置
     *
     * @param config 配置信息
     * @return 操作结果
     */
    @PostMapping
    public Result<Void> createConfig(@RequestBody SystemConfig config) {
        systemConfigService.createConfig(config);
        return Result.success();
    }

    /**
     * 删除配置
     *
     * @param configKey 配置键
     * @return 操作结果
     */
    @DeleteMapping("/{configKey}")
    public Result<Void> deleteConfig(@PathVariable String configKey) {
        systemConfigService.deleteConfig(configKey);
        return Result.success();
    }

    /**
     * 根据分组获取所有配置键值对
     *
     * @param configGroup 配置分组
     * @return 配置Map
     */
    @GetMapping("/map/{configGroup}")
    public Result<java.util.Map<String, String>> getGroupAsMap(@PathVariable String configGroup) {
        return Result.success(systemConfigService.getGroupAsMap(configGroup));
    }
}
