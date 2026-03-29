package com.zy.aiIntelligent.domain.log.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zy.aiIntelligent.domain.log.entities.OperationLog;
import com.zy.aiIntelligent.domain.log.mapper.OperationLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 操作日志Service
 */
@Slf4j
@Service
public class OperationLogService extends ServiceImpl<OperationLogMapper, OperationLog> {

    /**
     * 异步保存操作日志
     */
    @Async("taskExecutor")
    public void saveAsync(OperationLog operationLog) {
        try {
            this.save(operationLog);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
    }
}
