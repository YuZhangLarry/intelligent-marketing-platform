package com.zy.aiIntelligent.domain.user.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.zy.aiIntelligent.domain.user.entities.ApiKey;
import com.zy.aiIntelligent.domain.user.enums.ApiKeyStatus;
import com.zy.aiIntelligent.domain.user.services.ApiKeyService;
import com.zy.aiIntelligent.domain.user.vo.ApiKeyVO;
import com.zy.aiIntelligent.shared.result.Result;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * API密钥管理控制器（管理员）
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/apikey")
@RequiredArgsConstructor
public class AdminApiKeyController {

    private final ApiKeyService apiKeyService;

    /**
     * 创建API密钥
     *
     * @param cmd 创建命令
     * @return 密钥信息
     */
    @PostMapping("/create")
    @SaCheckRole("ROLE_ADMIN")
    public Result<ApiKeyVO> createApiKey(@Valid @RequestBody CreateApiKeyCmd cmd) {
        log.info("创建API密钥，name: {}", cmd.getName());

        // 计算过期时间
        LocalDateTime expiresAt = null;
        if (cmd.getExpireDays() != null && cmd.getExpireDays() > 0) {
            expiresAt = LocalDateTime.now().plusDays(cmd.getExpireDays());
        }

        ApiKey apiKey = apiKeyService.createApiKey(cmd.getName(), cmd.getScopes(), expiresAt);
        return Result.success(convertToVO(apiKey, true));
    }

    /**
     * 获取所有API密钥列表
     *
     * @return 密钥列表
     */
    @GetMapping("/list")
    @SaCheckRole("ROLE_ADMIN")
    public Result<List<ApiKeyVO>> listApiKeys() {
        List<ApiKey> apiKeys = apiKeyService.getUserApiKeys();
        List<ApiKeyVO> voList = apiKeys.stream()
                .map(apiKey -> convertToVO(apiKey, false))
                .collect(Collectors.toList());
        return Result.success(voList);
    }

    /**
     * 删除API密钥
     *
     * @param keyId 密钥ID
     * @return 成功响应
     */
    @DeleteMapping("/{keyId}")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Void> deleteApiKey(@PathVariable Long keyId) {
        log.info("删除API密钥，keyId: {}", keyId);
        apiKeyService.deleteApiKey(keyId);
        return Result.success();
    }

    /**
     * 禁用API密钥
     *
     * @param keyId 密钥ID
     * @return 成功响应
     */
    @PutMapping("/{keyId}/disable")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Void> disableApiKey(@PathVariable Long keyId) {
        log.info("禁用API密钥，keyId: {}", keyId);
        apiKeyService.disableApiKey(keyId);
        return Result.success();
    }

    /**
     * 启用API密钥
     *
     * @param keyId 密钥ID
     * @return 成功响应
     */
    @PutMapping("/{keyId}/enable")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Void> enableApiKey(@PathVariable Long keyId) {
        log.info("启用API密钥，keyId: {}", keyId);
        apiKeyService.enableApiKey(keyId);
        return Result.success();
    }

    /**
     * 转换为VO
     *
     * @param apiKey 密钥实体
     * @param includeFullKey 是否包含完整密钥
     * @return 密钥VO
     */
    private ApiKeyVO convertToVO(ApiKey apiKey, boolean includeFullKey) {
        ApiKeyVO.ApiKeyVOBuilder builder = ApiKeyVO.builder()
                .id(apiKey.getId())
                .name(apiKey.getName())
                .keySuffix(apiKey.getKeySuffix())
                .scopes(apiKey.getScopes())
                .expiresAt(apiKey.getExpiresAt())
                .lastUsedAt(apiKey.getLastUsedAt())
                .usageCount(apiKey.getUsageCount())
                .status(apiKey.getStatus())
                .statusDesc(ApiKeyStatus.ACTIVE.getCode().equals(apiKey.getStatus()) ? "启用" : "禁用")
                .createdAt(apiKey.getCreatedAt());

        if (includeFullKey) {
            builder.accessKey(apiKey.getAccessKey());
        }

        return builder.build();
    }

    /**
     * 创建API密钥命令
     */
    @Data
    public static class CreateApiKeyCmd {
        /**
         * 密钥名称
         */
        @NotBlank(message = "密钥名称不能为空")
        private String name;

        /**
         * 权限范围
         */
        private String scopes;

        /**
         * 过期天数（空表示永不过期）
         */
        private Integer expireDays;
    }
}
