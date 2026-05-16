package com.zy.aiIntelligent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Sa-Token配置属性
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Data
@Component
@ConfigurationProperties(prefix = "sa-token")
public class SaTokenConfig {

    /**
     * Token名称（同时也是Cookie名称）
     */
    private String tokenName = "Authorization";

    /**
     * Token有效期（单位：秒）默认180天（约半年），-1代表永久有效
     */
    private long timeout = 15552000L;

    /**
     * Token临时有效期（单位：秒）指定时间内无操作就视为token过期
     */
    private long activeTimeout = -1L;

    /**
     * 是否允许同一账号多地同时登录
     */
    private boolean isConcurrent = true;

    /**
     * 开启后，同一账号登录时，会顶替掉该账号的之前登录的设备
     */
    private boolean isShare = false;

    /**
     * 是否开启登录时将Token写入响应头
     */
    private boolean isWriteHeader = true;

    /**
     * 是否在登录后将Token写入到Cookie
     */
    private boolean isReadCookie = false;

    /**
     * 是否在登录后将Token写入到响应体
     */
    private boolean isReadBody = true;

    /**
     * Token前缀
     */
    private String tokenPrefix = "Bearer";

    /**
     * 是否输出操作日志
     */
    private boolean isLog = true;

    /**
     * token风格的生成规则（可选值：uuid、simple-uuid、random-32、random-64、random-128、tik）
     */
    private String tokenStyle = "uuid";

    /**
     * 是否在初始化配置时打印版本字符画
     */
    private boolean isPrint = false;
}
