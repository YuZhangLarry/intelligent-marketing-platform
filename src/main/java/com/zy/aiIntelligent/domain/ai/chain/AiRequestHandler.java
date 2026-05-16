package com.zy.aiIntelligent.domain.ai.chain;

/**
 * AI请求处理接口（责任链模式）
 *
 * @author AI Assistant
 * @since 2026-05-14
 */
public interface AiRequestHandler {

    /**
     * 处理AI请求
     *
     * @param context 请求上下文
     * @throws com.zy.aiIntelligent.shared.exception.BusinessException 处理失败时抛出
     */
    void handle(AiRequestContext context);
}
