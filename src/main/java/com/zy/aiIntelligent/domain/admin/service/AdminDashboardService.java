package com.zy.aiIntelligent.domain.admin.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zy.aiIntelligent.domain.ai.entities.AiMessage;
import com.zy.aiIntelligent.domain.ai.entities.ChatBot;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.repositories.AiMessageMapper;
import com.zy.aiIntelligent.domain.ai.repositories.ChatBotMapper;
import com.zy.aiIntelligent.domain.admin.vo.AdminDashboardVO;
import com.zy.aiIntelligent.domain.asset.entities.Asset;
import com.zy.aiIntelligent.domain.asset.enums.AssetType;
import com.zy.aiIntelligent.domain.asset.mapper.AssetMapper;
import com.zy.aiIntelligent.domain.points.entities.PointsHistory;
import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import com.zy.aiIntelligent.domain.points.enums.PointsType;
import com.zy.aiIntelligent.domain.points.mapper.PointsHistoryMapper;
import com.zy.aiIntelligent.domain.user.entities.User;
import com.zy.aiIntelligent.domain.user.enums.UserStatus;
import com.zy.aiIntelligent.domain.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Admin Dashboard 服务
 *
 * @author AI Assistant
 * @since 2026-03-30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final UserMapper userMapper;
    private final AiMessageMapper aiMessageMapper;
    private final AssetMapper assetMapper;
    private final PointsHistoryMapper pointsHistoryMapper;
    private final ChatBotMapper chatBotMapper;

    /**
     * 获取 Dashboard 概览数据
     */
    public AdminDashboardVO getDashboardOverview() {
        AdminDashboardVO dashboard = new AdminDashboardVO();

        // 获取核心指标
        dashboard.setStats(getStatsData());

        // 获取趋势数据（近7日）
        dashboard.setTrendData(getTrendData(7));

        // 获取分布数据
        dashboard.setDistributionData(getDistributionData());

        return dashboard;
    }

    /**
     * 获取核心指标数据
     */
    private AdminDashboardVO.StatsData getStatsData() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.with(LocalTime.MIN);
        LocalDateTime todayEnd = now.with(LocalTime.MAX);
        LocalDateTime yesterdayStart = todayStart.minusDays(1);
        LocalDateTime yesterdayEnd = todayStart.minusSeconds(1);

        // 总用户数
        Integer totalUsers = Math.toIntExact(userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getStatus, UserStatus.NORMAL.getCode())
        ));

        // 今日新增用户
        Integer todayNewUsers = Math.toIntExact(userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getStatus, UserStatus.NORMAL.getCode())
                        .ge(User::getCreatedAt, todayStart)
                        .le(User::getCreatedAt, todayEnd)
        ));

        // 昨日新增用户（用于计算增长率）
        Integer yesterdayNewUsers = Math.toIntExact(userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getStatus, UserStatus.NORMAL.getCode())
                        .ge(User::getCreatedAt, yesterdayStart)
                        .le(User::getCreatedAt, yesterdayEnd)
        ));

        // 活跃用户数（今日有登录或交互的用户）
        Integer activeUsers = Math.toIntExact(userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getStatus, UserStatus.NORMAL.getCode())
                        .ge(User::getLastLoginAt, todayStart)
        ));

        // 今日对话数（用户发送的消息数）
        Integer todayMessages = Math.toIntExact(aiMessageMapper.selectCount(
                new LambdaQueryWrapper<AiMessage>()
                        .eq(AiMessage::getRole, MessageRole.USER)
                        .ge(AiMessage::getCreatedAt, todayStart)
                        .le(AiMessage::getCreatedAt, todayEnd)
        ));

        // 昨日对话数
        Integer yesterdayMessages = Math.toIntExact(aiMessageMapper.selectCount(
                new LambdaQueryWrapper<AiMessage>()
                        .eq(AiMessage::getRole, MessageRole.USER)
                        .ge(AiMessage::getCreatedAt, yesterdayStart)
                        .le(AiMessage::getCreatedAt, yesterdayEnd)
        ));

        // 今日Token消耗
        List<AiMessage> todayMessagesWithTokens = aiMessageMapper.selectList(
                new LambdaQueryWrapper<AiMessage>()
                        .isNotNull(AiMessage::getTokens)
                        .ge(AiMessage::getCreatedAt, todayStart)
                        .le(AiMessage::getCreatedAt, todayEnd)
        );
        Long todayTokens = todayMessagesWithTokens.stream()
                .mapToLong(AiMessage::getTokens)
                .sum();

        // 昨日Token消耗
        List<AiMessage> yesterdayMessagesWithTokens = aiMessageMapper.selectList(
                new LambdaQueryWrapper<AiMessage>()
                        .isNotNull(AiMessage::getTokens)
                        .ge(AiMessage::getCreatedAt, yesterdayStart)
                        .le(AiMessage::getCreatedAt, yesterdayEnd)
        );
        Long yesterdayTokens = yesterdayMessagesWithTokens.stream()
                .mapToLong(AiMessage::getTokens)
                .sum();

        // 今日生成资产数
        Integer todayAssets = Math.toIntExact(assetMapper.selectCount(
                new LambdaQueryWrapper<Asset>()
                        .ge(Asset::getCreatedAt, todayStart)
                        .le(Asset::getCreatedAt, todayEnd)
        ));

        // 今日充值金额
        List<PointsHistory> todayRechargeList = pointsHistoryMapper.selectList(
                new LambdaQueryWrapper<PointsHistory>()
                        .eq(PointsHistory::getType, PointsType.INCOME.getCode())
                        .eq(PointsHistory::getSource, PointsSource.RECHARGE.getCode())
                        .ge(PointsHistory::getCreatedAt, todayStart)
                        .le(PointsHistory::getCreatedAt, todayEnd)
        );
        BigDecimal todayRecharge = todayRechargeList.stream()
                .map(PointsHistory::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 昨日充值金额
        List<PointsHistory> yesterdayRechargeList = pointsHistoryMapper.selectList(
                new LambdaQueryWrapper<PointsHistory>()
                        .eq(PointsHistory::getType, PointsType.INCOME.getCode())
                        .eq(PointsHistory::getSource, PointsSource.RECHARGE.getCode())
                        .ge(PointsHistory::getCreatedAt, yesterdayStart)
                        .le(PointsHistory::getCreatedAt, yesterdayEnd)
        );
        BigDecimal yesterdayRecharge = yesterdayRechargeList.stream()
                .map(PointsHistory::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算增长率
        double userGrowthRate = calculateGrowthRate(todayNewUsers, yesterdayNewUsers);
        double tokenGrowthRate = calculateGrowthRate(todayTokens.longValue(), yesterdayTokens.longValue());
        double rechargeGrowthRate = calculateGrowthRate(todayRecharge, yesterdayRecharge);

        return AdminDashboardVO.StatsData.builder()
                .totalUsers(totalUsers)
                .todayNewUsers(todayNewUsers)
                .activeUsers(activeUsers)
                .todayMessages(todayMessages)
                .todayTokens(todayTokens)
                .todayAssets(todayAssets)
                .todayRecharge(todayRecharge)
                .userGrowthRate(userGrowthRate)
                .tokenGrowthRate(tokenGrowthRate)
                .rechargeGrowthRate(rechargeGrowthRate)
                .build();
    }

    /**
     * 获取趋势数据
     */
    public AdminDashboardVO.TrendData getTrendData(int days) {
        List<AdminDashboardVO.DateValue> userTrend = new ArrayList<>();
        List<AdminDashboardVO.DateValue> tokenTrend = new ArrayList<>();
        List<AdminDashboardVO.DateValue> rechargeTrend = new ArrayList<>();
        List<AdminDashboardVO.DateValue> messageTrend = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(23, 59, 59);
            String dateStr = date.format(formatter);

            // 用户增长趋势
            Long newUsers = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .ge(User::getCreatedAt, dayStart)
                            .le(User::getCreatedAt, dayEnd)
            );
            userTrend.add(AdminDashboardVO.DateValue.builder()
                    .date(dateStr)
                    .fullDate(date)
                    .value(newUsers)
                    .build());

            // Token消耗趋势
            List<AiMessage> messagesWithTokens = aiMessageMapper.selectList(
                    new LambdaQueryWrapper<AiMessage>()
                            .isNotNull(AiMessage::getTokens)
                            .ge(AiMessage::getCreatedAt, dayStart)
                            .le(AiMessage::getCreatedAt, dayEnd)
            );
            Long tokens = messagesWithTokens.stream()
                    .mapToLong(AiMessage::getTokens)
                    .sum();
            tokenTrend.add(AdminDashboardVO.DateValue.builder()
                    .date(dateStr)
                    .fullDate(date)
                    .value(tokens)
                    .build());

            // 充值趋势
            List<PointsHistory> rechargeList = pointsHistoryMapper.selectList(
                    new LambdaQueryWrapper<PointsHistory>()
                            .eq(PointsHistory::getType, PointsType.INCOME.getCode())
                            .eq(PointsHistory::getSource, PointsSource.RECHARGE.getCode())
                            .ge(PointsHistory::getCreatedAt, dayStart)
                            .le(PointsHistory::getCreatedAt, dayEnd)
            );
            BigDecimal rechargeAmount = rechargeList.stream()
                    .map(PointsHistory::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            rechargeTrend.add(AdminDashboardVO.DateValue.builder()
                    .date(dateStr)
                    .fullDate(date)
                    .value(rechargeAmount.longValue())
                    .build());

            // 对话数趋势
            Integer messageCount = Math.toIntExact(aiMessageMapper.selectCount(
                    new LambdaQueryWrapper<AiMessage>()
                            .eq(AiMessage::getRole, MessageRole.USER)
                            .ge(AiMessage::getCreatedAt, dayStart)
                            .le(AiMessage::getCreatedAt, dayEnd)
            ));
            messageTrend.add(AdminDashboardVO.DateValue.builder()
                    .date(dateStr)
                    .fullDate(date)
                    .value(messageCount.longValue())
                    .build());
        }

        return AdminDashboardVO.TrendData.builder()
                .userTrend(userTrend)
                .tokenTrend(tokenTrend)
                .rechargeTrend(rechargeTrend)
                .messageTrend(messageTrend)
                .build();
    }

    /**
     * 获取分布数据
     */
    public AdminDashboardVO.DistributionData getDistributionData() {
        // Bot使用分布
        List<AdminDashboardVO.NameValue> botUsage = getBotUsage();

        // 资产类型分布
        List<AdminDashboardVO.NameValue> assetType = getAssetTypeDistribution();

        // 积分来源分布
        List<AdminDashboardVO.NameValue> pointsSource = getPointsSourceDistribution();

        return AdminDashboardVO.DistributionData.builder()
                .botUsage(botUsage)
                .assetType(assetType)
                .pointsSource(pointsSource)
                .build();
    }

    /**
     * 获取Bot使用分布
     */
    private List<AdminDashboardVO.NameValue> getBotUsage() {
        // 查询所有启用的Bot
        List<ChatBot> bots = chatBotMapper.selectList(
                new LambdaQueryWrapper<ChatBot>()
                        .eq(ChatBot::getStatus, 1)
        );

        List<AdminDashboardVO.NameValue> result = new ArrayList<>();
        long totalMessages = 0;

        // 计算每个Bot的消息数量
        for (ChatBot bot : bots) {
            Long count = aiMessageMapper.selectCount(
                    new LambdaQueryWrapper<AiMessage>()
                            .eq(AiMessage::getBotId, bot.getBotId())
            );
            totalMessages += count;
            result.add(AdminDashboardVO.NameValue.builder()
                    .name(bot.getName())
                    .value(count)
                    .build());
        }

        // 计算百分比
        long finalTotalMessages = totalMessages;
        result = result.stream()
                .peek(item -> item.setPercentage(finalTotalMessages > 0 ?
                        (item.getValue() * 100.0 / finalTotalMessages) : 0.0))
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .collect(Collectors.toList());

        return result;
    }

    /**
     * 获取资产类型分布
     */
    private List<AdminDashboardVO.NameValue> getAssetTypeDistribution() {
        List<AdminDashboardVO.NameValue> result = new ArrayList<>();

        long totalCount = assetMapper.selectCount(
                new LambdaQueryWrapper<Asset>()
        );

        for (AssetType type : AssetType.values()) {
            Long count = assetMapper.selectCount(
                    new LambdaQueryWrapper<Asset>()
                            .eq(Asset::getType, type.getCode())
            );
            result.add(AdminDashboardVO.NameValue.builder()
                    .name(type.getDescription())
                    .value(count)
                    .percentage(totalCount > 0 ? (count * 100.0 / totalCount) : 0.0)
                    .build());
        }

        return result.stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .collect(Collectors.toList());
    }

    /**
     * 获取积分来源分布
     */
    private List<AdminDashboardVO.NameValue> getPointsSourceDistribution() {
        List<AdminDashboardVO.NameValue> result = new ArrayList<>();

        List<PointsHistory> allHistory = pointsHistoryMapper.selectList(
                new LambdaQueryWrapper<PointsHistory>()
                        .eq(PointsHistory::getType, PointsType.INCOME.getCode())
        );

        // 按来源分组
        Map<Integer, Long> sourceCount = allHistory.stream()
                .collect(Collectors.groupingBy(PointsHistory::getSource, Collectors.counting()));

        long totalCount = allHistory.size();

        for (PointsSource source : PointsSource.values()) {
            Long count = sourceCount.getOrDefault(source.getCode(), 0L);
            result.add(AdminDashboardVO.NameValue.builder()
                    .name(source.getDescription())
                    .value(count)
                    .percentage(totalCount > 0 ? (count * 100.0 / totalCount) : 0.0)
                    .build());
        }

        return result.stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .collect(Collectors.toList());
    }

    /**
     * 计算增长率
     */
    private double calculateGrowthRate(long todayValue, long yesterdayValue) {
        if (yesterdayValue == 0) {
            return todayValue > 0 ? 100.0 : 0.0;
        }
        return ((double) (todayValue - yesterdayValue) / yesterdayValue) * 100;
    }

    /**
     * 计算增长率（BigDecimal版本）
     */
    private double calculateGrowthRate(BigDecimal todayValue, BigDecimal yesterdayValue) {
        if (yesterdayValue == null || yesterdayValue.compareTo(BigDecimal.ZERO) == 0) {
            return (todayValue != null && todayValue.compareTo(BigDecimal.ZERO) > 0) ? 100.0 : 0.0;
        }
        return todayValue.subtract(yesterdayValue)
                .divide(yesterdayValue, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
    }
}
