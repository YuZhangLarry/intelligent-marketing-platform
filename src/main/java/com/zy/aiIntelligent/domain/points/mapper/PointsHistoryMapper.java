package com.zy.aiIntelligent.domain.points.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.points.entities.PointsHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 积分变动记录Mapper
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Mapper
public interface PointsHistoryMapper extends BaseMapper<PointsHistory> {

    /**
     * 查询用户在指定时间范围内的积分记录
     *
     * @param userId 用户ID
     * @param start  开始时间
     * @param end    结束时间
     * @return 积分记录列表
     */
    List<PointsHistory> selectByUserIdAndTimeBetween(@Param("userId") Long userId,
                                                      @Param("start") LocalDateTime start,
                                                      @Param("end") LocalDateTime end);

    /**
     * 统计用户在指定时间范围内的积分收入总额
     *
     * @param userId 用户ID
     * @param type   积分类型（1-收入）
     * @param start  开始时间
     * @param end    结束时间
     * @return 收入总额
     */
    BigDecimal sumAmountByUserIdAndTypeAndTimeBetween(@Param("userId") Long userId,
                                                        @Param("type") Integer type,
                                                        @Param("start") LocalDateTime start,
                                                        @Param("end") LocalDateTime end);

    /**
     * 统计用户在指定时间范围内按来源分组的积分次数
     *
     * @param userId 用户ID
     * @param source 积分来源
     * @param start  开始时间
     * @param end    结束时间
     * @return 次数
     */
    Long countByUserIdAndSourceAndTimeBetween(@Param("userId") Long userId,
                                               @Param("source") Integer source,
                                               @Param("start") LocalDateTime start,
                                               @Param("end") LocalDateTime end);

    /**
     * 统计用户在指定时间范围内按来源分组的积分总额
     *
     * @param userId 用户ID
     * @param source 积分来源
     * @param start  开始时间
     * @param end    结束时间
     * @return 总额
     */
    BigDecimal sumAmountByUserIdAndSourceAndTimeBetween(@Param("userId") Long userId,
                                                          @Param("source") Integer source,
                                                          @Param("start") LocalDateTime start,
                                                          @Param("end") LocalDateTime end);
}
