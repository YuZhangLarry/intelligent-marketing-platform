package com.zy.aiIntelligent.infrastructure.log.listener;

import com.zy.aiIntelligent.domain.log.entities.LoginLog;
import com.zy.aiIntelligent.domain.log.enums.LoginType;
import com.zy.aiIntelligent.domain.log.service.LoginLogService;
import com.zy.aiIntelligent.infrastructure.log.event.LoginEvent;
import com.zy.aiIntelligent.infrastructure.log.event.LogoutEvent;
import com.zy.aiIntelligent.infrastructure.log.event.TokenRefreshEvent;
import com.zy.aiIntelligent.infrastructure.log.util.UserAgentParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 登录日志监听器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoginLogListener {

    private final LoginLogService loginLogService;

    /**
     * 监听登录事件
     */
    @Async("taskExecutor")
    @EventListener
    public void onLogin(LoginEvent event) {
        try {
            LoginLog loginLog = new LoginLog();
            loginLog.setUserId(event.getUserId());
            loginLog.setUsername(event.getUsername());
            loginLog.setLoginType(LoginType.LOGIN.getCode());
            loginLog.setIpAddress(event.getIpAddress());
            loginLog.setStatus(event.isSuccess() ? 1 : 0);
            loginLog.setErrorMsg(event.getErrorMsg());

            // 解析User-Agent
            UserAgentParser.ParsedUserAgent ua = UserAgentParser.parse(event.getUserAgent());
            loginLog.setBrowser(ua.getBrowser());
            loginLog.setOs(ua.getOs());

            loginLogService.saveAsync(loginLog);
        } catch (Exception e) {
            log.error("保存登录日志失败", e);
        }
    }

    /**
     * 监听登出事件
     */
    @Async("taskExecutor")
    @EventListener
    public void onLogout(LogoutEvent event) {
        try {
            LoginLog loginLog = new LoginLog();
            loginLog.setUserId(event.getUserId());
            loginLog.setUsername(event.getUsername());
            loginLog.setLoginType(LoginType.LOGOUT.getCode());
            loginLog.setIpAddress(event.getIpAddress());

            // 解析User-Agent
            UserAgentParser.ParsedUserAgent ua = UserAgentParser.parse(event.getUserAgent());
            loginLog.setBrowser(ua.getBrowser());
            loginLog.setOs(ua.getOs());

            loginLogService.saveAsync(loginLog);
        } catch (Exception e) {
            log.error("保存登出日志失败", e);
        }
    }

    /**
     * 监听Token刷新事件
     */
    @Async("taskExecutor")
    @EventListener
    public void onTokenRefresh(TokenRefreshEvent event) {
        try {
            LoginLog loginLog = new LoginLog();
            loginLog.setUserId(event.getUserId());
            loginLog.setUsername(event.getUsername());
            loginLog.setLoginType(LoginType.REFRESH_TOKEN.getCode());
            loginLog.setIpAddress(event.getIpAddress());

            // 解析User-Agent
            UserAgentParser.ParsedUserAgent ua = UserAgentParser.parse(event.getUserAgent());
            loginLog.setBrowser(ua.getBrowser());
            loginLog.setOs(ua.getOs());

            loginLogService.saveAsync(loginLog);
        } catch (Exception e) {
            log.error("保存Token刷新日志失败", e);
        }
    }
}
