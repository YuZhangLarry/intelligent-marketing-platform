package com.zy.aiIntelligent.domain.notification.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zy.aiIntelligent.domain.notification.entities.Notification;
import com.zy.aiIntelligent.domain.notification.enums.NotificationType;
import com.zy.aiIntelligent.domain.notification.mapper.NotificationMapper;
import com.zy.aiIntelligent.domain.notification.vo.NotificationVO;
import com.zy.aiIntelligent.domain.points.entities.PointsHistory;
import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import com.zy.aiIntelligent.domain.points.enums.PointsType;
import com.zy.aiIntelligent.domain.points.mapper.PointsHistoryMapper;
import com.zy.aiIntelligent.domain.points.services.PointsService;
import com.zy.aiIntelligent.domain.user.entities.User;
import com.zy.aiIntelligent.domain.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 消息通知服务
 *
 * @author Claude
 * @since 2026-03-24
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final int DAILY_LOGIN_REWARD = 10; // 每日登录固定奖励10积分

    private final NotificationMapper notificationMapper;
    private final PointsHistoryMapper pointsHistoryMapper;
    private final PointsService pointsService;
    private final UserMapper userMapper;

    /**
     * 处理每日登录奖励（轻量实现，无签到表）
     * 查询积分历史表判断今天是否已送过
     *
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleDailyLoginReward(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        // 查询今天是否已有签到奖励记录
        Long count = pointsHistoryMapper.countByUserIdAndSourceAndTimeBetween(
                userId, PointsSource.DAILY_CHECK_IN.getCode(), startOfDay, endOfDay
        );

        if (count != null && count > 0) {
            log.debug("用户今日已领取登录奖励，userId: {}", userId);
            return;
        }

        // 发放积分
        pointsService.changePoints(userId, BigDecimal.valueOf(DAILY_LOGIN_REWARD),
                PointsType.INCOME, PointsSource.DAILY_CHECK_IN, "每日登录奖励");

        // 发送通知
        sendPointsNotification(userId, "每日登录奖励",
                String.format("欢迎回来！您已获得今日登录奖励 %d 积分", DAILY_LOGIN_REWARD), null);

        log.info("用户登录奖励发放成功，userId: {}, 积分: {}", userId, DAILY_LOGIN_REWARD);
    }

    /**
     * 分页查询用户通知列表
     */
    public IPage<NotificationVO> getNotifications(Long userId, Integer type, Boolean isRead, Integer page, Integer size) {
        Page<Notification> pageParam = new Page<>(page, size);
        List<Notification> notifications = notificationMapper.selectByUserIdWithPage(
                userId, type, isRead, size, (page - 1) * size
        );

        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId).eq(Notification::getDeleted, false);
        if (type != null) wrapper.eq(Notification::getType, type);
        if (isRead != null) wrapper.eq(Notification::getIsRead, isRead);
        long total = notificationMapper.selectCount(wrapper);

        pageParam.setRecords(notifications);
        pageParam.setTotal(total);

        return pageParam.convert(this::convertToVO);
    }

    /**
     * 获取未读通知数量
     */
    public int getUnreadCount(Long userId) {
        return notificationMapper.countUnreadByUserId(userId);
    }

    /**
     * 标记通知为已读
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsRead(Long userId, Long notifyId) {
        try {
            if (notifyId != null) {
                notificationMapper.markAsRead(userId, List.of(notifyId));
            } else {
                notificationMapper.markAllAsRead(userId);
            }
            return true;
        } catch (Exception e) {
            log.error("标记通知已读失败，userId: {}, notifyId: {}", userId, notifyId, e);
            return false;
        }
    }

    /**
     * 批量标记通知为已读
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean batchMarkAsRead(Long userId, List<Long> notifyIds) {
        try {
            if (notifyIds == null || notifyIds.isEmpty()) {
                return notificationMapper.markAllAsRead(userId) > 0;
            }
            return notificationMapper.markAsRead(userId, notifyIds) > 0;
        } catch (Exception e) {
            log.error("批量标记通知已读失败，userId: {}", userId, e);
            return false;
        }
    }

    /**
     * 删除通知
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteNotification(Long userId, Long notifyId) {
        try {
            return notificationMapper.deleteByUserIdAndId(userId, notifyId) > 0;
        } catch (Exception e) {
            log.error("删除通知失败，userId: {}, notifyId: {}", userId, notifyId, e);
            return false;
        }
    }

    /**
     * 发送通知
     */
    @Transactional(rollbackFor = Exception.class)
    public Long sendNotification(Long userId, NotificationType type, String title, String content,
                                  String linkUrl, String linkType, Long refId, String refType) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTypeEnum(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setLinkUrl(linkUrl);
        notification.setLinkType(linkType);
        notification.setRefId(refId);
        notification.setRefType(refType);
        notification.setIsRead(false);
        notification.setDeleted(false);
        notification.setCreatedAt(LocalDateTime.now());

        notificationMapper.insert(notification);
        log.info("发送通知成功，userId: {}, type: {}, title: {}", userId, type, title);
        return notification.getId();
    }

    public Long sendSystemNotification(Long userId, String title, String content) {
        return sendNotification(userId, NotificationType.SYSTEM, title, content, null, null, null, null);
    }

    public Long sendPointsNotification(Long userId, String title, String content, Long pointsHistoryId) {
        return sendNotification(userId, NotificationType.POINTS, title, content,
                "/user/points", "route", pointsHistoryId, "points_history");
    }

    public Long sendOrderNotification(Long userId, String title, String content, Long orderId) {
        return sendNotification(userId, NotificationType.ORDER, title, content,
                "/user/orders/" + orderId, "route", orderId, "order");
    }

    public Long sendAssetNotification(Long userId, String title, String content, Long assetId) {
        return sendNotification(userId, NotificationType.AI_ASSET, title, content,
                "/user/assets", "route", assetId, "asset");
    }

    /**
     * 管理员分页查询所有通知
     */
    public IPage<NotificationVO> pageAll(int page, int size, Integer type) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getDeleted, false);
        if (type != null) wrapper.eq(Notification::getType, type);
        wrapper.orderByDesc(Notification::getCreatedAt);

        Page<Notification> pageParam = new Page<>(page, size);
        IPage<Notification> result = notificationMapper.selectPage(pageParam, wrapper);

        return result.convert(this::convertToVO);
    }

    /**
     * 管理员向所有用户广播通知
     */
    @Transactional(rollbackFor = Exception.class)
    public void broadcastToAll(Integer type, String title, String content) {
        // 查询所有用户ID
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id");
        List<Object> userIdObjs = userMapper.selectObjs(queryWrapper);
        List<Long> userIds = userIdObjs.stream().map(o -> ((Number) o).longValue()).collect(Collectors.toList());
        if (userIds == null || userIds.isEmpty()) return;

        NotificationType notificationType = NotificationType.fromCode(type);
        for (Long userId : userIds) {
            sendNotification(userId, notificationType, title, content, null, null, null, null);
        }
        log.info("广播通知成功，覆盖用户数: {}, title: {}", userIds.size(), title);
    }

    /**
     * 管理员删除通知（无需userId校验）
     */
    @Transactional(rollbackFor = Exception.class)
    public void adminDelete(Long notifyId) {
        notificationMapper.deleteById(notifyId);
        log.info("管理员删除通知，notifyId: {}", notifyId);
    }

    private NotificationVO convertToVO(Notification notification) {
        NotificationVO vo = new NotificationVO();
        BeanUtils.copyProperties(notification, vo);
        vo.setTypeName(notification.getTypeEnum().getDesc());
        return vo;
    }
}
