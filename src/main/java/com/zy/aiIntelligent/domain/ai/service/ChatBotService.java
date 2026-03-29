package com.zy.aiIntelligent.domain.ai.service;

import com.zy.aiIntelligent.domain.ai.entities.ChatBot;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.repositories.ChatBotMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI对话机器人服务
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatBotService {

    private final ChatBotMapper chatBotMapper;

    /**
     * 获取所有启用的机器人
     *
     * @return 机器人列表
     */
    public List<ChatBot> getEnabledBots() {
        return chatBotMapper.selectEnabledBots();
    }

    /**
     * 根据功能类型获取机器人
     *
     * @param functionType 功能类型
     * @return 机器人列表
     */
    public List<ChatBot> getBotsByFunctionType(FunctionType functionType) {
        return chatBotMapper.selectByFunctionType(functionType.name());
    }

    /**
     * 根据botId获取机器人
     *
     * @param botId 机器人ID
     * @return 机器人实体
     */
    public ChatBot getBotByBotId(String botId) {
        return chatBotMapper.selectByBotId(botId);
    }

    /**
     * 根据功能类型获取单个机器人（取第一个）
     *
     * @param functionType 功能类型
     * @return 机器人实体，不存在则返回null
     */
    public ChatBot getBotByFunctionType(FunctionType functionType) {
        List<ChatBot> bots = getBotsByFunctionType(functionType);
        return bots.isEmpty() ? null : bots.get(0);
    }

    /**
     * 根据功能类型获取botId
     *
     * @param functionType 功能类型
     * @return botId，不存在则返回null
     */
    public String getBotIdByFunctionType(FunctionType functionType) {
        ChatBot bot = getBotByFunctionType(functionType);
        return bot != null ? bot.getBotId() : null;
    }
}
