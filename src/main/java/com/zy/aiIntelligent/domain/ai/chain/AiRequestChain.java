package com.zy.aiIntelligent.domain.ai.chain;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * AI请求处理责任链
 * 按顺序执行所有注册的处理器（敏感词过滤 → 积分检查扣除 → ...）
 *
 * @author AI Assistant
 * @since 2026-05-14
 */
@Slf4j
@Component
public class AiRequestChain {

    private final List<AiRequestHandler> handlers;

    public AiRequestChain(SensitiveWordFilterHandler filterHandler,
                          PointsDeductionHandler pointsHandler) {
        this.handlers = List.of(filterHandler, pointsHandler);
    }

    /**
     * 执行责任链，依次调用每个处理器
     *
     * @param context 请求上下文
     * @throws com.zy.aiIntelligent.shared.exception.BusinessException 处理器抛出的业务异常
     */
    public void execute(AiRequestContext context) {
        for (AiRequestHandler handler : handlers) {
            handler.handle(context);
        }
    }
}
