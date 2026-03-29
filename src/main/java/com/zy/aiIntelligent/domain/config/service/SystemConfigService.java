package com.zy.aiIntelligent.domain.config.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zy.aiIntelligent.domain.config.entities.SystemConfig;
import com.zy.aiIntelligent.domain.config.mapper.SystemConfigMapper;
import com.zy.aiIntelligent.domain.config.vo.SystemConfigVO;
import com.zy.aiIntelligent.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统配置服务
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemConfigService {

    private final SystemConfigMapper systemConfigMapper;

    /**
     * 根据配置键获取配置
     *
     * @param configKey 配置键
     * @return 配置信息
     */
    @Cacheable(value = "systemConfig", key = "#configKey")
    public SystemConfig getByKey(String configKey) {
        SystemConfig config = systemConfigMapper.selectByConfigKey(configKey);
        if (config == null) {
            log.warn("配置不存在: {}", configKey);
            return null;
        }
        return config;
    }

    /**
     * 根据配置键获取字符串值
     *
     * @param configKey 配置键
     * @return 配置值
     */
    public String getString(String configKey) {
        SystemConfig config = getByKey(configKey);
        return config != null ? config.asString() : null;
    }

    /**
     * 根据配置键获取整数值
     *
     * @param configKey 配置键
     * @return 配置值
     */
    public Integer getInteger(String configKey) {
        SystemConfig config = getByKey(configKey);
        return config != null ? config.asInteger() : null;
    }

    /**
     * 根据配置键获取整数值，带默认值
     *
     * @param configKey    配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    public Integer getInteger(String configKey, Integer defaultValue) {
        Integer value = getInteger(configKey);
        return value != null ? value : defaultValue;
    }

    /**
     * 根据配置键获取长整型值
     *
     * @param configKey 配置键
     * @return 配置值
     */
    public Long getLong(String configKey) {
        SystemConfig config = getByKey(configKey);
        return config != null ? config.asLong() : null;
    }

    /**
     * 根据配置键获取长整型值，带默认值
     *
     * @param configKey    配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    public Long getLong(String configKey, Long defaultValue) {
        Long value = getLong(configKey);
        return value != null ? value : defaultValue;
    }

    /**
     * 根据配置键获取BigDecimal值
     *
     * @param configKey 配置键
     * @return 配置值
     */
    public BigDecimal getDecimal(String configKey) {
        SystemConfig config = getByKey(configKey);
        return config != null ? config.asDecimal() : null;
    }

    /**
     * 根据配置键获取BigDecimal值，带默认值
     *
     * @param configKey    配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    public BigDecimal getDecimal(String configKey, BigDecimal defaultValue) {
        BigDecimal value = getDecimal(configKey);
        return value != null ? value : defaultValue;
    }

    /**
     * 根据配置键获取布尔值
     *
     * @param configKey 配置键
     * @return 配置值
     */
    public Boolean getBoolean(String configKey) {
        SystemConfig config = getByKey(configKey);
        return config != null ? config.asBoolean() : null;
    }

    /**
     * 根据配置键获取布尔值，带默认值
     *
     * @param configKey    配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    public Boolean getBoolean(String configKey, Boolean defaultValue) {
        Boolean value = getBoolean(configKey);
        return value != null ? value : defaultValue;
    }

    /**
     * 根据配置分组获取配置列表
     *
     * @param configGroup 配置分组
     * @return 配置列表
     */
    public List<SystemConfigVO> getByGroup(String configGroup) {
        List<SystemConfig> configs = systemConfigMapper.selectByConfigGroup(configGroup);
        return configs.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    /**
     * 根据配置分组获取Map形式配置
     *
     * @param configGroup 配置分组
     * @return 配置Map
     */
    public Map<String, String> getGroupAsMap(String configGroup) {
        List<SystemConfig> configs = systemConfigMapper.selectByConfigGroup(configGroup);
        return configs.stream()
                .collect(Collectors.toMap(
                        SystemConfig::getConfigKey,
                        SystemConfig::getConfigValue,
                        (v1, v2) -> v1
                ));
    }

    /**
     * 获取所有公开配置
     *
     * @return 公开配置列表
     */
    public List<SystemConfigVO> getPublicConfigs() {
        List<SystemConfig> configs = systemConfigMapper.selectPublicConfigs();
        return configs.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    /**
     * 获取公开配置（按分组）
     *
     * @return 按分组组织的配置Map
     */
    public Map<String, List<SystemConfigVO>> getPublicConfigsGrouped() {
        List<SystemConfig> configs = systemConfigMapper.selectPublicConfigs();
        return configs.stream()
                .collect(Collectors.groupingBy(
                        SystemConfig::getConfigGroup,
                        Collectors.mapping(this::toVO, Collectors.toList())
                ));
    }

    /**
     * 根据配置键列表获取配置
     *
     * @param configKeys 配置键列表
     * @return 配置列表
     */
    public List<SystemConfig> getByKeys(List<String> configKeys) {
        if (configKeys == null || configKeys.isEmpty()) {
            return Collections.emptyList();
        }
        return systemConfigMapper.selectByConfigKeys(configKeys);
    }

    /**
     * 更新配置值
     *
     * @param configKey   配置键
     * @param configValue 新配置值
     */
    @CacheEvict(value = "systemConfig", key = "#configKey")
    @Transactional(rollbackFor = Exception.class)
    public void updateValue(String configKey, String configValue) {
        SystemConfig config = getByKey(configKey);
        if (config == null) {
            throw new BusinessException("配置不存在: " + configKey);
        }

        // 验证配置值类型
        if (!validateConfigValue(config.getConfigType(), configValue)) {
            throw new BusinessException("配置值类型不正确，期望类型: " + config.getConfigType());
        }

        config.setConfigValue(configValue);
        config.setUpdatedAt(LocalDateTime.now());
        systemConfigMapper.updateById(config);

        log.info("更新配置: {} = {}", configKey, configValue);
    }

    /**
     * 验证配置值类型是否匹配
     */
    private boolean validateConfigValue(String configType, String configValue) {
        try {
            switch (configType) {
                case "STRING":
                case "JSON":
                    return true;
                case "INTEGER":
                    Integer.parseInt(configValue);
                    return true;
                case "DECIMAL":
                    new BigDecimal(configValue);
                    return true;
                case "BOOLEAN":
                    return "true".equalsIgnoreCase(configValue) ||
                           "false".equalsIgnoreCase(configValue) ||
                           "1".equals(configValue) ||
                           "0".equals(configValue);
                default:
                    return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取所有配置（管理员）
     *
     * @return 所有配置列表
     */
    public List<SystemConfigVO> getAllConfigs() {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SystemConfig::getConfigGroup, SystemConfig::getSortOrder);
        return systemConfigMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    /**
     * 根据分组获取配置（管理员）
     *
     * @param configGroup 配置分组
     * @return 配置列表
     */
    public List<SystemConfigVO> getConfigsByGroup(String configGroup) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemConfig::getConfigGroup, configGroup);
        wrapper.orderByAsc(SystemConfig::getSortOrder);
        return systemConfigMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    /**
     * 创建新配置
     *
     * @param config 配置信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void createConfig(SystemConfig config) {
        // 检查配置键是否已存在
        SystemConfig existing = systemConfigMapper.selectByConfigKey(config.getConfigKey());
        if (existing != null) {
            throw new BusinessException("配置键已存在: " + config.getConfigKey());
        }

        LocalDateTime now = LocalDateTime.now();
        config.setCreatedAt(now);
        config.setUpdatedAt(now);
        config.setDeleted(false);

        systemConfigMapper.insert(config);
        log.info("创建配置: {}", config.getConfigKey());
    }

    /**
     * 删除配置
     *
     * @param configKey 配置键
     */
    @CacheEvict(value = "systemConfig", key = "#configKey")
    @Transactional(rollbackFor = Exception.class)
    public void deleteConfig(String configKey) {
        SystemConfig config = getByKey(configKey);
        if (config == null) {
            throw new BusinessException("配置不存在: " + configKey);
        }

        config.setDeleted(true);
        config.setUpdatedAt(LocalDateTime.now());
        systemConfigMapper.updateById(config);

        log.info("删除配置: {}", configKey);
    }

    /**
     * 转换为VO
     */
    private SystemConfigVO toVO(SystemConfig config) {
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
}
