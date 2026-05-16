package com.zy.aiIntelligent.domain.points.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.zy.aiIntelligent.domain.points.entities.Points;
import com.zy.aiIntelligent.domain.points.services.PointsService;
import com.zy.aiIntelligent.domain.points.vo.PointsChangeCmd;
import com.zy.aiIntelligent.domain.points.vo.PointsVO;
import com.zy.aiIntelligent.shared.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 积分管理控制器（管理员）
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/points")
@RequiredArgsConstructor
public class AdminPointsController {

    private final PointsService pointsService;

    /**
     * 获取指定用户积分信息
     *
     * @param userId 用户ID
     * @return 积分信息
     */
    @GetMapping("/{userId}")
    @SaCheckRole("ROLE_ADMIN")
    public Result<PointsVO> getUserPoints(@PathVariable Long userId) {
        Points points = pointsService.getUserPoints(userId);
        return Result.success(convertToVO(points));
    }

    /**
     * 管理员调整用户积分
     *
     * @param cmd 积分变动命令
     * @return 成功响应
     */
    @PostMapping("/adjust")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Void> adminAdjustPoints(@Valid @RequestBody PointsChangeCmd cmd) {
        log.info("管理员调整积分，userId: {}, amount: {}", cmd.getUserId(), cmd.getAmount());
        pointsService.adminAdjustPoints(cmd.getUserId(), cmd.getAmount(), cmd.getRemark());
        return Result.success();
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
