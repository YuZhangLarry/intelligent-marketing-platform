package com.zy.aiIntelligent.domain.log.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日志查询VO
 */
@Data
public class LogQuery {
    private Integer pageNum = 1;
    private Integer pageSize = 20;
    private Long userId;
    private String username;
    private String logType;
    private String operationType;
    private String module;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
