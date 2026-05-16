package com.zy.aiIntelligent.domain.points.vo;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 积分变动命令
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsChangeCmd {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 积分数量（正数为增加，负数为扣减）
     */
    @NotNull(message = "积分数量不能为空")
    private BigDecimal amount;

    /**
     * 关联业务ID
     */
    private String refId;

    /**
     * 关联业务类型
     */
    private String refType;

    /**
     * 备注说明
     */
    private String remark;
}
