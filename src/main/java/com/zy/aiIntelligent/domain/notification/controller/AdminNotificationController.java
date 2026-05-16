package com.zy.aiIntelligent.domain.notification.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zy.aiIntelligent.domain.notification.service.NotificationService;
import com.zy.aiIntelligent.domain.notification.vo.NotificationVO;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理员通知管理控制器
 *
 * @author AI Assistant
 * @since 2026-05-05
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/notification")
@RequiredArgsConstructor
@SaCheckRole("ROLE_ADMIN")
public class AdminNotificationController {

    private final NotificationService notificationService;

    /**
     * 分页查询所有通知
     */
    @GetMapping("/page")
    public Result<IPage<NotificationVO>> pageNotifications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer type) {
        log.info("管理员分页查询通知，page: {}, size: {}, type: {}", page, size, type);
        IPage<NotificationVO> result = notificationService.pageAll(page, size, type);
        return Result.success(result);
    }

    /**
     * 向所有用户广播通知
     */
    @PostMapping("/send")
    public Result<Void> sendBroadcast(@RequestBody Map<String, Object> body) {
        Integer type = (Integer) body.get("type");
        String title = (String) body.get("title");
        String content = (String) body.get("content");
        log.info("管理员广播通知，type: {}, title: {}", type, title);
        notificationService.broadcastToAll(type, title, content);
        return Result.success();
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/{notifyId}")
    public Result<Void> deleteNotification(@PathVariable Long notifyId) {
        log.info("管理员删除通知，notifyId: {}", notifyId);
        notificationService.adminDelete(notifyId);
        return Result.success();
    }
}
