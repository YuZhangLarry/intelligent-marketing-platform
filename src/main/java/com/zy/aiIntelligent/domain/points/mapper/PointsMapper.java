package com.zy.aiIntelligent.domain.points.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.points.entities.Points;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分Mapper
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Mapper
public interface PointsMapper extends BaseMapper<Points> {

    /**
     * 更新积分余额和统计
     *
     * @param id         积分ID
     * @param balance    新余额
     * @param income     累计收入增量（可为null）
     * @param expense    累计支出增量（可为null）
     * @param experience 经验值增量
     * @param level      新等级
     * @param updatedAt  更新时间
     * @return 影响行数
     */
    int updateBalance(@Param("id") Long id,
                      @Param("balance") BigDecimal balance,
                      @Param("income") BigDecimal income,
                      @Param("expense") BigDecimal expense,
                      @Param("experience") Integer experience,
                      @Param("level") Integer level,
                      @Param("updatedAt") LocalDateTime updatedAt);
}
