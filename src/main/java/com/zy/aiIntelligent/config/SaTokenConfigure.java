package com.zy.aiIntelligent.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token拦截器配置
 * 配置鉴权白名单和拦截规则
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Slf4j
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    /**
     * 不需要登录认证的路径（白名单）
     */
    private static final String[] EXCLUDE_PATH_PATTERNS = {
            // ========== 认证相关 ==========
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/send-code",
            "/api/auth/captcha",
            "/api/auth/check",

            // ========== 健康检查 ==========
            "/api/ai/chat/health",
            "/actuator/**",
            "/health",

            // ========== 静态资源 ==========
            "/favicon.ico",
            "/error",
            "/static/**",
            "/public/**",

            // ========== Swagger API 文档 ==========
            "/swagger-ui/**",
            "/swagger-resources/**",
            "/v3/api-docs/**",
            "/v2/api-docs/**",
            "/webjars/**",
            "/doc.html",

            // ========== 文件上传下载（如需要可放开）==========
            "/api/file/public/**",

            // ========== WebSocket（如需要可放开）==========
            "/ws/**",
    };

    /**
     * 需要登录认证但不需要特定权限的路径
     * 这些路径只需要登录即可，不校验具体权限
     */
    private static final String[] LOGIN_ONLY_PATH_PATTERNS = {
            "/api/auth/logout",
            "/api/auth/user/info",
            "/api/auth/user/update",
            "/api/points/my",
            "/api/points/**",
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册Sa-Token拦截器，校验规则为StpUtil.checkLogin()登录校验
        registry.addInterceptor(new SaInterceptor(handle -> {
                    // 检查是否登录
                    StpUtil.checkLogin();
                }))
                .addPathPatterns("/**")  // 拦截所有路径
                .excludePathPatterns(EXCLUDE_PATH_PATTERNS);  // 排除白名单路径

        log.info("Sa-Token拦截器已注册，白名单路径: {}", EXCLUDE_PATH_PATTERNS.length);
    }
}
