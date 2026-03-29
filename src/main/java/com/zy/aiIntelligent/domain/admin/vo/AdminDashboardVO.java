package com.zy.aiIntelligent.domain.admin.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Admin Dashboard 统计数据 VO
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardVO {

    /**
     * 核心指标数据
     */
    private StatsData stats;

    /**
     * 趋势数据
     */
    private TrendData trendData;

    /**
     * 分布数据
     */
    private DistributionData distributionData;

    /**
     * 核心指标数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatsData {
        /**
         * 总用户数
         */
        private Integer totalUsers;

        /**
         * 今日新增用户
         */
        private Integer todayNewUsers;

        /**
         * 活跃用户数(DAU)
         */
        private Integer activeUsers;

        /**
         * 今日对话数
         */
        private Integer todayMessages;

        /**
         * 今日Token消耗
         */
        private Long todayTokens;

        /**
         * 今日生成资产数
         */
        private Integer todayAssets;

        /**
         * 今日充值金额
         */
        private BigDecimal todayRecharge;

        /**
         * 用户增长率（相比昨日）
         */
        private Double userGrowthRate;

        /**
         * Token增长率（相比昨日）
         */
        private Double tokenGrowthRate;

        /**
         * 充值增长率（相比昨日）
         */
        private Double rechargeGrowthRate;
    }

    /**
     * 趋势数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendData {
        /**
         * 用户增长趋势（近N日）
         */
        private List<DateValue> userTrend;

        /**
         * Token消耗趋势（近N日）
         */
        private List<DateValue> tokenTrend;

        /**
         * 充值趋势（近N日）
         */
        private List<DateValue> rechargeTrend;

        /**
         * 对话数趋势（近N日）
         */
        private List<DateValue> messageTrend;
    }

    /**
     * 分布数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DistributionData {
        /**
         * Bot使用分布
         */
        private List<NameValue> botUsage;

        /**
         * 资产类型分布
         */
        private List<NameValue> assetType;

        /**
         * 积分来源分布
         */
        private List<NameValue> pointsSource;
    }

    /**
     * 日期-值数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DateValue {
        /**
         * 日期（MM-dd格式）
         */
        private String date;

        /**
         * 数值
         */
        private Long value;

        /**
         * 日期
         */
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate fullDate;
    }

    /**
     * 名称-值数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NameValue {
        /**
         * 名称
         */
        private String name;

        /**
         * 数值
         */
        private Long value;

        /**
         * 百分比
         */
        private Double percentage;
    }
}
