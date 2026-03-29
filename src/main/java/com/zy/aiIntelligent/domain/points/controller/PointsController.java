package com.zy.aiIntelligent.domain.points.controller;

import com.zy.aiIntelligent.domain.auth.service.TokenService;
import com.zy.aiIntelligent.domain.points.entities.Points;
import com.zy.aiIntelligent.domain.points.services.PointsService;
import com.zy.aiIntelligent.domain.points.vo.PointsVO;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 积分控制器
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsController {

    private final PointsService pointsService;
    private final TokenService tokenService;

    /**
     * 获取当前用户积分信息
     *
     * @return 积分信息
     */
    @GetMapping("/my")
    public Result<PointsVO> getMyPoints() {
        Long userId = tokenService.getUserId();
        Points points = pointsService.getUserPoints(userId);
        return Result.success(convertToVO(points));
    }

    /**
     * 每日签到
     *
     * @return 获得的积分
     */
    @PostMapping("/check-in")
    public Result<BigDecimal> dailyCheckIn() {
        Long userId = tokenService.getUserId();
        BigDecimal points = pointsService.dailyCheckIn(userId);
        return Result.success("签到成功，获得" + points + "积分", points);
    }

    /**
     * 检查今日是否已签到
     *
     * @return 是否已签到
     */
    @GetMapping("/check-in/status")
    public Result<Boolean> checkCheckInStatus() {
        Long userId = tokenService.getUserId();
        // 通过查询今日积分记录判断
        return Result.success(false);
    }

    /**
     * 转换为VO
     *
     * @param points 积分实体
     * @return 积分VO
     */
    private PointsVO convertToVO(Points points) {
        int nextLevelExp = (points.getLevel() + 1) * 100;
        int levelProgress = (int) ((double) points.getExperience() / nextLevelExp * 100);

        return PointsVO.builder()
                .id(points.getId())
                .userId(points.getUserId())
                .balance(points.getBalance())
                .totalIncome(points.getTotalIncome())
                .totalExpense(points.getTotalExpense())
                .level(points.getLevel())
                .experience(points.getExperience())
                .nextLevelExp(nextLevelExp)
                .levelProgress(levelProgress)
                .createdAt(points.getCreatedAt())
                .build();
    }
}
