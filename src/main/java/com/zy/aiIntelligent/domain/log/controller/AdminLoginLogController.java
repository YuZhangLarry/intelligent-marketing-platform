package com.zy.aiIntelligent.domain.log.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.log.entities.LoginLog;
import com.zy.aiIntelligent.domain.log.service.LoginLogService;
import com.zy.aiIntelligent.domain.log.vo.LoginLogQueryVO;
import com.zy.aiIntelligent.domain.log.vo.LoginLogVO;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 登录日志管理Controller
 */
@RestController
@RequestMapping("/admin/log/login")
@RequiredArgsConstructor
public class AdminLoginLogController {

    private final LoginLogService loginLogService;

    /**
     * 分页查询登录日志
     */
    @GetMapping("/page")
    @SaCheckPermission("log:login:query")
    public Result<Page<LoginLogVO>> page(LoginLogQueryVO queryVO) {
        Page<LoginLog> page = new Page<>(queryVO.getPageNum(), queryVO.getPageSize());
        LambdaQueryWrapper<LoginLog> wrapper = new LambdaQueryWrapper<>();

        if (queryVO.getUserId() != null) {
            wrapper.eq(LoginLog::getUserId, queryVO.getUserId());
        }
        if (queryVO.getUsername() != null && !queryVO.getUsername().isEmpty()) {
            wrapper.like(LoginLog::getUsername, queryVO.getUsername());
        }
        if (queryVO.getLoginType() != null && !queryVO.getLoginType().isEmpty()) {
            wrapper.eq(LoginLog::getLoginType, queryVO.getLoginType());
        }
        if (queryVO.getStatus() != null) {
            wrapper.eq(LoginLog::getStatus, queryVO.getStatus());
        }
        if (queryVO.getStartTime() != null && !queryVO.getStartTime().isEmpty()) {
            LocalDateTime startTime = LocalDateTime.parse(queryVO.getStartTime(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.ge(LoginLog::getCreatedAt, startTime);
        }
        if (queryVO.getEndTime() != null && !queryVO.getEndTime().isEmpty()) {
            LocalDateTime endTime = LocalDateTime.parse(queryVO.getEndTime(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.le(LoginLog::getCreatedAt, endTime);
        }

        wrapper.orderByDesc(LoginLog::getCreatedAt);

        Page<LoginLog> resultPage = loginLogService.page(page, wrapper);
        Page<LoginLogVO> voPage = new Page<>();
        voPage.setRecords(resultPage.getRecords().stream()
                .map(log -> {
                    LoginLogVO vo = new LoginLogVO();
                    BeanUtils.copyProperties(log, vo);
                    return vo;
                })
                .toList());
        voPage.setTotal(resultPage.getTotal());
        voPage.setCurrent(resultPage.getCurrent());
        voPage.setSize(resultPage.getSize());

        return Result.success(voPage);
    }

    /**
     * 获取登录日志详情
     */
    @GetMapping("/{id}")
    @SaCheckPermission("log:login:query")
    public Result<LoginLogVO> getById(@PathVariable Long id) {
        LoginLog log = loginLogService.getById(id);
        if (log == null) {
            return Result.error("日志不存在");
        }
        LoginLogVO vo = new LoginLogVO();
        BeanUtils.copyProperties(log, vo);
        return Result.success(vo);
    }
}
