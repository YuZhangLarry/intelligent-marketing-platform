package com.zy.aiIntelligent.domain.points.controller;

import com.zy.aiIntelligent.domain.auth.service.TokenService;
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
 * 积分记录控制器
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@RestController
@RequestMapping("/api/points/history")
@RequiredArgsConstructor
public class PointsHistoryController {

    private final PointsService pointsService;
    private final TokenService tokenService;

    /**
     * 获取当前用户积分记录
     *
     * @param page 页码
     * @param size 每页大小
     * @return 积分记录分页
     */
    @GetMapping("/my")
    public Result<PageResult<PointsHistoryVO>> getMyHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Long userId = tokenService.getUserId();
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
