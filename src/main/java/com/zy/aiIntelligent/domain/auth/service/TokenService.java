package com.zy.aiIntelligent.domain.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Token服务
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Slf4j
@Service
public class TokenService {

    /**
     * 创建Token
     *
     * @param userId 用户ID
     * @return Token
     */
    public String createToken(Long userId) {
        StpUtil.login(userId);
        return StpUtil.getTokenValue();
    }

    /**
     * 获取用户ID
     *
     * @return 用户ID
     */
    public Long getUserId() {
        return StpUtil.getLoginIdAsLong();
    }

    /**
     * 获取用户ID（带默认值）
     *
     * @param defaultValue 默认值
     * @return 用户ID
     */
    public Long getUserIdOrDefault(Long defaultValue) {
        try {
            return StpUtil.getLoginIdAsLong();
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * 获取Token信息
     *
     * @return Token信息
     */
    public Object getTokenInfo() {
        return StpUtil.getTokenInfo();
    }

    /**
     * 注销Token
     */
    public void logout() {
        StpUtil.logout();
    }

    /**
     * 注销指定用户的Token
     *
     * @param userId 用户ID
     */
    public void logout(Long userId) {
        StpUtil.logout(userId);
    }

    /**
     * 检查是否登录
     *
     * @return 是否登录
     */
    public boolean isLogin() {
        return StpUtil.isLogin();
    }

    /**
     * 检查Token是否有效
     *
     * @param token Token
     * @return 是否有效
     */
    public boolean checkToken(String token) {
        try {
            StpUtil.checkLogin();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 踢出用户
     *
     * @param userId 用户ID
     */
    public void kickout(Long userId) {
        StpUtil.kickout(userId);
    }

    /**
     * 获取剩余有效期（秒）
     *
     * @return 剩余有效期
     */
    public long getTokenTimeout() {
        return StpUtil.getTokenTimeout();
    }

    /**
     * 续期Token
     *
     * @param timeout 有效期（秒）
     */
    public void renewToken(long timeout) {
        StpUtil.renewTimeout(timeout);
    }
}
