package com.zy.aiIntelligent.domain.admin.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.zy.aiIntelligent.domain.admin.service.AdminDashboardService;
import com.zy.aiIntelligent.domain.admin.vo.AdminDashboardVO;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * Admin Dashboard 控制器
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    /**
     * 获取 Dashboard 概览数据
     *
     * @return Dashboard 数据
     */
    @GetMapping("/overview")
    @SaCheckRole("ROLE_ADMIN")
    public Result<AdminDashboardVO> getOverview() {
        log.info("获取 Dashboard 概览数据");
        AdminDashboardVO dashboard = adminDashboardService.getDashboardOverview();
        return Result.success(dashboard);
    }

    /**
     * 获取趋势数据
     *
     * @param days 天数（默认7天）
     * @return 趋势数据
     */
    @GetMapping("/trend")
    @SaCheckRole("ROLE_ADMIN")
    public Result<AdminDashboardVO.TrendData> getTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        log.info("获取趋势数据，days: {}", days);

        // 限制最大查询天数为30天
        if (days > 30) {
            days = 30;
        }

        return Result.success(adminDashboardService.getTrendData(days));
    }

    /**
     * 获取分布数据
     *
     * @return 分布数据
     */
    @GetMapping("/distribution")
    @SaCheckRole("ROLE_ADMIN")
    public Result<AdminDashboardVO.DistributionData> getDistribution() {
        log.info("获取分布数据");
        return Result.success(adminDashboardService.getDistributionData());
    }
}
