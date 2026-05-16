package com.zy.aiIntelligent.domain.ai.repositories;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.ai.entities.AiMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI消息Mapper
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Mapper
public interface AiMessageMapper extends BaseMapper<AiMessage> {

    /**
     * 根据任务ID查询消息列表
     *
     * @param taskId 任务ID
     * @return 消息列表
     */
    List<AiMessage> selectByTaskId(@Param("taskId") String taskId);

    /**
     * 根据用户ID和模式类型查询消息列表
     *
     * @param userId   用户ID
     * @param modeType 模式类型
     * @param limit    限制数量
     * @return 消息列表
     */
    List<AiMessage> selectByUserIdAndModeType(@Param("userId") Long userId,
                                              @Param("modeType") String modeType,
                                              @Param("limit") Integer limit);

    /**
     * 查询用户在指定时间范围的消息列表
     *
     * @param userId 用户ID
     * @param start  开始时间
     * @param end    结束时间
     * @return 消息列表
     */
    List<AiMessage> selectByUserIdAndTimeRange(@Param("userId") Long userId,
                                               @Param("start") LocalDateTime start,
                                               @Param("end") LocalDateTime end);

    /**
     * 统计用户Token消耗总量
     *
     * @param userId 用户ID
     * @return Token总量
     */
    Integer sumTokensByUserId(@Param("userId") Long userId);

    /**
     * 统计指定模式的Token消耗量
     *
     * @param userId   用户ID
     * @param modeType 模式类型
     * @return Token总量
     */
    Integer sumTokensByUserIdAndModeType(@Param("userId") Long userId,
                                          @Param("modeType") String modeType);

    /**
     * 根据模式类型查询用户最近的消息
     *
     * @param userId   用户ID
     * @param modeType 模式类型
     * @param limit    限制数量
     * @return 消息列表
     */
    List<AiMessage> selectRecentByUserIdAndModeType(@Param("userId") Long userId,
                                                    @Param("modeType") String modeType,
                                                    @Param("limit") Integer limit);

    /**
     * 根据用户ID和机器人ID查询最近的消息（用于多轮对话上下文）
     *
     * @param userId 用户ID
     * @param botId  机器人ID
     * @param limit  限制数量（最近N条）
     * @return 消息列表
     */
    List<AiMessage> selectRecentByUserIdAndBotId(@Param("userId") Long userId,
                                                 @Param("botId") String botId,
                                                 @Param("limit") Integer limit);

    /**
     * 根据用户ID和功能类型查询最近的消息（用于同功能类型对话历史共享）
     *
     * @param userId       用户ID
     * @param functionType 功能类型
     * @param limit        限制数量（最近N条）
     * @return 消息列表
     */
    List<AiMessage> selectRecentByUserIdAndFunctionType(@Param("userId") Long userId,
                                                         @Param("functionType") String functionType,
                                                         @Param("limit") Integer limit);
}
