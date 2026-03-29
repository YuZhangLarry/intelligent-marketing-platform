package com.zy.aiIntelligent.infrastructure.log.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 登录事件
 */
@Getter
public class LoginEvent extends ApplicationEvent {

    private final Long userId;
    private final String username;
    private final String ipAddress;
    private final String userAgent;
    private final boolean success;
    private final String errorMsg;

    public LoginEvent(Object source, Long userId, String username,
                      String ipAddress, String userAgent,
                      boolean success, String errorMsg) {
        super(source);
        this.userId = userId;
        this.username = username;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.success = success;
        this.errorMsg = errorMsg;
    }
}
