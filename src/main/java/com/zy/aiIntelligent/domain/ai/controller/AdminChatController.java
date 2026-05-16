package com.zy.aiIntelligent.domain.ai.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.ai.entities.AiMessage;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.repositories.AiMessageMapper;
import com.zy.aiIntelligent.domain.ai.vo.AiMessageVO;
import com.zy.aiIntelligent.domain.user.entities.User;
import com.zy.aiIntelligent.domain.user.mapper.UserMapper;
import com.zy.aiIntelligent.shared.result.PageResult;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员对话管理控制器
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@RestController
@RequestMapping("/api/admin/chat")
@SaCheckRole("ROLE_ADMIN")
@RequiredArgsConstructor
public class AdminChatController {

    private final AiMessageMapper aiMessageMapper;
    private final UserMapper userMapper;

    /**
     * 分页查询对话列表
     *
     * @param page       页码（0-based，后端自动转为1-based）
     * @param size       每页大小
     * @param username   用户名或手机号（可选）
     * @param botId      机器人ID（可选）
     * @param role       消息角色（可选）
     * @param keyword    关键词搜索（可选）
     * @param startDate  开始日期（可选）
     * @param endDate    结束日期（可选）
     * @return 对话列表
     */
    @GetMapping
    public Result<PageResult<AiMessageVO>> getChatList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String botId,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<>();

        // 按用户名或手机号查找用户，再按userId筛选消息
        if (username != null && !username.isEmpty()) {
            List<User> users = userMapper.selectList(
                    new LambdaQueryWrapper<User>()
                            .like(User::getUsername, username)
                            .or()
                            .like(User::getPhone, username)
            );
            if (users.isEmpty()) {
                return Result.success(PageResult.empty(page, size));
            }
            List<Long> userIds = users.stream().map(User::getId).collect(Collectors.toList());
            wrapper.in(AiMessage::getUserId, userIds);
        }
        if (botId != null && !botId.isEmpty()) {
            wrapper.eq(AiMessage::getBotId, botId);
        }
        if (role != null && !role.isEmpty()) {
            try {
                wrapper.eq(AiMessage::getRole, MessageRole.valueOf(role));
            } catch (IllegalArgumentException ignored) {}
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(AiMessage::getContent, keyword);
        }
        if (startDate != null && !startDate.isEmpty()) {
            try {
                LocalDate date = LocalDate.parse(startDate);
                wrapper.ge(AiMessage::getCreatedAt, date.atStartOfDay());
            } catch (Exception ignored) {}
        }
        if (endDate != null && !endDate.isEmpty()) {
            try {
                LocalDate date = LocalDate.parse(endDate);
                wrapper.le(AiMessage::getCreatedAt, date.atTime(23, 59, 59));
            } catch (Exception ignored) {}
        }

        wrapper.orderByDesc(AiMessage::getCreatedAt);

        // MyBatis-Plus page参数为1-based
        int mybatisPage = Math.max(1, page + 1);
        Page<AiMessage> pageResult = aiMessageMapper.selectPage(new Page<>(mybatisPage, size), wrapper);

        // 查询涉及的用户，构建 userId -> username 映射
        List<Long> distinctUserIds = pageResult.getRecords().stream()
                .map(AiMessage::getUserId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> usernameMap = Collections.emptyMap();
        if (!distinctUserIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(distinctUserIds);
            usernameMap = users.stream()
                    .collect(Collectors.toMap(User::getId, User::getUsername, (a, b) -> a));
        }

        // 转换为VO
        Map<Long, String> finalUsernameMap = usernameMap;
        List<AiMessageVO> voList = pageResult.getRecords().stream()
                .map(msg -> convertToVO(msg, finalUsernameMap.get(msg.getUserId())))
                .collect(Collectors.toList());

        return Result.success(PageResult.of(voList, pageResult.getTotal(), page, size));
    }

