package com.zy.aiIntelligent.domain.ai.repositories;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.ai.entities.MarketingSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 营销会话Mapper
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Mapper
public interface MarketingSessionMapper extends BaseMapper<MarketingSession> {

    /**
     * 查询用户的活跃会话列表
     *
     * @param userId 用户ID
     * @return 会话列表
     */
    List<MarketingSession> selectActiveSessionsByUserId(@Param("userId") Long userId);

    /**
     * 软删除会话
     *
     * @param sessionId 会话ID
     * @param userId 用户ID
     * @return 更新行数
     */
    int softDelete(@Param("sessionId") String sessionId, @Param("userId") Long userId);

    /**
     * 删除过期的会话
     *
     * @param expireAt 过期时间
     * @return 删除行数
     */
    int deleteExpiredSessions(@Param("expireAt") LocalDateTime expireAt);
}
