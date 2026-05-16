package com.zy.aiIntelligent.domain.ai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.ai.entities.ChatBot;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import com.zy.aiIntelligent.domain.ai.repositories.ChatBotMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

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

    // ==================== 管理端方法 ====================

    /**
     * 分页查询机器人列表
     *
     * @param page     页码
     * @param size     每页大小
     * @param keyword  搜索关键词
     * @return 分页结果
     */
    public IPage<ChatBot> pageBots(int page, int size, String keyword) {
        LambdaQueryWrapper<ChatBot> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ChatBot::getName, keyword)
                    .or().like(ChatBot::getDescription, keyword);
        }
        wrapper.orderByAsc(ChatBot::getSortOrder)
                .orderByDesc(ChatBot::getCreatedAt);
        return chatBotMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 获取所有机器人列表
     *
     * @return 机器人列表
     */
    public List<ChatBot> listAll() {
        return chatBotMapper.selectList(new LambdaQueryWrapper<ChatBot>()
                .orderByAsc(ChatBot::getSortOrder)
                .orderByDesc(ChatBot::getCreatedAt));
    }

    /**
     * 根据ID获取机器人
     *
     * @param id 机器人ID
     * @return 机器人实体
     */
    public ChatBot getById(Long id) {
        return chatBotMapper.selectById(id);
    }

    /**
     * 创建机器人
     *
     * @param bot 机器人实体
     * @return 创建的机器人
     */
    public ChatBot create(ChatBot bot) {
        log.info("创建机器人，name: {}", bot.getName());

        // 生成botId
        if (!StringUtils.hasText(bot.getBotId())) {
            bot.setBotId("bot_" + UUID.randomUUID().toString().replace("-", ""));
        }

        // 设置默认值
        if (bot.getStatus() == null) {
            bot.setStatus(1);
        }
        if (bot.getSortOrder() == null) {
            bot.setSortOrder(0);
        }

        chatBotMapper.insert(bot);
        log.info("创建机器人成功，id: {}, botId: {}", bot.getId(), bot.getBotId());
        return bot;
    }

    /**
     * 更新机器人
     *
     * @param id  机器人ID
     * @param bot 机器人实体
     * @return 更新后的机器人
     */
    public ChatBot update(Long id, ChatBot bot) {
        log.info("更新机器人，id: {}", id);

        ChatBot existing = getById(id);
        if (existing == null) {
            throw new IllegalArgumentException("机器人不存在，id: " + id);
        }

        // 更新字段
        if (StringUtils.hasText(bot.getName())) {
            existing.setName(bot.getName());
        }
        if (StringUtils.hasText(bot.getDescription())) {
            existing.setDescription(bot.getDescription());
        }
        if (bot.getAvatar() != null) {
            existing.setAvatar(bot.getAvatar());
        }
        if (StringUtils.hasText(bot.getIconBg())) {
            existing.setIconBg(bot.getIconBg());
        }
        if (StringUtils.hasText(bot.getSystemPrompt())) {
            existing.setSystemPrompt(bot.getSystemPrompt());
        }
        if (bot.getFunctionType() != null) {
            existing.setFunctionType(bot.getFunctionType());
        }
        if (bot.getModeType() != null) {
            existing.setModeType(bot.getModeType());
        }
        if (bot.getStatus() != null) {
            existing.setStatus(bot.getStatus());
        }
        if (bot.getSortOrder() != null) {
            existing.setSortOrder(bot.getSortOrder());
        }

        chatBotMapper.updateById(existing);
        log.info("更新机器人成功，id: {}", id);
        return existing;
    }

    /**
     * 删除机器人
     *
     * @param id 机器人ID
     */
    public void delete(Long id) {
        log.info("删除机器人，id: {}", id);

        ChatBot bot = getById(id);
        if (bot == null) {
            throw new IllegalArgumentException("机器人不存在，id: " + id);
        }

        chatBotMapper.deleteById(id);
        log.info("删除机器人成功，id: {}", id);
    }

    /**
     * 切换机器人状态
     *
     * @param id 机器人ID
     */
    public void toggleStatus(Long id) {
        ChatBot bot = getById(id);
        if (bot == null) {
            throw new IllegalArgumentException("机器人不存在，id: " + id);
        }

        bot.setStatus(bot.getStatus() == 1 ? 0 : 1);
        chatBotMapper.updateById(bot);
        log.info("切换机器人状态成功，id: {}, newStatus: {}", id, bot.getStatus());
    }
}
