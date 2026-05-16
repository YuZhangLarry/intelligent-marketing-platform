package com.zy.aiIntelligent.domain.log.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zy.aiIntelligent.domain.log.entities.Log;
import com.zy.aiIntelligent.domain.log.enums.LogType;
import com.zy.aiIntelligent.domain.log.enums.OperationType;
import com.zy.aiIntelligent.domain.log.mapper.LogMapper;
import com.zy.aiIntelligent.domain.log.vo.LogQuery;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 系统日志Service（统一登录日志和操作日志）
 */
@Slf4j
@Service
public class LogService extends ServiceImpl<LogMapper, Log> {

    /**
     * 异步保存日志
     */
    @Async("taskExecutor")
    public void saveAsync(Log logEntity) {
        try {
            this.save(logEntity);
        } catch (Exception e) {
            LogService.log.error("保存日志失败", e);
        }
    }

    /**
     * 保存登录日志
     */
    public void saveLoginLog(Long userId, String username, String operationType,
                            String ipAddress, String location, String browser, String os,
                            Integer status, String errorMsg) {
        Log log = new Log();
        log.setUserId(userId);
        log.setUsername(username);
        log.setLogType(LogType.LOGIN);
        log.setOperationType(OperationType.valueOf(operationType));
        log.setModule("AUTH");
        log.setIpAddress(ipAddress);
        log.setLocation(location);
        log.setBrowser(browser);
        log.setOs(os);
        log.setStatus(status);
        log.setErrorMsg(errorMsg);
        this.save(log);
    }

    /**
     * 保存操作日志
     */
    public void saveOperationLog(Long userId, String username, String operationType,
                                  String module, String description, String requestMethod,
                                  String requestUrl, String ipAddress, String userAgent,
                                  Integer status, String errorMsg, Long executeTime) {
        Log log = new Log();
        log.setUserId(userId);
        log.setUsername(username);
        log.setLogType(LogType.OPERATION);
        log.setOperationType(OperationType.valueOf(operationType));
        log.setModule(module);
        log.setDescription(description);
        log.setRequestMethod(requestMethod);
        log.setRequestUrl(requestUrl);
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setStatus(status);
        log.setErrorMsg(errorMsg);
        log.setExecuteTime(executeTime);
        this.save(log);
    }

    /**
     * 分页查询日志
     */
    public Page<Log> getPage(LogQuery query) {
        Page<Log> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Log> wrapper = new LambdaQueryWrapper<>();

        if (query.getLogType() != null && !query.getLogType().isEmpty()) {
            try {
                wrapper.eq(Log::getLogType, LogType.valueOf(query.getLogType()));
            } catch (IllegalArgumentException e) {
                // 忽略无效的枚举值
            }
        }
        if (query.getUserId() != null) {
            wrapper.eq(Log::getUserId, query.getUserId());
        }
        if (query.getUsername() != null && !query.getUsername().isEmpty()) {
            wrapper.like(Log::getUsername, query.getUsername());
        }
        if (query.getOperationType() != null && !query.getOperationType().isEmpty()) {
            try {
                wrapper.eq(Log::getOperationType, OperationType.valueOf(query.getOperationType()));
            } catch (IllegalArgumentException e) {
                // 忽略无效的枚举值
            }
        }
        if (query.getModule() != null && !query.getModule().isEmpty()) {
            wrapper.eq(Log::getModule, query.getModule());
        }
        if (query.getStatus() != null) {
            wrapper.eq(Log::getStatus, query.getStatus());
        }
        if (query.getStartTime() != null) {
            wrapper.ge(Log::getCreatedAt, query.getStartTime());
        }
        if (query.getEndTime() != null) {
            wrapper.le(Log::getCreatedAt, query.getEndTime());
        }

        wrapper.orderByDesc(Log::getCreatedAt);
        return this.page(page, wrapper);
    }

    /**
     * 清理过期日志
     */
    public void cleanExpiredLogs(int days) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        this.lambdaUpdate()
            .le(Log::getCreatedAt, cutoffDate)
            .remove();
        log.info("清理{}天前的日志", days);
    }
}
