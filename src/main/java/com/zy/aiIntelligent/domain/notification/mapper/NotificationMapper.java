package com.zy.aiIntelligent.domain.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.notification.entities.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 消息通知Mapper
 *
 * @author Claude
 * @since 2026-03-24
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

    /**
     * 查询用户未读通知数量
     *
     * @param userId 用户ID
     * @return 未读数量
     */
    int countUnreadByUserId(@Param("userId") Long userId);

    /**
     * 查询用户通知列表（分页）
     *
     * @param userId 用户ID
     * @param type   通知类型（可选）
     * @param isRead 是否已读（可选）
     * @param limit  限制数量
     * @param offset 偏移量
     * @return 通知列表
     */
    List<Notification> selectByUserIdWithPage(
            @Param("userId") Long userId,
            @Param("type") Integer type,
            @Param("isRead") Boolean isRead,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset
    );

    /**
     * 批量标记为已读
     *
     * @param userId    用户ID
     * @param notifyIds 通知ID列表
     * @return 更新数量
     */
    int markAsRead(@Param("userId") Long userId, @Param("notifyIds") List<Long> notifyIds);

    /**
     * 标记所有未读为已读
     *
     * @param userId 用户ID
     * @return 更新数量
     */
    int markAllAsRead(@Param("userId") Long userId);

    /**
     * 删除用户的通知
     *
     * @param userId   用户ID
     * @param notifyId 通知ID
     * @return 删除数量
     */
    int deleteByUserIdAndId(@Param("userId") Long userId, @Param("notifyId") Long notifyId);
}
