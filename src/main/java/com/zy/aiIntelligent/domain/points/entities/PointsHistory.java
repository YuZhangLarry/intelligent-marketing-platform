package com.zy.aiIntelligent.domain.points.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import com.zy.aiIntelligent.domain.points.enums.PointsType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分变动记录实体
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("points_history")
public class PointsHistory {

    /**
     * 记录ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 积分类型：1-收入，2-支出
     */
    private Integer type;

    /**
     * 积分来源
     */
    private Integer source;

    /**
     * 变动积分数量
     */
    private BigDecimal amount;

    /**
     * 变动前余额
     */
    @TableField("before_balance")
    private BigDecimal beforeBalance;

    /**
     * 变动后余额
     */
    @TableField("after_balance")
    private BigDecimal afterBalance;

    /**
     * 关联业务ID
     */
    private String refId;

    /**
     * 关联业务类型
     */
    @TableField("ref_type")
    private String refType;

    /**
     * 备注说明
     */
    private String remark;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 获取积分类型枚举
     */
    public PointsType getTypeEnum() {
        return PointsType.fromCode(this.type);
    }

    /**
     * 获取积分来源枚举
     */
    public PointsSource getSourceEnum() {
        return PointsSource.fromCode(this.source);
    }
}
