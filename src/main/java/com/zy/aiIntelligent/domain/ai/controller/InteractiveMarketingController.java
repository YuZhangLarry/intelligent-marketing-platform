package com.zy.aiIntelligent.domain.ai.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.zy.aiIntelligent.domain.ai.services.InteractiveMarketingService;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 交互式营销助手控制器
 * 提供人机对话式的营销策略生成接口
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@RestController
@RequestMapping("/api/marketing/interactive")
@RequiredArgsConstructor
public class InteractiveMarketingController {

    private final InteractiveMarketingService interactiveMarketingService;

    /**
     * 发送消息到营销助手
     *
     * @param request 消息请求
     * @return 助手回复
     */
    @PostMapping("/chat")
    @SaCheckLogin
    public Result<Map<String, Object>> chat(@RequestBody InteractiveMarketingService.ChatRequest request) {
        try {
            log.info("收到营销助手消息，sessionId: {}, message: {}",
                    request.getSessionId(), request.getMessage());

            Map<String, Object> response;

            if (request.getSessionId() == null || request.getSessionId().isEmpty()) {
                // 开始新会话
                InteractiveMarketingService.ChatResponse chatResponse =
                        interactiveMarketingService.startNewSession(request.getMessage());
                response = buildChatResponseData(chatResponse);
            } else {
                // 继续会话
                InteractiveMarketingService.ChatResponse chatResponse =
                        interactiveMarketingService.sendMessage(request.getSessionId(), request.getMessage());
                response = buildChatResponseData(chatResponse);
            }

            return Result.success(response);

        } catch (IllegalArgumentException e) {
            log.warn("会话不存在: {}", e.getMessage());
            return Result.error("会话不存在或已过期，请重新开始");
        } catch (Exception e) {
            log.error("处理营销助手消息失败", e);
            return Result.error("处理失败: " + e.getMessage());
        }
    }

    /**
     * 查询会话结果（轮询用）
     *
     * @param sessionId 会话ID
     * @return 会话结果
     */
    @GetMapping("/result/{sessionId}")
    @SaCheckLogin
    public Result<Map<String, Object>> getResult(@PathVariable String sessionId) {
        try {
            Map<String, Object> result = interactiveMarketingService.getSessionResult(sessionId);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("查询会话结果失败", e);
            return Result.error("查询失败: " + e.getMessage());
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
        try {
            interactiveMarketingService.deleteSession(sessionId);
            return Result.success();
        } catch (Exception e) {
            log.error("结束会话失败", e);
            return Result.error("操作失败: " + e.getMessage());
        }
    }

    /**
     * 构建聊天响应数据
     */
    private Map<String, Object> buildChatResponseData(InteractiveMarketingService.ChatResponse chatResponse) {
        Map<String, Object> data = new HashMap<>();
        data.put("sessionId", chatResponse.getSessionId());
        data.put("reply", chatResponse.getReply());
        data.put("needMoreInfo", chatResponse.isNeedMoreInfo());
        data.put("isCompleted", chatResponse.isCompleted());
        if (chatResponse.getData() != null) {
            data.put("extractedInfo", chatResponse.getData());
        }
        return data;
    }
}
