package com.zy.aiIntelligent.domain.auth.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.zy.aiIntelligent.domain.auth.service.AuthService;
import com.zy.aiIntelligent.domain.auth.service.TokenService;
import com.zy.aiIntelligent.domain.auth.vo.LoginVO;
import com.zy.aiIntelligent.domain.auth.vo.RegisterVO;
import com.zy.aiIntelligent.domain.auth.vo.UserInfoVO;
import com.zy.aiIntelligent.domain.user.vo.AdminLoginCmd;
import com.zy.aiIntelligent.domain.user.vo.UserLoginCmd;
import com.zy.aiIntelligent.domain.user.vo.UserRegisterCmd;
import com.zy.aiIntelligent.infrastructure.sms.SmsService;
import com.zy.aiIntelligent.shared.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;
    private final SmsService smsService;

    /**
     * 用户登录
     *
     * @param cmd    登录命令
     * @param request HTTP请求
     * @return 登录响应
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody UserLoginCmd cmd, HttpServletRequest request) {
        log.info("用户登录请求，phone: {}", cmd.getPhone());
        LoginVO loginVO = authService.login(cmd, request);
        return Result.success(loginVO);
    }

    /**
     * 管理员登录
     */
    @PostMapping("/admin/login")
    public Result<LoginVO> adminLogin(@Valid @RequestBody AdminLoginCmd cmd, HttpServletRequest request) {
        log.info("管理员登录请求，username: {}", cmd.getUsername());
        LoginVO loginVO = authService.adminLogin(cmd, request);
        return Result.success(loginVO);
    }

    /**
     * 用户注册
     *
     * @param cmd 注册命令
     * @return 注册响应
     */
    @PostMapping("/register")
    public Result<RegisterVO> register(@Valid @RequestBody UserRegisterCmd cmd) {
        log.info("用户注册请求，username: {}", cmd.getUsername());
        RegisterVO registerVO = authService.register(cmd);
        return Result.success(registerVO);
    }

    /**
     * 用户登出
     *
     * @param request HTTP请求
     * @return 成功响应
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        log.info("用户登出请求");
        authService.logout(request);
        return Result.success();
    }

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/user/info")
    public Result<UserInfoVO> getUserInfo() {
        Long userId = tokenService.getUserId();
        UserInfoVO userInfo = authService.getUserInfo(userId);
        return Result.success(userInfo);
    }

    /**
     * 检查登录状态
     *
     * @return 是否登录
     */
    @GetMapping("/check")
    public Result<Boolean> checkLogin() {
        boolean isLogin = tokenService.isLogin();
        return Result.success(isLogin);
    }

    /**
     * 获取Token信息
     *
     * @return Token信息
     */
    @GetMapping("/token/info")
    public Result<Object> getTokenInfo() {
        Object tokenInfo = tokenService.getTokenInfo();
        return Result.success(tokenInfo);
    }

    /**
     * 发送验证码
     *
     * @param phone 手机号
     * @return 成功响应
     */
    @PostMapping("/send-code")
    public Result<Void> sendCode(@RequestParam String phone) {
        log.info("发送验证码请求，phone: {}", phone);
        smsService.sendCode(phone);
        return Result.success();
    }

    /**
     * 续期Token（延长token有效期）
     *
     * @return 续期后的过期时间
     */
    @PostMapping("/token/renew")
    public Result<Long> renewToken() {
        log.info("Token续期请求，userId: {}", tokenService.getUserId());
        // 续期到默认时间（180天）
        long timeout = 15552000L;
        tokenService.renewToken(timeout);
        long newTimeout = tokenService.getTokenTimeout();
        return Result.success(newTimeout);
    }

    /**
     * 获取Token剩余有效期（秒）
     *
     * @return 剩余有效期
     */
    @GetMapping("/token/timeout")
    public Result<Long> getTokenTimeout() {
        long timeout = tokenService.getTokenTimeout();
        return Result.success(timeout);
    }
}
