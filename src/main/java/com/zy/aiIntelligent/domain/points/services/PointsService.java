package com.zy.aiIntelligent.domain.points.services;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.points.entities.Points;
import com.zy.aiIntelligent.domain.points.entities.PointsHistory;
import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import com.zy.aiIntelligent.domain.points.enums.PointsType;
import com.zy.aiIntelligent.domain.points.mapper.PointsHistoryMapper;
import com.zy.aiIntelligent.domain.points.mapper.PointsMapper;
import com.zy.aiIntelligent.domain.points.vo.RechargePackageVO;
import com.zy.aiIntelligent.domain.points.vo.RechargeResponse;
import com.zy.aiIntelligent.domain.user.entities.User;
import com.zy.aiIntelligent.domain.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 积分服务
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PointsService {

    private final PointsMapper pointsMapper;
    private final PointsHistoryMapper pointsHistoryMapper;
    private final UserMapper userMapper;

    /**
     * 获取用户积分账户，如果不存在则创建
     *
     * @param userId 用户ID
     * @return 积分账户
     */
    public Points getUserPoints(Long userId) {
        LambdaQueryWrapper<Points> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Points::getUserId, userId);
        Points points = pointsMapper.selectOne(wrapper);
        if (points == null) {
            return createUserPoints(userId);
        }
        return points;
    }

    /**
     * 创建用户积分账户
     *
     * @param userId 用户ID
     * @return 积分账户
     */
    @Transactional(rollbackFor = Exception.class)
    public Points createUserPoints(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        Points points = Points.builder()
                .userId(userId)
                .balance(BigDecimal.ZERO)
                .totalIncome(BigDecimal.ZERO)
                .totalExpense(BigDecimal.ZERO)
                .level(1)
                .experience(0)
                .deleted(false)
                .createdAt(now)
                .updatedAt(now)
                .build();
        pointsMapper.insert(points);
        return points;
    }

    /**
     * 增加积分
     *
     * @param userId      用户ID
     * @param amount      积分数量
     * @param source      积分来源
     * @param refId       关联业务ID
     * @param refType     关联业务类型
     * @param remark      备注
     */
    @Transactional(rollbackFor = Exception.class)
    public void addPoints(Long userId, BigDecimal amount, PointsSource source, String refId, String refType, String remark) {
        log.info("增加积分，userId: {}, amount: {}, source: {}", userId, amount, source);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("积分数量必须大于0");
        }

        Points points = getUserPoints(userId);
        BigDecimal beforeBalance = points.getBalance();
        BigDecimal afterBalance = beforeBalance.add(amount);

        // 计算经验值和等级
        int earnedExp = amount.intValue();
        int currentExp = points.getExperience() + earnedExp;
        int currentLevel = points.getLevel();

        // 简单的等级计算：每级需要的经验值 = 等级 * 100
        int requiredExp = currentLevel * 100;
        while (currentExp >= requiredExp) {
            currentExp -= requiredExp;
            currentLevel++;
            requiredExp = currentLevel * 100;
        }

        // 更新积分账户
        LocalDateTime now = LocalDateTime.now();
        pointsMapper.updateBalance(points.getId(), afterBalance, amount, null, currentExp, currentLevel, now);

        // 记录积分变动
        recordHistory(userId, PointsType.INCOME, source, amount, beforeBalance, afterBalance, refId, refType, remark);

        log.info("增加积分成功，userId: {}, afterBalance: {}", userId, afterBalance);
    }

    /**
     * 扣减积分
     *
     * @param userId      用户ID
     * @param amount      积分数量
     * @param source      积分来源
     * @param refId       关联业务ID
     * @param refType     关联业务类型
     * @param remark      备注
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deductPoints(Long userId, BigDecimal amount, PointsSource source, String refId, String refType, String remark) {
        log.info("扣减积分，userId: {}, amount: {}, source: {}", userId, amount, source);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("积分数量必须大于0");
        }

        Points points = getUserPoints(userId);
        BigDecimal beforeBalance = points.getBalance();

        if (beforeBalance.compareTo(amount) < 0) {
            log.warn("积分余额不足，userId: {}, balance: {}, amount: {}", userId, beforeBalance, amount);
            return false;
        }

        BigDecimal afterBalance = beforeBalance.subtract(amount);

        // 更新积分账户
        LocalDateTime now = LocalDateTime.now();
        pointsMapper.updateBalance(points.getId(), afterBalance, null, amount,
                points.getExperience(), points.getLevel(), now);

        // 记录积分变动
        recordHistory(userId, PointsType.EXPENSE, source, amount, beforeBalance, afterBalance, refId, refType, remark);

        log.info("扣减积分成功，userId: {}, afterBalance: {}", userId, afterBalance);
        return true;
    }

    /**
     * 变更积分（通用方法，支持增加和扣减）
     *
     * @param userId      用户ID
     * @param amount      积分数量（正数为增加，负数为扣减）
     * @param type        积分类型
     * @param source      积分来源
     * @param remark      备注
     */
    @Transactional(rollbackFor = Exception.class)
    public void changePoints(Long userId, BigDecimal amount, PointsType type, PointsSource source, String remark) {
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            if (type == PointsType.INCOME) {
                addPoints(userId, amount, source, null, null, remark);
            } else {
                throw new IllegalArgumentException("正数积分必须使用收入类型");
            }
        } else if (amount.compareTo(BigDecimal.ZERO) < 0) {
            if (type == PointsType.EXPENSE) {
                deductPoints(userId, amount.abs(), source, null, null, remark);
            } else {
                throw new IllegalArgumentException("负数积分必须使用支出类型");
            }
        }
    }

    /**
     * 检查积分是否足够
     *
     * @param userId 用户ID
     * @param amount 积分数量
     * @return 是否足够
     */
    public boolean hasEnoughPoints(Long userId, BigDecimal amount) {
        Points points = getUserPoints(userId);
        return points.getBalance().compareTo(amount) >= 0;
    }

    /**
     * 获取用户积分余额
     *
     * @param userId 用户ID
     * @return 积分余额
     */
    public BigDecimal getBalance(Long userId) {
        return getUserPoints(userId).getBalance();
    }

    /**
     * 分页查询用户积分记录
     *
     * @param userId   用户ID
     * @param page     页码（从0开始）
     * @param size     每页大小
     * @return 积分记录列表
     */
    public List<PointsHistory> getUserHistory(Long userId, int page, int size) {
        LambdaQueryWrapper<PointsHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsHistory::getUserId, userId);
        wrapper.orderByDesc(PointsHistory::getCreatedAt);

        Page<PointsHistory> pageResult = pointsHistoryMapper.selectPage(new Page<>(page, size), wrapper);
        return pageResult.getRecords();
    }

    /**
     * 获取用户积分记录总数
     *
     * @param userId 用户ID
     * @return 记录总数
     */
    public Long getUserHistoryCount(Long userId) {
        LambdaQueryWrapper<PointsHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsHistory::getUserId, userId);
        return pointsHistoryMapper.selectCount(wrapper);
    }

    /**
     * 管理员分页查询所有用户积分记录
     *
     * @param page   页码（从1开始）
     * @param size   每页大小
     * @param keyword 搜索关键词（匹配用户ID或备注）
     * @param type   积分类型：1-收入，2-支出，null-全部
     * @return 分页结果
     */
    public Page<PointsHistory> pageAllHistory(int page, int size, String keyword, Integer type) {
        LambdaQueryWrapper<PointsHistory> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w
                .like(PointsHistory::getRemark, keyword)
                .or()
                .eq(PointsHistory::getUserId, safeParseLong(keyword))
            );
        }
        if (type != null && type > 0) {
            wrapper.eq(PointsHistory::getType, type);
        }
        wrapper.orderByDesc(PointsHistory::getCreatedAt);

        return pointsHistoryMapper.selectPage(new Page<>(page, size), wrapper);
    }

    private Long safeParseLong(String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    /**
     * 记录积分变动历史
     */
    private void recordHistory(Long userId, PointsType type, PointsSource source,
                               BigDecimal amount, BigDecimal beforeBalance, BigDecimal afterBalance,
                               String refId, String refType, String remark) {
        PointsHistory history = PointsHistory.builder()
                .userId(userId)
                .type(type.getCode())
                .source(source.getCode())
                .amount(amount)
                .beforeBalance(beforeBalance)
                .afterBalance(afterBalance)
                .refId(refId)
                .refType(refType)
                .remark(remark)
                .createdAt(LocalDateTime.now())
                .build();
        pointsHistoryMapper.insert(history);
    }

    /**
     * 每日签到获取积分
     *
     * @param userId 用户ID
     * @return 获得的积分
     */
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal dailyCheckIn(Long userId) {
        // 检查今日是否已签到
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        List<PointsHistory> todayRecords = pointsHistoryMapper.selectByUserIdAndTimeBetween(
                userId, startOfDay, endOfDay);
        boolean hasCheckedIn = todayRecords.stream()
                .anyMatch(h -> h.getSource().equals(PointsSource.DAILY_CHECK_IN.getCode()));

        if (hasCheckedIn) {
            throw new IllegalStateException("今日已签到");
        }

        // 检查连续签到天数
        int continuousDays = 1;
        LocalDateTime yesterdayStart = startOfDay.minusDays(1);
        LocalDateTime yesterdayEnd = startOfDay;
        List<PointsHistory> yesterdayRecords = pointsHistoryMapper.selectByUserIdAndTimeBetween(
                userId, yesterdayStart, yesterdayEnd);
        boolean checkedInYesterday = yesterdayRecords.stream()
                .anyMatch(h -> h.getSource().equals(PointsSource.DAILY_CHECK_IN.getCode()) ||
                             h.getSource().equals(PointsSource.CONTINUOUS_CHECK_IN.getCode()));

        if (checkedInYesterday) {
            // 计算连续签到天数
            continuousDays = calculateContinuousDays(userId);
        }

        // 根据连续签到天数确定积分
        BigDecimal points = calculateCheckInPoints(continuousDays);
        PointsSource source = continuousDays > 1 ? PointsSource.CONTINUOUS_CHECK_IN : PointsSource.DAILY_CHECK_IN;

        addPoints(userId, points, source, null, "CHECK_IN", "连续签到" + continuousDays + "天");

        return points;
    }

    /**
     * 计算连续签到天数
     */
    private int calculateContinuousDays(Long userId) {
        int days = 1;
        LocalDateTime checkDate = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);

        while (true) {
            checkDate = checkDate.minusDays(1);
            LocalDateTime startOfDay = checkDate;
            LocalDateTime endOfDay = startOfDay.plusDays(1);

            List<PointsHistory> records = pointsHistoryMapper.selectByUserIdAndTimeBetween(
                    userId, startOfDay, endOfDay);
            boolean hasCheckIn = records.stream()
                    .anyMatch(h -> h.getSource().equals(PointsSource.DAILY_CHECK_IN.getCode()) ||
                                 h.getSource().equals(PointsSource.CONTINUOUS_CHECK_IN.getCode()));

            if (hasCheckIn) {
                days++;
            } else {
                break;
            }
        }

        return days;
    }

    /**
     * 根据连续签到天数计算积分
     */
    private BigDecimal calculateCheckInPoints(int continuousDays) {
        // 连续签到奖励规则
        if (continuousDays >= 30) {
            return BigDecimal.valueOf(50);  // 连续30天及以上
        } else if (continuousDays >= 14) {
            return BigDecimal.valueOf(30);  // 连续14天及以上
        } else if (continuousDays >= 7) {
            return BigDecimal.valueOf(20);  // 连续7天及以上
        } else if (continuousDays >= 3) {
            return BigDecimal.valueOf(15);  // 连续3天及以上
        } else {
            return BigDecimal.valueOf(10);  // 普通签到
        }
    }

    /**
     * 管理员调整积分
     *
     * @param userId  用户ID
     * @param amount  调整数量（正数为增加，负数为扣减）
     * @param remark  备注
     */
    @Transactional(rollbackFor = Exception.class)
    public void adminAdjustPoints(Long userId, BigDecimal amount, String remark) {
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            addPoints(userId, amount, PointsSource.ADMIN_ADJUST, null, "ADMIN_ADJUST", remark);
        } else if (amount.compareTo(BigDecimal.ZERO) < 0) {
            deductPoints(userId, amount.abs(), PointsSource.ADMIN_ADJUST, null, "ADMIN_ADJUST", remark);
        }
    }

    /**
     * 检查用户今日是否已签到
     *
     * @param userId 用户ID
     * @return 是否已签到
     */
    public boolean hasCheckedInToday(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        List<PointsHistory> todayRecords = pointsHistoryMapper.selectByUserIdAndTimeBetween(
                userId, startOfDay, endOfDay);
        return todayRecords.stream()
                .anyMatch(h -> h.getSource().equals(PointsSource.DAILY_CHECK_IN.getCode()) ||
                             h.getSource().equals(PointsSource.CONTINUOUS_CHECK_IN.getCode()));
    }

    /**
     * 获取充值套餐列表
     *
     * @return 套餐列表
     */
    public List<RechargePackageVO> getRechargePackages() {
        List<RechargePackageVO> packages = new ArrayList<>();

        // 套餐1：体验礼包
        packages.add(RechargePackageVO.builder()
                .id(1)
                .title("体验礼包")
                .description("适合新手用户，体验基础功能")
                .points(60)
                .bonus(null)
                .price(6)
                .originalPrice(null)
                .recommended(false)
                .sortOrder(1)
                .build());

        // 套餐2：超值优惠
        packages.add(RechargePackageVO.builder()
                .id(2)
                .title("超值优惠")
                .description("性价比之选，满足日常使用需求")
                .points(200)
                .bonus(null)
                .price(18)
                .originalPrice(null)
                .recommended(false)
                .sortOrder(2)
                .build());

        // 套餐3：尊享套餐（推荐）
        packages.add(RechargePackageVO.builder()
                .id(3)
                .title("尊享套餐")
                .description("最受欢迎，畅享全部高级功能")
                .points(800)
                .bonus(100)
                .price(68)
                .originalPrice(98)
                .recommended(true)
                .sortOrder(3)
                .build());

        // 套餐4：至尊特权
        packages.add(RechargePackageVO.builder()
                .id(4)
                .title("至尊特权")
                .description("大额充值，特权服务一应俱全")
                .points(1300)
                .bonus(200)
                .price(98)
                .originalPrice(null)
                .recommended(false)
                .sortOrder(4)
                .build());

        return packages;
    }

    /**
     * 根据套餐ID获取套餐信息
     *
     * @param packageId 套餐ID
     * @return 套餐信息
     */
    public RechargePackageVO getRechargePackage(Integer packageId) {
        return getRechargePackages().stream()
                .filter(pkg -> pkg.getId().equals(packageId))
                .findFirst()
                .orElse(null);
    }

    /**
     * 积分充值
     *
     * @param userId        用户ID
     * @param packageId     套餐ID
     * @param paymentMethod 支付方式
     * @return 充值结果
     */
    @Transactional(rollbackFor = Exception.class)
    public RechargeResponse recharge(Long userId, Integer packageId, String paymentMethod) {
        log.info("用户充值，userId: {}, packageId: {}, paymentMethod: {}", userId, packageId, paymentMethod);

        // 获取套餐信息
        RechargePackageVO pkg = getRechargePackage(packageId);
        if (pkg == null) {
            throw new IllegalArgumentException("套餐不存在");
        }

        // 生成订单号
        String orderNo = generateOrderNo();

        // 计算总积分（基础积分 + 赠送积分）
        Integer totalPoints = pkg.getPoints();
        if (pkg.getBonus() != null && pkg.getBonus() > 0) {
            totalPoints += pkg.getBonus();
        }

        // 增加积分
        BigDecimal pointsToAdd = BigDecimal.valueOf(totalPoints);
        addPoints(userId, pointsToAdd, PointsSource.RECHARGE, orderNo, "RECHARGE",
                "充值-" + pkg.getTitle());

        // 获取充值后的余额
        Points points = getUserPoints(userId);

        // 构建响应
        return RechargeResponse.builder()
                .orderNo(orderNo)
                .basePoints(pkg.getPoints())
                .bonusPoints(pkg.getBonus() != null ? pkg.getBonus() : 0)
                .totalPoints(totalPoints)
                .balance(points.getBalance())
                .paymentMethod(paymentMethod)
                .packageName(pkg.getTitle())
                .build();
    }

    /**
     * 生成订单号
     *
     * @return 订单号
     */
    private String generateOrderNo() {
        return "RCH" + System.currentTimeMillis() + (int) (Math.random() * 10000);
    }

    /**
     * 获取用户支出记录列表（type=2）
     *
     * @param userId 用户ID
     * @param page   页码（从0开始）
     * @param size   每页大小
     * @return 支出记录列表
     */
    public List<PointsHistory> getExpenseRecords(Long userId, int page, int size) {
        LambdaQueryWrapper<PointsHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsHistory::getUserId, userId);
        wrapper.eq(PointsHistory::getType, PointsType.EXPENSE.getCode());
        wrapper.orderByDesc(PointsHistory::getCreatedAt);

        Page<PointsHistory> pageResult = pointsHistoryMapper.selectPage(new Page<>(page, size), wrapper);
        return pageResult.getRecords();
    }

    /**
     * 获取用户支出记录总数
     *
     * @param userId 用户ID
     * @return 记录总数
     */
    public Long getExpenseRecordCount(Long userId) {
        LambdaQueryWrapper<PointsHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsHistory::getUserId, userId);
        wrapper.eq(PointsHistory::getType, PointsType.EXPENSE.getCode());
        return pointsHistoryMapper.selectCount(wrapper);
    }

    /**
     * 批量获取用户ID到用户名的映射
     *
     * @param userIds 用户ID集合
     * @return userId -> username 映射
     */
    public Map<Long, String> getUsernameMap(Set<Long> userIds) {
        if (userIds.isEmpty()) return Collections.emptyMap();
        List<User> users = userMapper.selectBatchIds(userIds);
        return users.stream()
                .collect(Collectors.toMap(User::getId, User::getUsername, (a, b) -> a));
    }

    /**
     * 获取用户总支出积分
     *
     * @param userId 用户ID
     * @return 总支出积分
     */
    public Integer getTotalExpensePoints(Long userId) {
        List<PointsHistory> records = getExpenseRecords(userId, 0, Integer.MAX_VALUE);
        return records.stream()
                .map(PointsHistory::getAmount)
                .map(BigDecimal::intValue)
                .reduce(0, Integer::sum);
    }
}
