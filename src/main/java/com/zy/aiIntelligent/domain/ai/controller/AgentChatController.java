package com.zy.aiIntelligent.domain.ai.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.zy.aiIntelligent.domain.ai.service.AgentChatService;
import com.zy.aiIntelligent.domain.ai.vo.AgentChatRequest;
import com.zy.aiIntelligent.domain.ai.vo.AgentStreamResponse;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Agent聊天控制器
 * 提供Agent模式聊天的REST API，支持思考过程实时推送、信息补充交互等
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/agent")
@RequiredArgsConstructor
public class AgentChatController {

    private final AgentChatService agentChatService;

    /**
     * 获取可用的Agent类型列表
     */
    @GetMapping("/types")
    public Result<Map<String, Object>> getAgentTypes() {
        return Result.success(agentChatService.getAgentTypes());
    }

    /**
     * 获取指定Agent的配置信息
     */
    @GetMapping("/config/{agentType}")
    public Result<Map<String, Object>> getAgentConfig(@PathVariable String agentType) {
        try {
            return Result.success(agentChatService.getAgentConfig(agentType));
        } catch (IllegalArgumentException e) {
            return Result.error("不支持的Agent类型: " + agentType);
        }
    }

    /**
     * Agent聊天（流式，SSE）
     * 支持思考过程实时推送、信息补充交互
     *
     * @param request 聊天请求
     * @return SSE Emitter
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @SaCheckLogin
    public SseEmitter streamChat(@RequestBody AgentChatRequest request) {
        log.info("收到Agent聊天请求，类型: {}, 会话ID: {}",
                request.getAgentType(), request.getSessionId());

        return agentChatService.streamChat(request);
    }

    /**
     * 发送补充信息（用于交互式Agent）
     *
     * @param sessionId 会话ID
     * @param request 补充信息请求
     * @return SSE Emitter
     */
    @PostMapping(value = "/session/{sessionId}/info/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @SaCheckLogin
    public SseEmitter submitAdditionalInfo(
            @PathVariable String sessionId,
            @RequestBody Map<String, Object> request) {
        log.info("收到补充信息，会话ID: {}", sessionId);

        String message = (String) request.get("message");
        @SuppressWarnings("unchecked")
        Map<String, Object> info = (Map<String, Object>) request.get("info");

        return agentChatService.submitAdditionalInfo(sessionId, message, info);
    }

    /**
     * 获取会话状态
     *
     * @param sessionId 会话ID
     * @return 会话状态
     */
    @GetMapping("/session/{sessionId}/status")
    @SaCheckLogin
    public Result<Map<String, Object>> getSessionStatus(@PathVariable String sessionId) {
        try {
            return Result.success(agentChatService.getSessionStatus(sessionId));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 结束会话
     *
     * @param sessionId 会话ID
     * @return 成功响应
     */
    @DeleteMapping("/session/{sessionId}")
    @SaCheckLogin
    public Result<Void> endSession(@PathVariable String sessionId) {
        agentChatService.endSession(sessionId);
        return Result.success();
    }

    /**
     * 获取会话历史
     *
     * @param agentType Agent类型
     * @param limit 限制数量
     * @return 历史消息列表
     */
    @GetMapping("/history")
    @SaCheckLogin
    public Result<List<Map<String, Object>>> getHistory(
            @RequestParam String agentType,
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(agentChatService.getHistory(agentType, limit));
    }

    /**
     * 清除历史记录
     *
     * @param agentType Agent类型
     * @return 清除的记录数
     */
    @DeleteMapping("/history")
    @SaCheckLogin
    public Result<Map<String, Integer>> clearHistory(@RequestParam String agentType) {
        int count = agentChatService.clearHistory(agentType);
        Map<String, Integer> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("Agent Chat Service is running");
    }
}
