package com.zy.aiIntelligent.domain.log.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日志VO
 */
@Data
public class LogVO {
    private Long id;
    private Long userId;
    private String username;
    private String logType;
    private String operationType;
    private String loginType;
    private String module;
    private String description;
    private String requestMethod;
    private String requestUrl;
    private String requestParams;
    private String responseData;
    private String ipAddress;
    private String location;
    private String browser;
    private String os;
    private Integer status;
    private String errorMsg;
    private Long executeTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
