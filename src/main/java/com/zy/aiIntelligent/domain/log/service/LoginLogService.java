package com.zy.aiIntelligent.domain.log.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zy.aiIntelligent.domain.log.entities.LoginLog;
import com.zy.aiIntelligent.domain.log.mapper.LoginLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 登录日志Service
 */
@Slf4j
@Service
public class LoginLogService extends ServiceImpl<LoginLogMapper, LoginLog> {

    /**
     * 异步保存登录日志
     */
    @Async("taskExecutor")
    public void saveAsync(LoginLog loginLog) {
        try {
            this.save(loginLog);
        } catch (Exception e) {
            log.error("保存登录日志失败", e);
        }
    }
}
