package com.zy.aiIntelligent.domain.points.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分VO
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsVO {

    /**
     * 积分ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 当前积分余额
     */
    private BigDecimal balance;

    /**
     * 累计获得积分
     */
    private BigDecimal totalIncome;

    /**
     * 累计消费积分
     */
    private BigDecimal totalExpense;

    /**
     * 当前等级
     */
    private Integer level;

    /**
     * 当前经验值
     */
    private Integer experience;

    /**
     * 下一等级所需经验值
     */
    private Integer nextLevelExp;

    /**
     * 升级进度百分比
     */
    private Integer levelProgress;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
