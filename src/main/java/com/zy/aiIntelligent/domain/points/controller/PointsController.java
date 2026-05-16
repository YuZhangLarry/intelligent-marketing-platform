package com.zy.aiIntelligent.domain.points.controller;

import com.zy.aiIntelligent.domain.auth.service.TokenService;
import com.zy.aiIntelligent.domain.points.entities.Points;
import com.zy.aiIntelligent.domain.points.entities.PointsHistory;
import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import com.zy.aiIntelligent.domain.points.enums.PointsType;
import com.zy.aiIntelligent.domain.points.services.PointsService;
import com.zy.aiIntelligent.domain.points.vo.PointsHistoryVO;
import com.zy.aiIntelligent.domain.points.vo.PointsVO;
import com.zy.aiIntelligent.domain.points.vo.RechargePackageVO;
import com.zy.aiIntelligent.domain.points.vo.RechargeRequest;
import com.zy.aiIntelligent.domain.points.vo.RechargeResponse;
import com.zy.aiIntelligent.shared.result.PageResult;
import com.zy.aiIntelligent.shared.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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
        boolean hasCheckedIn = pointsService.hasCheckedInToday(userId);
        return Result.success(hasCheckedIn);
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

    /**
     * 获取充值套餐列表
     *
     * @return 套餐列表
     */
    @GetMapping("/packages")
    public Result<List<RechargePackageVO>> getRechargePackages() {
        List<RechargePackageVO> packages = pointsService.getRechargePackages();
        return Result.success(packages);
    }

    /**
     * 积分充值
     *
     * @param request 充值请求
     * @return 充值结果
     */
    @PostMapping("/recharge")
    public Result<RechargeResponse> recharge(@Valid @RequestBody RechargeRequest request) {
        Long userId = tokenService.getUserId();
        RechargeResponse response = pointsService.recharge(userId, request.getPackageId(), request.getPaymentMethod());
        return Result.success("充值成功", response);
    }

    // ==================== 积分记录相关接口 ====================

    /**
     * 获取当前用户支出记录列表
     *
     * @param page 页码（从0开始，默认0）
     * @param size 每页大小（默认10）
     * @return 支出记录列表
     */
    @GetMapping("/expense/records")
    public Result<PageResult<PointsHistoryVO>> getExpenseRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = tokenService.getUserId();
        List<PointsHistory> records = pointsService.getExpenseRecords(userId, page, size);
        Long total = pointsService.getExpenseRecordCount(userId);

        Set<Long> userIds = records.stream().map(PointsHistory::getUserId).collect(Collectors.toSet());
        Map<Long, String> usernameMap = pointsService.getUsernameMap(userIds);

        return Result.success(PageResult.of(
                records.stream().map(h -> convertToHistoryVO(h, usernameMap)).toList(),
                total, page, size
        ));
    }

    /**
     * 获取当前用户总支出积分
     *
     * @return 总支出积分
     */
    @GetMapping("/expense/total")
    public Result<Integer> getTotalExpensePoints() {
        Long userId = tokenService.getUserId();
        Integer total = pointsService.getTotalExpensePoints(userId);
        return Result.success(total);
    }

    /**
     * 转换为HistoryVO
     */
    private PointsHistoryVO convertToHistoryVO(PointsHistory history, Map<Long, String> usernameMap) {
        return PointsHistoryVO.builder()
                .id(history.getId())
                .userId(history.getUserId())
                .username(usernameMap.getOrDefault(history.getUserId(), String.valueOf(history.getUserId())))
                .type(history.getType())
                .typeDesc(PointsType.fromCode(history.getType()).getDescription())
                .source(history.getSource())
                .sourceDesc(PointsSource.fromCode(history.getSource()).getDescription())
                .amount(history.getAmount())
                .beforeBalance(history.getBeforeBalance())
                .afterBalance(history.getAfterBalance())
                .refId(history.getRefId())
                .refType(history.getRefType())
                .remark(history.getRemark())
                .createdAt(history.getCreatedAt())
                .build();
    }
}
