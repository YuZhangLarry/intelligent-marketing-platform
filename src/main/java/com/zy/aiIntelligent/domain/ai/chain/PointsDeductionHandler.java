package com.zy.aiIntelligent.domain.ai.chain;

import com.zy.aiIntelligent.domain.config.service.SystemConfigService;
import com.zy.aiIntelligent.domain.points.services.PointsService;
import com.zy.aiIntelligent.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 积分检查与扣除处理器
 *
 * @author AI Assistant
 * @since 2026-05-14
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PointsDeductionHandler implements AiRequestHandler {

    private final PointsService pointsService;
    private final SystemConfigService systemConfigService;

    @Override
    public void handle(AiRequestContext context) {
        // 未配置积分配置键则跳过
        if (context.getPointsConfigKey() == null) {
            return;
        }
        // 无用户ID则跳过
        if (context.getUserId() == null) {
            return;
        }

        int cost = systemConfigService.getInteger(context.getPointsConfigKey(), context.getDefaultPointsCost());
        BigDecimal costDecimal = new BigDecimal(cost);

        // 检查积分是否足够
        if (!pointsService.hasEnoughPoints(context.getUserId(), costDecimal)) {
            String msg;
            if (context.getInsufficientMessage() != null) {
                msg = String.format(context.getInsufficientMessage(), cost);
            } else {
                msg = "积分不足，需要" + cost + "积分，当前余额不足，请先充值";
            }
            throw new BusinessException(402, msg);
        }

        // 扣减积分
        String remark = String.format(
                context.getRemarkTemplate() != null ? context.getRemarkTemplate() : "AI消耗%d积分",
                cost);
        pointsService.deductPoints(context.getUserId(), costDecimal, context.getPointsSource(),
                context.getRefId(), context.getRefType(), remark);
    }
}
