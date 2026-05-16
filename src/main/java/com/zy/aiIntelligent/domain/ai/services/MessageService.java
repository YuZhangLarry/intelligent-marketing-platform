package com.zy.aiIntelligent.domain.ai.services;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zy.aiIntelligent.domain.ai.entities.AiMessage;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import com.zy.aiIntelligent.domain.ai.repositories.AiMessageMapper;
import com.zy.aiIntelligent.shared.context.UserContext;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI消息服务
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@Service
public class MessageService {

    @Resource
    private AiMessageMapper aiMessageMapper;

    /**
     * 获取当前用户ID（Long类型）
     */
    private Long getCurrentUserId() {
        String userIdStr = UserContext.getUserId();
        if (userIdStr == null) {
            throw new IllegalStateException("用户未登录");
        }
        try {
            return Long.valueOf(userIdStr);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("无效的用户ID: " + userIdStr);
        }
    }

    /**
     * 保存用户消息
     *
     * @param modeType    模式类型
     * @param functionType 功能类型
     * @param content     消息内容
     * @return 消息ID
     */
    public Long saveUserMessage(ModeType modeType, FunctionType functionType, String content) {
        AiMessage message = new AiMessage();
        message.setUserId(getCurrentUserId());
        message.setModeType(modeType);
        message.setFunctionType(functionType);
        message.setContent(content);
        message.setRole(MessageRole.USER);
        message.setTokens(0);
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());

        aiMessageMapper.insert(message);
        log.info("保存用户消息成功, messageId: {}, userId: {}, functionType: {}",
                message.getId(), message.getUserId(), functionType);

        return message.getId();
    }

    /**
     * 保存助手消息
     *
     * @param modeType    模式类型
     * @param functionType 功能类型
     * @param content     消息内容
     * @param tokens      Token消耗量
     * @return 消息ID
     */
    public Long saveAssistantMessage(ModeType modeType, FunctionType functionType, String content, Integer tokens) {
        AiMessage message = new AiMessage();
        message.setUserId(getCurrentUserId());
        message.setModeType(modeType);
        message.setFunctionType(functionType);
        message.setContent(content);
        message.setRole(MessageRole.ASSISTANT);
        message.setTokens(tokens != null ? tokens : 0);
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());

        aiMessageMapper.insert(message);
        log.info("保存助手消息成功, messageId: {}, userId: {}, functionType: {}, tokens: {}",
                message.getId(), message.getUserId(), functionType, tokens);

        return message.getId();
    }

    /**
     * 保存Agent任务消息
     *
     * @param functionType 功能类型
     * @param taskId       任务ID
     * @param content      消息内容
     * @param role         角色
     * @return 消息ID
     */
    public Long saveAgentMessage(FunctionType functionType, String taskId, String content, MessageRole role) {
        AiMessage message = new AiMessage();
        message.setUserId(getCurrentUserId());
        message.setModeType(ModeType.AGENT);
        message.setFunctionType(functionType);
        message.setContent(content);
        message.setRole(role);
        message.setTaskId(taskId);
        message.setTokens(0);
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());

        aiMessageMapper.insert(message);
        log.info("保存Agent消息成功, messageId: {}, taskId: {}, role: {}", message.getId(), taskId, role);

        return message.getId();
    }

    /**
     * 保存创作消息（带资产关联）
     *
     * @param functionType 功能类型
     * @param content      消息内容
     * @param assetId      资产ID
     * @param iterationId  迭代ID（可选）
     * @return 消息ID
     */
    public Long saveCreationMessage(FunctionType functionType, String content, Long assetId, String iterationId) {
        AiMessage message = new AiMessage();
        message.setUserId(getCurrentUserId());
        message.setModeType(ModeType.CREATION);
        message.setFunctionType(functionType);
        message.setContent(content);
        message.setRole(MessageRole.ASSISTANT);
        message.setAssetId(assetId);
        message.setIterationId(iterationId);
        message.setTokens(0);
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());

        aiMessageMapper.insert(message);
        log.info("保存创作消息成功, messageId: {}, functionType: {}, assetId: {}",
                message.getId(), functionType, assetId);

        return message.getId();
    }

    /**
     * 更新消息Token数
     *
     * @param messageId 消息ID
     * @param tokens    Token数
     */
    public void updateTokens(Long messageId, Integer tokens) {
        AiMessage message = new AiMessage();
        message.setId(messageId);
        message.setTokens(tokens);
        message.setUpdatedAt(LocalDateTime.now());
        aiMessageMapper.updateById(message);
        log.debug("更新消息Token数, messageId: {}, tokens: {}", messageId, tokens);
    }

    /**
     * 根据任务ID查询消息列表
     *
     * @param taskId 任务ID
     * @return 消息列表
     */
    public List<AiMessage> getMessagesByTaskId(String taskId) {
        return aiMessageMapper.selectByTaskId(taskId);
    }

    /**
     * 查询用户最近的消息
     *
     * @param modeType 模式类型
     * @param limit    限制数量
     * @return 消息列表
     */
    public List<AiMessage> getRecentMessages(ModeType modeType, Integer limit) {
        return aiMessageMapper.selectByUserIdAndModeType(
                getCurrentUserId(),
                modeType.name(),
                limit
        );
    }

    /**
     * 统计用户Token消耗总量
     *
     * @return Token总量
     */
    public Integer getTotalTokens() {
        return aiMessageMapper.sumTokensByUserId(getCurrentUserId());
    }

    /**
     * 统计指定模式的Token消耗量
     *
     * @param modeType 模式类型
     * @return Token总量
     */
    public Integer getTokensByMode(ModeType modeType) {
        return aiMessageMapper.sumTokensByUserIdAndModeType(getCurrentUserId(), modeType.name());
    }

    /**
     * 删除消息（逻辑删除）
     *
     * @param messageId 消息ID
     */
    public void deleteMessage(Long messageId) {
        aiMessageMapper.deleteById(messageId);
        log.info("删除消息成功, messageId: {}", messageId);
    }
}
