package com.zy.aiIntelligent.domain.config.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.config.entities.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 系统配置Mapper
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {

    /**
     * 根据配置键查询
     *
     * @param configKey 配置键
     * @return 配置信息
     */
    @Select("SELECT * FROM system_config WHERE config_key = #{configKey} AND deleted = FALSE")
    SystemConfig selectByConfigKey(@Param("configKey") String configKey);

    /**
     * 根据配置分组查询
     *
     * @param configGroup 配置分组
     * @return 配置列表
     */
    @Select("SELECT * FROM system_config WHERE config_group = #{configGroup} AND deleted = FALSE ORDER BY sort_order ASC")
    List<SystemConfig> selectByConfigGroup(@Param("configGroup") String configGroup);

    /**
     * 查询公开的配置
     *
     * @return 公开配置列表
     */
    @Select("SELECT * FROM system_config WHERE is_public = TRUE AND deleted = FALSE ORDER BY config_group ASC, sort_order ASC")
    List<SystemConfig> selectPublicConfigs();

    /**
     * 根据配置键列表查询
     *
     * @param configKeys 配置键列表
     * @return 配置列表
     */
    List<SystemConfig> selectByConfigKeys(@Param("configKeys") List<String> configKeys);
}
