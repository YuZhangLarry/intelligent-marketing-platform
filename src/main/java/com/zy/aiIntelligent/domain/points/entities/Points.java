package com.zy.aiIntelligent.domain.points.entities;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分账户实体
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("points")
public class Points {

    /**
     * 积分ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 当前积分余额
     */
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    /**
     * 累计获得积分
     */
    @Builder.Default
    private BigDecimal totalIncome = BigDecimal.ZERO;

    /**
     * 累计消费积分
     */
    @Builder.Default
    private BigDecimal totalExpense = BigDecimal.ZERO;

    /**
     * 当前等级
     */
    @Builder.Default
    private Integer level = 1;

    /**
     * 当前经验值
     */
    @Builder.Default
    private Integer experience = 0;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    @Builder.Default
    @TableLogic
    private Boolean deleted = false;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * 删除时间
     */
    @TableField("deleted_at")
    private LocalDateTime deletedAt;
}
