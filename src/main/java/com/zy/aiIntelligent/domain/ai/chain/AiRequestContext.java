package com.zy.aiIntelligent.domain.ai.chain;

import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import lombok.Builder;
import lombok.Data;

/**
 * AI请求上下文，封装责任链所需的所有参数
 *
 * @author AI Assistant
 * @since 2026-05-14
 */
@Data
@Builder
public class AiRequestContext {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 待检查的文本内容（用于敏感词过滤）
     */
    private String content;

    /**
     * 积分配置键（如 ai.chat_cost_per_request），为 null 则跳过积分扣减
     */
    private String pointsConfigKey;

    /**
     * 默认积分消耗（当配置不存在时使用）
     */
    private int defaultPointsCost;

    /**
     * 积分来源类型
     */
    private PointsSource pointsSource;

    /**
     * 关联业务ID
     */
    private String refId;

    /**
     * 关联业务类型
     */
    private String refType;

    /**
     * 积分不足时的提示信息模板（可选，为空则使用默认提示）
     */
    private String insufficientMessage;

    /**
     * 积分扣除备注模板（使用 String.format，%d 为消耗积分数）
     */
    private String remarkTemplate;
}
