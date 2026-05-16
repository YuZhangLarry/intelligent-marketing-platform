package com.zy.aiIntelligent.domain.log.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.log.entities.Log;
import com.zy.aiIntelligent.domain.log.service.LogService;
import com.zy.aiIntelligent.domain.log.vo.LogQuery;
import com.zy.aiIntelligent.domain.log.vo.LogVO;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 系统日志管理Controller（统一登录日志和操作日志）
 */
@RestController
@RequestMapping("/api/admin/log")
@RequiredArgsConstructor
public class AdminLogController {

    private final LogService logService;

    /**
     * 分页查询日志
     */
    @GetMapping("/page")
    @SaCheckPermission("log:query")
    public Result<Page<LogVO>> page(LogQuery query) {
        Page<Log> resultPage = logService.getPage(query);
        Page<LogVO> voPage = new Page<>();
        voPage.setRecords(resultPage.getRecords().stream()
                .map(log -> {
                    LogVO vo = new LogVO();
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
     * 获取日志详情
     */
    @GetMapping("/{id}")
    @SaCheckPermission("log:query")
    public Result<LogVO> getById(@PathVariable Long id) {
        Log log = logService.getById(id);
        if (log == null) {
            return Result.error("日志不存在");
        }
        LogVO vo = new LogVO();
        BeanUtils.copyProperties(log, vo);
        return Result.success(vo);
    }

    /**
     * 删除日志
     */
    @DeleteMapping("/{id}")
    @SaCheckPermission("log:delete")
    public Result<Void> delete(@PathVariable Long id) {
        logService.removeById(id);
        return Result.success();
    }

    /**
     * 批量删除日志
     */
    @DeleteMapping("/batch")
    @SaCheckPermission("log:delete")
    public Result<Void> batchDelete(@RequestBody Long[] ids) {
        logService.removeBatchByIds(java.util.Arrays.asList(ids));
        return Result.success();
    }

    /**
     * 清空指定类型日志
     */
    @DeleteMapping("/clean/{logType}")
    @SaCheckPermission("log:delete")
    public Result<Void> clean(@PathVariable String logType) {
        logService.lambdaUpdate()
                .eq(com.zy.aiIntelligent.domain.log.entities.Log::getLogType,
                    com.zy.aiIntelligent.domain.log.enums.LogType.valueOf(logType))
                .remove();
        return Result.success();
    }
}