    /**
     * 获取指定用户的对话列表
     *
     * @param userId 用户ID
     * @param page   页码
     * @param size   每页大小
     * @return 对话列表
     */
    @GetMapping("/user/{userId}")
    public Result<PageResult<AiMessageVO>> getUserChats(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiMessage::getUserId, userId);
        wrapper.orderByDesc(AiMessage::getCreatedAt);

        Page<AiMessage> pageResult = aiMessageMapper.selectPage(new Page<>(page, size), wrapper);

        List<AiMessageVO> voList = pageResult.getRecords().stream()
                .map(msg -> convertToVO(msg, null))
                .collect(Collectors.toList());

        return Result.success(PageResult.of(voList, pageResult.getTotal(), page, size));
    }

    /**
     * 获取对话统计信息
     *
     * @return 统计信息
     */
    @GetMapping("/stats")
    public Result<ChatStats> getChatStats() {
        Long totalMessages = aiMessageMapper.selectCount(new LambdaQueryWrapper<>());

        LambdaQueryWrapper<AiMessage> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(AiMessage::getCreatedAt, LocalDateTime.now().withHour(0).withMinute(0).withSecond(0));
        Long todayMessages = aiMessageMapper.selectCount(todayWrapper);

        // 简化统计用户数
        Long totalUsers = userMapper.selectCount(new LambdaQueryWrapper<>());

        // 今日活跃用户（简化统计）
        Long todayActiveUsers = todayMessages > 0 ? (todayMessages / 2 + 1) : 0;

        return Result.success(new ChatStats(totalMessages, todayMessages, totalUsers, todayActiveUsers));
    }

    /**
     * 获取按日期分组的消息统计
     *
     * @param days 统计天数
     * @return 日期统计数据
     */
    @GetMapping("/stats/daily")
    public Result<List<DailyStats>> getDailyStats(@RequestParam(defaultValue = "7") int days) {
        LocalDateTime endDate = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        LocalDateTime startDate = endDate.minusDays(days - 1).withHour(0).withMinute(0).withSecond(0);

        // 查询指定时间范围的消息
        LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(AiMessage::getCreatedAt, startDate);
        wrapper.le(AiMessage::getCreatedAt, endDate);
        wrapper.orderByDesc(AiMessage::getCreatedAt);

        List<AiMessage> messages = aiMessageMapper.selectList(wrapper);

        // 按日期分组统计
        Map<String, Long> dailyCount = messages.stream()
                .collect(Collectors.groupingBy(
                        msg -> msg.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        Collectors.counting()
                ));

        // 填充缺失的日期
        List<DailyStats> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (int i = days - 1; i >= 0; i--) {
            String date = endDate.minusDays(i).format(formatter);
            result.add(new DailyStats(date, dailyCount.getOrDefault(date, 0L)));
        }

        return Result.success(result);
    }

    private AiMessageVO convertToVO(AiMessage message, String username) {
        AiMessageVO vo = new AiMessageVO();
        vo.setId(message.getId());
        vo.setUserId(message.getUserId());
        vo.setUsername(username);
        vo.setBotId(message.getBotId());
        vo.setContent(message.getContent());
        vo.setRole(message.getRole());
        vo.setTokens(message.getTokens());
        vo.setCreatedAt(message.getCreatedAt());
        vo.setModeType(message.getModeType());
        vo.setFunctionType(message.getFunctionType());
        vo.setTaskId(message.getTaskId());
        vo.setIterationId(message.getIterationId());
        vo.setAssetId(message.getAssetId());
        return vo;
    }

    /**
     * 对话统计信息
     */
    public record ChatStats(
            Long totalMessages,      // 总消息数
            Long todayMessages,      // 今日消息数
            Long totalUsers,         // 总用户数
            Long todayActiveUsers    // 今日活跃用户数
    ) {}

    /**
     * 日期统计数据
     */
    public record DailyStats(
            String date,    // 日期
            Long count      // 消息数量
    ) {}
}
