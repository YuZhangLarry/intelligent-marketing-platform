package com.zy.aiIntelligent.infrastructure.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Plus配置
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Configuration
@MapperScan("com.zy.aiIntelligent.domain.**.mapper")
public class MybatisPlusConfig {
    // MyBatis Plus 3.5.9 自动配置已经包含了分页插件
    // 如需自定义配置，可在 application.yml 中配置
}
