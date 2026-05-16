package com.zy.aiIntelligent.infrastructure.log.listener;

import com.zy.aiIntelligent.domain.log.entities.Log;
import com.zy.aiIntelligent.domain.log.enums.LogType;
import com.zy.aiIntelligent.domain.log.enums.OperationType;
import com.zy.aiIntelligent.domain.log.service.LogService;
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

    private final LogService logService;

    /**
     * 监听登录事件
     */
    @Async("taskExecutor")
    @EventListener
    public void onLogin(LoginEvent event) {
        try {
            Log log = new Log();
            log.setUserId(event.getUserId());
            log.setUsername(event.getUsername());
            log.setLogType(LogType.LOGIN);
            log.setOperationType(OperationType.LOGIN);
            log.setLoginType(event.getLoginType());
            log.setModule("AUTH");
            log.setDescription("用户登录");
            log.setIpAddress(event.getIpAddress());
            log.setStatus(event.isSuccess() ? 1 : 0);
            log.setErrorMsg(event.getErrorMsg());

            // 解析User-Agent
            UserAgentParser.ParsedUserAgent ua = UserAgentParser.parse(event.getUserAgent());
            log.setBrowser(ua.getBrowser());
            log.setOs(ua.getOs());

            logService.saveAsync(log);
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
            Log log = new Log();
            log.setUserId(event.getUserId());
            log.setUsername(event.getUsername());
            log.setLogType(LogType.LOGIN);
            log.setOperationType(OperationType.LOGOUT);
            log.setModule("AUTH");
            log.setDescription("用户登出");
            log.setIpAddress(event.getIpAddress());

            // 解析User-Agent
            UserAgentParser.ParsedUserAgent ua = UserAgentParser.parse(event.getUserAgent());
            log.setBrowser(ua.getBrowser());
            log.setOs(ua.getOs());

            logService.saveAsync(log);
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
            Log log = new Log();
            log.setUserId(event.getUserId());
            log.setUsername(event.getUsername());
            log.setLogType(LogType.LOGIN);
            log.setOperationType(OperationType.OTHER);
            log.setModule("AUTH");
            log.setDescription("刷新Token");
            log.setIpAddress(event.getIpAddress());

            // 解析User-Agent
            UserAgentParser.ParsedUserAgent ua = UserAgentParser.parse(event.getUserAgent());
            log.setBrowser(ua.getBrowser());
            log.setOs(ua.getOs());

            logService.saveAsync(log);
        } catch (Exception e) {
            log.error("保存Token刷新日志失败", e);
        }
    }
}
