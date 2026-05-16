package com.zy.aiIntelligent.domain.points.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.zy.aiIntelligent.domain.points.entities.PointsHistory;
import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import com.zy.aiIntelligent.domain.points.enums.PointsType;
import com.zy.aiIntelligent.domain.points.services.PointsService;
import com.zy.aiIntelligent.domain.points.vo.PointsHistoryVO;
import com.zy.aiIntelligent.shared.result.PageResult;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 积分记录控制器（管理员）
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/points/history")
@RequiredArgsConstructor
public class AdminPointsHistoryController {

    private final PointsService pointsService;

    /**
     * 管理员通用分页查询积分记录
     *
     * @param page    页码（从1开始）
     * @param size    每页大小
     * @param keyword 搜索关键词（匹配备注/用户ID）
     * @param type    积分类型：1-收入，2-支出，不传-全部
     * @return 积分记录分页
     */
    @GetMapping("/page")
    @SaCheckRole("ROLE_ADMIN")
    public Result<PageResult<PointsHistoryVO>> pageAllHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer type) {

        log.info("管理员分页查询积分记录，page: {}, size: {}, keyword: {}, type: {}", page, size, keyword, type);

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<PointsHistory> pageResult =
                pointsService.pageAllHistory(page, size, keyword, type);

        List<PointsHistory> records = pageResult.getRecords();
        Set<Long> userIds = records.stream().map(PointsHistory::getUserId).collect(Collectors.toSet());
        Map<Long, String> usernameMap = pointsService.getUsernameMap(userIds);

        List<PointsHistoryVO> voList = records.stream()
                .map(h -> convertToVO(h, usernameMap))
                .collect(Collectors.toList());

        return Result.success(new PageResult<>(voList, pageResult.getTotal(), page, size));
    }

    /**
     * 获取指定用户积分记录
     *
     * @param userId 用户ID
     * @param page   页码
     * @param size   每页大小
     * @return 积分记录分页
     */
    @GetMapping("/{userId}")
    @SaCheckRole("ROLE_ADMIN")
    public Result<PageResult<PointsHistoryVO>> getUserHistory(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.info("查询用户积分记录，userId: {}, page: {}, size: {}", userId, page, size);

        List<PointsHistory> records = pointsService.getUserHistory(userId, page, size);
        Long total = pointsService.getUserHistoryCount(userId);

        Set<Long> userIds = records.stream().map(PointsHistory::getUserId).collect(Collectors.toSet());
        Map<Long, String> usernameMap = pointsService.getUsernameMap(userIds);

        List<PointsHistoryVO> voList = records.stream()
                .map(h -> convertToVO(h, usernameMap))
                .collect(Collectors.toList());

        return Result.success(new PageResult<>(voList, total, page, size));
    }

    /**
     * 转换为VO
     *
     * @param history 积分记录实体
     * @return 积分记录VO
     */
    private PointsHistoryVO convertToVO(PointsHistory history, Map<Long, String> usernameMap) {
        PointsType typeEnum = history.getTypeEnum();
        PointsSource sourceEnum = history.getSourceEnum();

        return PointsHistoryVO.builder()
                .id(history.getId())
                .userId(history.getUserId())
                .username(usernameMap.getOrDefault(history.getUserId(), String.valueOf(history.getUserId())))
                .type(history.getType())
                .typeDesc(typeEnum != null ? typeEnum.getDescription() : "")
                .source(history.getSource())
                .sourceDesc(sourceEnum != null ? sourceEnum.getDescription() : "")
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
