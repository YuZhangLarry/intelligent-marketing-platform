package com.zy.aiIntelligent.domain.points.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 充值响应
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RechargeResponse {

    /**
     * 充值订单号
     */
    private String orderNo;

    /**
     * 获得的基础积分
     */
    private Integer basePoints;

    /**
     * 赠送积分
     */
    private Integer bonusPoints;

    /**
     * 总获得积分
     */
    private Integer totalPoints;

    /**
     * 当前积分余额
     */
    private BigDecimal balance;

    /**
     * 支付方式
     */
    private String paymentMethod;

    /**
     * 套餐名称
     */
    private String packageName;
}
