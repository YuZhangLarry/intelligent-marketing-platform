package com.zy.aiIntelligent.domain.ai.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.alibaba.cloud.ai.graph.agent.Builder;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.factory.AgentBuilderFactory;
import com.zy.aiIntelligent.domain.ai.entities.AiMessage;
import com.zy.aiIntelligent.domain.ai.enums.FunctionType;
import com.zy.aiIntelligent.domain.ai.service.ChatService;
import com.zy.aiIntelligent.domain.ai.vo.AiMessageVO;
import com.zy.aiIntelligent.domain.ai.vo.ChatRequest;
import com.zy.aiIntelligent.domain.ai.vo.ChatResponse;
import com.zy.aiIntelligent.shared.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 聊天控制器
 *
 * @author: Larry
 * @Date: 2026/02/22
 * @Description: 提供 AI 对话 REST API
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /**
     * 普通聊天接口（非流式）
     * @param request 聊天请求
     * @return 聊天响应
     */
    @PostMapping
    public Result<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        log.info("收到聊天请求，消息长度: {}", request.getMessage().length());

        // 设置为非流式
        if (request.getStream() == null) {
            request.setStream(false);
        }

        ChatResponse response = chatService.chat(request);
        return Result.success(response);
    }

    /**
     * 流式聊天接口（SSE）
     *
     * @param request 聊天请求
     * @return SSE Emitter
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(@Valid @RequestBody ChatRequest request) {
        log.info("收到流式聊天请求，消息长度: {}", request.getMessage().length());

        // 设置为流式
        request.setStream(true);

        return chatService.streamChat(request);
    }

    /**
     * 多轮对话接口（推荐）
     * 自动保持对话上下文
     *
     * @param request 聊天请求
     * @return 聊天响应
     */
    @PostMapping("/conversation")
    public Result<ChatResponse> conversation(@Valid @RequestBody ChatRequest request) {
        log.info("收到多轮对话请求，会话ID: {}, 消息长度: {}",
                request.getConversationId(), request.getMessage().length());

        ChatResponse response = chatService.chat(request);
        return Result.success(response);
    }

    /**
     * 多轮对话流式接口
     *
     * @param request 聊天请求
     * @return SSE Emitter
     */
    @PostMapping(value = "/conversation/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamConversation(@Valid @RequestBody ChatRequest request) {
        log.info("收到多轮流式对话请求，会话ID: {}, 消息长度: {}",
                request.getConversationId(), request.getMessage().length());

        return chatService.streamChat(request);
    }

    /**
     * 清除会话记忆
     *
     * @param conversationId 会话ID
     * @return 成功响应
     */
    @DeleteMapping("/conversation/{conversationId}")
    public Result<Void> clearConversation(@PathVariable String conversationId) {
        log.info("清除会话记忆，会话ID: {}", conversationId);
        chatService.clearConversation(conversationId);
        return Result.success();
    }

    /**
     * 健康检查接口
     *
     * @return 成功响应
     */
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("AI Chat Service is running");
    }

    // ==================== 营销对话专用接口 ====================

    /**
     * 获取与指定机器人的对话历史（推荐使用）
     *
     * @param botId 机器人ID
     * @param limit 限制数量（默认最近10条）
     * @return 历史消息列表
     */
    @GetMapping("/bot/{botId}/history")
    @SaCheckLogin
    public Result<List<AiMessageVO>> getHistoryByBotId(
            @PathVariable String botId,
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<AiMessage> messages = chatService.getHistoryMessagesByBotId(botId, limit);

            // 转换为VO
            List<AiMessageVO> voList = messages.stream()
                    .map(this::convertToVO)
                    .collect(java.util.stream.Collectors.toList());

            return Result.success(voList);

        } catch (Exception e) {
            return Result.error("获取历史消息失败: " + e.getMessage());
        }
    }

    /**
     * 清除指定机器人的对话历史
     *
     * @param botId 机器人ID
     * @return 清除的消息数量
     */
    @DeleteMapping("/bot/{botId}/history")
    @SaCheckLogin
    public Result<Map<String, Integer>> clearHistoryByBotId(@PathVariable String botId) {
        try {
            int count = chatService.clearHistoryByBotId(botId);

            Map<String, Integer> result = new HashMap<>();
            result.put("count", count);

            return Result.success(result);

        } catch (Exception e) {
            return Result.error("清除历史消息失败: " + e.getMessage());
        }
    }

    /**
     * 获取营销对话历史（根据功能类型）
     *
     * @param functionType 功能类型
     * @param limit        限制数量
     * @return 历史消息列表
     */
    @GetMapping("/history")
    @SaCheckLogin
    public Result<List<AiMessageVO>> getHistory(
            @RequestParam String functionType,
            @RequestParam(defaultValue = "20") Integer limit) {
        try {
            List<AiMessage> messages = chatService.getHistoryMessages(functionType, limit);

            // 转换为VO
            List<AiMessageVO> voList = messages.stream()
                    .map(this::convertToVO)
                    .collect(java.util.stream.Collectors.toList());

            return Result.success(voList);

        } catch (IllegalArgumentException e) {
            return Result.error("无效的功能类型: " + functionType);
        }
    }

    /**
     * 清除营销对话历史
     *
     * @param functionType 功能类型
     * @return 清除的消息数量
     */
    @DeleteMapping("/history")
    @SaCheckLogin
    public Result<Map<String, Integer>> clearHistory(@RequestParam String functionType) {
        try {
            int count = chatService.clearHistory(functionType);

            Map<String, Integer> result = new HashMap<>();
            result.put("count", count);

            return Result.success(result);

        } catch (IllegalArgumentException e) {
            return Result.error("无效的功能类型: " + functionType);
        }
    }

    /**
     * 获取功能类型列表
     *
     * @return 功能类型列表
     */
    @GetMapping("/functions")
    public Result<Map<String, Object>> getFunctionTypes() {
        Map<String, Object> result = new HashMap<>();

        // 对话模式功能
        Map<String, String> dialogueFunctions = new HashMap<>();
        dialogueFunctions.put("STRATEGY_ANALYSIS", "营销策略分析");
        dialogueFunctions.put("CONSULTANT", "营销咨询顾问");

        // Agent模式功能
        Map<String, String> agentFunctions = new HashMap<>();
        agentFunctions.put("MARKETING_ASSISTANT", "智能营销助手");
        agentFunctions.put("MATERIAL_OPTIMIZE", "智能营销素材生成");

        result.put("dialogue", dialogueFunctions);
        result.put("agent", agentFunctions);

        return Result.success(result);
    }

    /**
     * 转换为VO
     */
    private AiMessageVO convertToVO(AiMessage message) {
        AiMessageVO vo = new AiMessageVO();
        vo.setId(message.getId());
        vo.setUserId(message.getUserId());
        vo.setBotId(message.getBotId());
        vo.setModeType(message.getModeType());
        vo.setFunctionType(message.getFunctionType());
        vo.setContent(message.getContent());
        vo.setRole(message.getRole());
        vo.setTaskId(message.getTaskId());
        vo.setIterationId(message.getIterationId());
        vo.setAssetId(message.getAssetId());
        vo.setTokens(message.getTokens());
        vo.setCreatedAt(message.getCreatedAt());
        return vo;
    }
}
