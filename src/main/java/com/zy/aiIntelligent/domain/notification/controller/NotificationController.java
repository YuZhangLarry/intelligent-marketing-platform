package com.zy.aiIntelligent.domain.notification.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zy.aiIntelligent.domain.notification.service.NotificationService;
import com.zy.aiIntelligent.domain.notification.vo.NotificationVO;
import com.zy.aiIntelligent.shared.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息通知控制器
 *
 * @author Claude
 * @since 2026-03-24
 */
@Slf4j
@Tag(name = "消息通知", description = "消息通知相关接口")
@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "获取通知列表")
    @GetMapping("/list")
    @SaCheckLogin
    public Result<IPage<NotificationVO>> getNotifications(
            @Parameter(description = "通知类型") @RequestParam(required = false) Integer type,
            @Parameter(description = "是否已读") @RequestParam(required = false) Boolean isRead,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer size
    ) {
        Long userId = StpUtil.getLoginIdAsLong();
        IPage<NotificationVO> notifications = notificationService.getNotifications(userId, type, isRead, page, size);
        return Result.success(notifications);
    }

    @Operation(summary = "获取未读通知数量")
    @GetMapping("/unread-count")
    @SaCheckLogin
    public Result<Integer> getUnreadCount() {
        Long userId = StpUtil.getLoginIdAsLong();
        int count = notificationService.getUnreadCount(userId);
        return Result.success(count);
    }

    @Operation(summary = "标记通知为已读")
    @PostMapping("/read/{notifyId}")
    @SaCheckLogin
    public Result<Void> markAsRead(@PathVariable Long notifyId) {
        Long userId = StpUtil.getLoginIdAsLong();
        boolean success = notificationService.markAsRead(userId, notifyId);
        return success ? Result.success() : Result.error("标记失败");
    }

    @Operation(summary = "标记所有通知为已读")
    @PostMapping("/read-all")
    @SaCheckLogin
    public Result<Void> markAllAsRead() {
        Long userId = StpUtil.getLoginIdAsLong();
        boolean success = notificationService.markAsRead(userId, null);
        return success ? Result.success() : Result.error("标记失败");
    }

    @Operation(summary = "批量标记通知为已读")
    @PostMapping("/read-batch")
    @SaCheckLogin
    public Result<Void> batchMarkAsRead(@RequestBody List<Long> notifyIds) {
        Long userId = StpUtil.getLoginIdAsLong();
        boolean success = notificationService.batchMarkAsRead(userId, notifyIds);
        return success ? Result.success() : Result.error("标记失败");
    }

    @Operation(summary = "删除通知")
    @DeleteMapping("/{notifyId}")
    @SaCheckLogin
    public Result<Void> deleteNotification(@PathVariable Long notifyId) {
        Long userId = StpUtil.getLoginIdAsLong();
        boolean success = notificationService.deleteNotification(userId, notifyId);
        return success ? Result.success() : Result.error("删除失败");
    }
}
