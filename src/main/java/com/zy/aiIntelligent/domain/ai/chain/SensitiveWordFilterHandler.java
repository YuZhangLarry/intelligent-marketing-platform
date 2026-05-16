package com.zy.aiIntelligent.domain.ai.chain;

import com.zy.aiIntelligent.infrastructure.content.ContentFilterService;
import com.zy.aiIntelligent.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 敏感词过滤处理器
 *
 * @author AI Assistant
 * @since 2026-05-14
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SensitiveWordFilterHandler implements AiRequestHandler {

    private final ContentFilterService contentFilterService;

    @Override
    public void handle(AiRequestContext context) {
        String content = context.getContent();
        if (content == null || content.isEmpty()) {
            return;
        }

        List<String> matchedWords = contentFilterService.findSensitiveWords(content);
        if (!matchedWords.isEmpty()) {
            log.warn("检测到违禁词，匹配词: {}", matchedWords);
            throw new BusinessException(400, "您的消息包含敏感内容，请修改后重试");
        }
    }
}
