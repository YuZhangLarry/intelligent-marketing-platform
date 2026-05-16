package com.zy.aiIntelligent.domain.points.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 充值请求
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RechargeRequest {

    /**
     * 套餐ID
     */
    @NotNull(message = "套餐ID不能为空")
    private Integer packageId;

    /**
     * 支付方式：wechat-微信支付，alipay-支付宝
     */
    @NotBlank(message = "支付方式不能为空")
    private String paymentMethod;
}
