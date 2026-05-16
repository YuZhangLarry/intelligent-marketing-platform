package com.zy.aiIntelligent.domain.ai.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.zy.aiIntelligent.domain.ai.entities.ChatBot;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.service.ChatBotService;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI对话机器人控制器
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/bot")
@RequiredArgsConstructor
public class BotController {

    private final ChatBotService chatBotService;

    /**
     * 获取所有启用的机器人列表
     *
     * @return 机器人列表
     */
    @GetMapping("/list")
    public Result<List<ChatBot>> getBotList() {
        List<ChatBot> bots = chatBotService.getEnabledBots();
        return Result.success(bots);
    }

    /**
     * 根据botId获取机器人详情
     *
     * @param botId 机器人ID
     * @return 机器人详情
     */
    @GetMapping("/{botId}")
    public Result<ChatBot> getBotById(@PathVariable String botId) {
        ChatBot bot = chatBotService.getBotByBotId(botId);
        if (bot == null) {
            return Result.error("机器人不存在");
        }
        return Result.success(bot);
    }

    /**
     * 根据功能类型获取机器人
     *
     * @param functionType 功能类型
     * @return 机器人列表
     */
    @GetMapping("/function/{functionType}")
    public Result<List<ChatBot>> getBotsByFunctionType(@PathVariable String functionType) {
        try {
            FunctionType type = FunctionType.fromCode(functionType);
            List<ChatBot> bots = chatBotService.getBotsByFunctionType(type);
            return Result.success(bots);
        } catch (IllegalArgumentException e) {
            return Result.error("无效的功能类型: " + functionType);
        }
    }

    /**
     * 根据功能类型获取机器人详情（单个）
     *
     * @param functionType 功能类型
     * @return 机器人详情
     */
    @GetMapping("/detail/{functionType}")
    public Result<ChatBot> getBotDetailByFunctionType(@PathVariable String functionType) {
        try {
            FunctionType type = FunctionType.fromCode(functionType);
            ChatBot bot = chatBotService.getBotByFunctionType(type);
            if (bot == null) {
                return Result.error("该功能类型暂无可用机器人");
            }
            return Result.success(bot);
        } catch (IllegalArgumentException e) {
            return Result.error("无效的功能类型: " + functionType);
        }
    }
}
