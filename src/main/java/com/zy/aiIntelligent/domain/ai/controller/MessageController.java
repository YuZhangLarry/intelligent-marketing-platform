package com.zy.aiIntelligent.domain.ai.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.zy.aiIntelligent.domain.ai.entities.AiMessage;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.enums.MessageRole;
import com.zy.aiIntelligent.domain.ai.enums.ModeType;
import com.zy.aiIntelligent.domain.ai.services.MessageService;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI消息控制器
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@RestController
@RequestMapping("/api/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /**
     * 获取用户最近的消息
     *
     * @param modeType 模式类型
     * @param limit    限制数量
     * @return 消息列表
     */
    @GetMapping("/recent")
    @SaCheckLogin
    public Result<List<AiMessage>> getRecentMessages(
            @RequestParam(required = false) String modeType,
            @RequestParam(defaultValue = "20") Integer limit) {
        try {
            ModeType type = modeType != null ? ModeType.fromCode(modeType) : ModeType.DIALOGUE;
            List<AiMessage> messages = messageService.getRecentMessages(type, limit);
            return Result.success(messages);
        } catch (Exception e) {
            log.error("获取最近消息失败", e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 根据任务ID查询消息列表
     *
     * @param taskId 任务ID
     * @return 消息列表
     */
    @GetMapping("/task/{taskId}")
    @SaCheckLogin
    public Result<List<AiMessage>> getMessagesByTaskId(@PathVariable String taskId) {
        try {
            List<AiMessage> messages = messageService.getMessagesByTaskId(taskId);
            return Result.success(messages);
        } catch (Exception e) {
            log.error("根据任务ID查询消息失败, taskId: {}", taskId, e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取Token统计
     *
     * @return Token统计信息
     */
    @GetMapping("/tokens")
    @SaCheckLogin
    public Result<Map<String, Object>> getTokenStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalTokens", messageService.getTotalTokens());
            stats.put("dialogueTokens", messageService.getTokensByMode(ModeType.DIALOGUE));
            stats.put("agentTokens", messageService.getTokensByMode(ModeType.AGENT));
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取Token统计失败", e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 删除消息
     *
     * @param messageId 消息ID
     * @return 操作结果
     */
    @DeleteMapping("/{messageId}")
    @SaCheckLogin
    public Result<Void> deleteMessage(@PathVariable Long messageId) {
        try {
            messageService.deleteMessage(messageId);
            return Result.success();
        } catch (Exception e) {
            log.error("删除消息失败, messageId: {}", messageId, e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }
}
