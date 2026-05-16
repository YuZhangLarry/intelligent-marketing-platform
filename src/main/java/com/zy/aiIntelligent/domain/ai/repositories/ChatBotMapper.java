package com.zy.aiIntelligent.domain.ai.repositories;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.ai.entities.ChatBot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI对话机器人Mapper
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Mapper
public interface ChatBotMapper extends BaseMapper<ChatBot> {

    /**
     * 查询所有启用的机器人
     *
     * @return 机器人列表
     */
    List<ChatBot> selectEnabledBots();

    /**
     * 根据功能类型查询机器人
     *
     * @param functionType 功能类型
     * @return 机器人列表
     */
    List<ChatBot> selectByFunctionType(@Param("functionType") String functionType);

    /**
     * 根据botId查询机器人
     *
     * @param botId 机器人ID
     * @return 机器人实体
     */
    ChatBot selectByBotId(@Param("botId") String botId);
}
