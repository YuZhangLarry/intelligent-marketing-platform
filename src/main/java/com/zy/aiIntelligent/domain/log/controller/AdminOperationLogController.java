package com.zy.aiIntelligent.domain.log.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.log.entities.OperationLog;
import com.zy.aiIntelligent.domain.log.service.OperationLogService;
import com.zy.aiIntelligent.domain.log.vo.OperationLogQueryVO;
import com.zy.aiIntelligent.domain.log.vo.OperationLogVO;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 操作日志管理Controller
 */
@RestController
@RequestMapping("/admin/log/operation")
@RequiredArgsConstructor
public class AdminOperationLogController {

    private final OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     */
    @GetMapping("/page")
    @SaCheckPermission("log:operation:query")
    public Result<Page<OperationLogVO>> page(OperationLogQueryVO queryVO) {
        Page<OperationLog> page = new Page<>(queryVO.getPageNum(), queryVO.getPageSize());
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();

        if (queryVO.getUserId() != null) {
            wrapper.eq(OperationLog::getUserId, queryVO.getUserId());
        }
        if (queryVO.getUsername() != null && !queryVO.getUsername().isEmpty()) {
            wrapper.like(OperationLog::getUsername, queryVO.getUsername());
        }
        if (queryVO.getModule() != null && !queryVO.getModule().isEmpty()) {
            wrapper.eq(OperationLog::getModule, queryVO.getModule());
        }
        if (queryVO.getOperationType() != null && !queryVO.getOperationType().isEmpty()) {
            wrapper.eq(OperationLog::getOperationType, queryVO.getOperationType());
        }
        if (queryVO.getStatus() != null) {
            wrapper.eq(OperationLog::getStatus, queryVO.getStatus());
        }
        if (queryVO.getStartTime() != null && !queryVO.getStartTime().isEmpty()) {
            LocalDateTime startTime = LocalDateTime.parse(queryVO.getStartTime(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.ge(OperationLog::getCreatedAt, startTime);
        }
        if (queryVO.getEndTime() != null && !queryVO.getEndTime().isEmpty()) {
            LocalDateTime endTime = LocalDateTime.parse(queryVO.getEndTime(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.le(OperationLog::getCreatedAt, endTime);
        }

        wrapper.orderByDesc(OperationLog::getCreatedAt);

        Page<OperationLog> resultPage = operationLogService.page(page, wrapper);
        Page<OperationLogVO> voPage = new Page<>();
        voPage.setRecords(resultPage.getRecords().stream()
                .map(log -> {
                    OperationLogVO vo = new OperationLogVO();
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
     * 获取操作日志详情
     */
    @GetMapping("/{id}")
    @SaCheckPermission("log:operation:query")
    public Result<OperationLogVO> getById(@PathVariable Long id) {
        OperationLog log = operationLogService.getById(id);
        if (log == null) {
            return Result.error("日志不存在");
        }
        OperationLogVO vo = new OperationLogVO();
        BeanUtils.copyProperties(log, vo);
        return Result.success(vo);
    }

    /**
     * 删除操作日志
     */
    @DeleteMapping("/{id}")
    @SaCheckPermission("log:operation:delete")
    public Result<Void> delete(@PathVariable Long id) {
        operationLogService.removeById(id);
        return Result.success();
    }
}
