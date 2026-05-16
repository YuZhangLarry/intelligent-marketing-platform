package com.zy.aiIntelligent.infrastructure.log.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Token刷新事件
 */
@Getter
public class TokenRefreshEvent extends ApplicationEvent {

    private final Long userId;
    private final String username;
    private final String ipAddress;
    private final String userAgent;

    public TokenRefreshEvent(Object source, Long userId, String username,
                             String ipAddress, String userAgent) {
        super(source);
        this.userId = userId;
        this.username = username;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
    }
}
