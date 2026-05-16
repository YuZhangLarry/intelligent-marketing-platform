package com.zy.aiIntelligent.domain.points.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 充值套餐VO
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RechargePackageVO {

    /**
     * 套餐ID
     */
    private Integer id;

    /**
     * 套餐名称
     */
    private String title;

    /**
     * 套餐描述
     */
    private String description;

    /**
     * 基础积分
     */
    private Integer points;

    /**
     * 赠送积分
     */
    private Integer bonus;

    /**
     * 价格（元）
     */
    private Integer price;

    /**
     * 原价（用于显示折扣）
     */
    private Integer originalPrice;

    /**
     * 是否推荐
     */
    private Boolean recommended;

    /**
     * 排序
     */
    private Integer sortOrder;
}
