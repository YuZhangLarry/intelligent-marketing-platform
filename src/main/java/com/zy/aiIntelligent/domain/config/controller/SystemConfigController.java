package com.zy.aiIntelligent.domain.config.controller;

import com.zy.aiIntelligent.domain.config.entities.SystemConfig;
import com.zy.aiIntelligent.domain.config.service.SystemConfigService;
import com.zy.aiIntelligent.domain.config.vo.SystemConfigVO;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统配置控制器（公开接口）
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    /**
     * 获取公开配置列表
     *
     * @return 公开配置列表
     */
    @GetMapping("/public")
    public Result<List<SystemConfigVO>> getPublicConfigs() {
        return Result.success(systemConfigService.getPublicConfigs());
    }

    /**
     * 获取公开配置（按分组）
     *
     * @return 按分组组织的配置Map
     */
    @GetMapping("/public/grouped")
    public Result<Map<String, List<SystemConfigVO>>> getPublicConfigsGrouped() {
        return Result.success(systemConfigService.getPublicConfigsGrouped());
    }

    /**
     * 获取积分配置
     *
     * @return 积分配置列表
     */
    @GetMapping("/points")
    public Result<Map<String, String>> getPointsConfig() {
        return Result.success(systemConfigService.getGroupAsMap("POINTS"));
    }

    /**
     * 获取充值配置
     *
     * @return 充值配置列表
     */
    @GetMapping("/recharge")
    public Result<List<SystemConfigVO>> getRechargeConfig() {
        return Result.success(systemConfigService.getByGroup("RECHARGE"));
    }

    /**
     * 获取AI功能配置
     *
     * @return AI配置列表
     */
    @GetMapping("/ai")
    public Result<Map<String, String>> getAiConfig() {
        return Result.success(systemConfigService.getGroupAsMap("AI"));
    }

    /**
     * 获取系统配置（站点名称、描述等）
     *
     * @return 系统配置Map
     */
    @GetMapping("/system")
    public Result<Map<String, String>> getSystemConfig() {
        return Result.success(systemConfigService.getGroupAsMap("SYSTEM"));
    }
}
