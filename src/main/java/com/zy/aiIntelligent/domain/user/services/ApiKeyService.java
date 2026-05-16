package com.zy.aiIntelligent.domain.user.services;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zy.aiIntelligent.domain.auth.service.TokenService;
import com.zy.aiIntelligent.domain.user.entities.ApiKey;
import com.zy.aiIntelligent.domain.user.enums.ApiKeyStatus;
import com.zy.aiIntelligent.domain.user.mapper.ApiKeyMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

/**
 * API密钥服务
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final ApiKeyMapper apiKeyMapper;
    private final TokenService tokenService;

    private static final String KEY_PREFIX = "sk-";
    private static final int KEY_LENGTH = 32;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * 生成随机密钥
     *
     * @return 密钥
     */
    private String generateKey() {
        byte[] keyBytes = new byte[KEY_LENGTH];
        SECURE_RANDOM.nextBytes(keyBytes);
        return KEY_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(keyBytes);
    }

    /**
     * 创建API密钥
     *
     * @param name     密钥名称
     * @param scopes   权限范围
     * @param expiresAt 过期时间（可选）
     * @return 创建的密钥信息
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiKey createApiKey(String name, String scopes, LocalDateTime expiresAt) {
        Long userId = tokenService.getUserId();

        // 生成密钥
        String accessKey = generateKey();
        String keySuffix = accessKey.substring(accessKey.length() - 8);

        ApiKey apiKey = ApiKey.builder()
                .userId(userId)
                .name(name)
                .accessKey(accessKey)
                .keySuffix(keySuffix)
                .scopes(scopes != null ? scopes : "all")
                .expiresAt(expiresAt)
                .lastUsedAt(null)
                .usageCount(0)
                .status(ApiKeyStatus.ACTIVE.getCode())
                .deleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        apiKeyMapper.insert(apiKey);
        log.info("创建API密钥成功，userId: {}, keyId: {}", userId, apiKey.getId());

        return apiKey;
    }

    /**
     * 获取用户的所有API密钥
     *
     * @return 密钥列表
     */
    public List<ApiKey> getUserApiKeys() {
        Long userId = tokenService.getUserId();
        return apiKeyMapper.selectByUserId(userId);
    }

    /**
     * 删除API密钥
     *
     * @param keyId 密钥ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteApiKey(Long keyId) {
        Long userId = tokenService.getUserId();

        ApiKey apiKey = apiKeyMapper.selectById(keyId);
        if (apiKey == null) {
            throw new IllegalArgumentException("API密钥不存在");
        }

        if (!apiKey.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权删除此密钥");
        }

        apiKeyMapper.deleteById(keyId);
        log.info("删除API密钥成功，keyId: {}", keyId);
    }

    /**
     * 禁用API密钥
     *
     * @param keyId 密钥ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void disableApiKey(Long keyId) {
        ApiKey apiKey = getApiKeyById(keyId);
        apiKey.setStatus(ApiKeyStatus.DISABLED.getCode());
        apiKeyMapper.updateById(apiKey);
        log.info("禁用API密钥成功，keyId: {}", keyId);
    }

    /**
     * 启用API密钥
     *
     * @param keyId 密钥ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void enableApiKey(Long keyId) {
        ApiKey apiKey = getApiKeyById(keyId);
        apiKey.setStatus(ApiKeyStatus.ACTIVE.getCode());
        apiKeyMapper.updateById(apiKey);
        log.info("启用API密钥成功，keyId: {}", keyId);
    }

    /**
     * 验证API密钥
     *
     * @param accessKey 密钥
     * @return 密钥信息
     */
    public ApiKey validateApiKey(String accessKey) {
        ApiKey apiKey = apiKeyMapper.selectByAccessKey(accessKey);

        if (apiKey == null) {
            throw new IllegalArgumentException("无效的API密钥");
        }

        if (ApiKeyStatus.DISABLED.getCode().equals(apiKey.getStatus())) {
            throw new IllegalArgumentException("API密钥已被禁用");
        }

        // 检查是否过期
        if (apiKey.getExpiresAt() != null && apiKey.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("API密钥已过期");
        }

        // 更新最后使用时间
        apiKeyMapper.updateLastUsedAt(apiKey.getId(), LocalDateTime.now());

        return apiKey;
    }

    /**
     * 根据ID获取API密钥
     *
     * @param keyId 密钥ID
     * @return 密钥信息
     */
    private ApiKey getApiKeyById(Long keyId) {
        ApiKey apiKey = apiKeyMapper.selectById(keyId);
        if (apiKey == null) {
            throw new IllegalArgumentException("API密钥不存在");
        }
        return apiKey;
    }
}
