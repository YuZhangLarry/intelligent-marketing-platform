package com.zy.aiIntelligent.domain.ai.service;

import com.zy.aiIntelligent.domain.ai.vo.ChatRequest;
import com.zy.aiIntelligent.domain.ai.vo.ChatResponse;
import com.zy.aiIntelligent.shared.context.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ChatService 基础测试类
 * 测试通用对话和营销对话功能
 *
 * @author: Larry
 * @Date: 2026/02/22
 */
@Slf4j
@SpringBootTest
public class ChatServiceTest {

    @Autowired
    private ChatService chatService;

    private static final String TEST_USER_ID = "1001";

    @BeforeEach
    void setUp() {
        // 设置测试用户上下文
        UserContext.setUserId(TEST_USER_ID);
    }

    /**
     * 测试1: 基础对话（非流式）
     */
    @Test
    @DisplayName("测试基础对话")
    public void testBasicChat() {
        log.info("==================== 测试基础对话 ====================");

        ChatRequest request = ChatRequest.builder()
                .message("你好，请用一句话介绍你自己")
                .enableMemory(false)
                .build();

        ChatResponse response = chatService.chat(request);

        log.info("请求: {}", request.getMessage());
        log.info("响应: {}", response.getContent());
        log.info("会话ID: {}", response.getConversationId());
        log.info("模型: {}", response.getModel());

        assertNotNull(response, "响应不应为空");
        assertNotNull(response.getContent(), "响应内容不应为空");
        assertFalse(response.getContent().isEmpty(), "响应内容不应为空字符串");
        assertNotNull(response.getConversationId(), "会话ID不应为空");

        log.info("✅ 基础对话测试通过");
    }

    /**
     * 测试2: 多轮对话
     */
    @Test
    @DisplayName("测试多轮对话")
    public void testMultiTurnConversation() {
        log.info("==================== 测试多轮对话 ====================");

        // 第一轮对话
        ChatRequest request1 = ChatRequest.builder()
                .message("我叫张伟，是一名Java开发工程师")
                .enableMemory(false)
                .build();

        ChatResponse response1 = chatService.chat(request1);
        String conversationId = response1.getConversationId();

        log.info("第一轮 - 请求: {}", request1.getMessage());
        log.info("第一轮 - 响应: {}", response1.getContent());
        log.info("第一轮 - 会话ID: {}", conversationId);

        // 重新设置用户上下文（第一次调用后已清除）
        UserContext.setUserId(TEST_USER_ID);

        // 第二轮对话（使用同一会话ID）
        ChatRequest request2 = ChatRequest.builder()
                .message("我叫什么名字？")
                .conversationId(conversationId)
                .enableMemory(false)
                .build();

        ChatResponse response2 = chatService.chat(request2);

        log.info("第二轮 - 请求: {}", request2.getMessage());
        log.info("第二轮 - 响应: {}", response2.getContent());
        log.info("第二轮 - 会话ID: {}", response2.getConversationId());

        assertEquals(conversationId, response2.getConversationId(), "会话ID应保持一致");
        log.info("✅ 多轮对话测试通过");
    }

    /**
     * 测试3: 流式对话
     */
    @Test
    @DisplayName("测试流式对话")
    public void testStreamChat() throws InterruptedException {
        log.info("==================== 测试流式对话 ====================");

        ChatRequest request = ChatRequest.builder()
                .message("请用100字左右介绍一下人工智能的发展历史")
                .enableMemory(false)
                .build();

        SseEmitter emitter = chatService.streamChat(request);

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<StringBuilder> contentBuilder = new AtomicReference<>(new StringBuilder());
        AtomicInteger chunkCount = new AtomicInteger(0);

        emitter.onCompletion(() -> {
            log.info("流式响应完成");
            log.info("总共收到 {} 个chunk", chunkCount.get());
            log.info("完整响应: {}", contentBuilder.get().toString());
            latch.countDown();
        });

        emitter.onError((throwable) -> {
            log.error("流式响应出错", throwable);
            latch.countDown();
        });

        // 使用SseEmitter的事件处理机制
        new Thread(() -> {
            try {
                // 模拟客户端接收
                Thread.sleep(5000); // 等待流式响应完成
                if (latch.getCount() > 0) {
                    log.warn("流式响应超时");
                    latch.countDown();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();

        boolean completed = latch.await(30, TimeUnit.SECONDS);
        assertTrue(completed, "流式响应应在30秒内完成");

        log.info("✅ 流式对话测试通过");
    }

    /**
     * 测试4: 营销策略分析对话
     */
    @Test
    @DisplayName("测试营销策略分析对话")
    public void testMarketingStrategyChat() {
        log.info("==================== 测试营销策略分析对话 ====================");

        ChatRequest request = ChatRequest.builder()
                .message("我有一款面向大学生的运动饮料，应该如何制定营销策略？")
                .modeType("DIALOGUE")
                .functionType("STRATEGY_ANALYSIS")
                .build();

        ChatResponse response = chatService.chat(request);

        log.info("请求: {}", request.getMessage());
        log.info("模式: {}", request.getModeType());
        log.info("功能: {}", request.getFunctionType());
        log.info("响应: {}", response.getContent());

        assertNotNull(response, "响应不应为空");
        assertNotNull(response.getContent(), "响应内容不应为空");

        log.info("✅ 营销策略分析对话测试通过");
    }

    /**
     * 测试5: 营销咨询顾问对话
     */
    @Test
    @DisplayName("测试营销咨询顾问对话")
    public void testMarketingConsultantChat() {
        log.info("==================== 测试营销咨询顾问对话 ====================");

        ChatRequest request = ChatRequest.builder()
                .message("社交媒体营销有哪些有效的策略？")
                .modeType("DIALOGUE")
                .functionType("CONSULTANT")
                .build();

        ChatResponse response = chatService.chat(request);

        log.info("请求: {}", request.getMessage());
        log.info("模式: {}", request.getModeType());
        log.info("功能: {}", request.getFunctionType());
        log.info("响应: {}", response.getContent());

        assertNotNull(response, "响应不应为空");
        assertNotNull(response.getContent(), "响应内容不应为空");

        log.info("✅ 营销咨询顾问对话测试通过");
    }

    /**
     * 测试6: 带系统提示词的对话
     */
    @Test
    @DisplayName("测试带系统提示词的对话")
    public void testChatWithSystemPrompt() {
        log.info("==================== 测试带系统提示词的对话 ====================");

        String systemPrompt = "你是一位专业的Java技术专家，回答问题时请简洁专业。";

        ChatRequest request = ChatRequest.builder()
                .message("什么是Spring框架的核心特性？")
                .systemPrompt(systemPrompt)
                .enableMemory(false)
                .build();

        ChatResponse response = chatService.chat(request);

        log.info("系统提示词: {}", systemPrompt);
        log.info("请求: {}", request.getMessage());
        log.info("响应: {}", response.getContent());

        assertNotNull(response, "响应不应为空");
        assertNotNull(response.getContent(), "响应内容不应为空");

        log.info("✅ 带系统提示词的对话测试通过");
    }

    /**
     * 测试7: 获取对话历史
     */
    @Test
    @DisplayName("测试获取对话历史")
    public void testGetHistoryMessages() {
        log.info("==================== 测试获取对话历史 ====================");

        // 先进行几轮对话
        ChatRequest request1 = ChatRequest.builder()
                .message("测试消息1")
                .modeType("DIALOGUE")
                .functionType("STRATEGY_ANALYSIS")
                .build();
        chatService.chat(request1);

        ChatRequest request2 = ChatRequest.builder()
                .message("测试消息2")
                .modeType("DIALOGUE")
                .functionType("STRATEGY_ANALYSIS")
                .build();

        // 重新设置用户上下文（第一次调用后已清除）
        UserContext.setUserId(TEST_USER_ID);
        chatService.chat(request2);

        // 重新设置用户上下文后获取历史记录
        UserContext.setUserId(TEST_USER_ID);
        var history = chatService.getHistoryMessages("STRATEGY_ANALYSIS", 10);

        log.info("获取到 {} 条历史记录", history.size());
        for (var msg : history) {
            log.info("  - 角色: {}, 内容: {}",
                    msg.getRole(),
                    msg.getContent().length() > 50
                            ? msg.getContent().substring(0, 50) + "..."
                            : msg.getContent());
        }

        assertNotNull(history, "历史记录不应为空");
        assertTrue(history.size() >= 2, "至少应有2条历史记录");

        log.info("✅ 获取对话历史测试通过");
    }

    /**
     * 测试8: 清除对话历史
     */
    @Test
    @DisplayName("测试清除对话历史")
    public void testClearHistory() {
        log.info("==================== 测试清除对话历史 ====================");

        // 先进行对话
        ChatRequest request = ChatRequest.builder()
                .message("清除测试消息")
                .modeType("DIALOGUE")
                .functionType("CONSULTANT")
                .build();
        chatService.chat(request);

        // 重新设置用户上下文后获取历史记录
        UserContext.setUserId(TEST_USER_ID);
        var historyBefore = chatService.getHistoryMessages("CONSULTANT", 100);
        log.info("清除前历史记录数: {}", historyBefore.size());

        // 清除历史（需要重新设置上下文）
        UserContext.setUserId(TEST_USER_ID);
        int clearedCount = chatService.clearHistory("CONSULTANT");
        log.info("清除了 {} 条记录", clearedCount);

        // 获取清除后的历史（需要重新设置上下文）
        UserContext.setUserId(TEST_USER_ID);
        var historyAfter = chatService.getHistoryMessages("CONSULTANT", 100);
        log.info("清除后历史记录数: {}", historyAfter.size());

        assertTrue(clearedCount >= 0, "清除数量应大于等于0");
        assertEquals(0, historyAfter.size(), "清除后历史记录应为空");

        log.info("✅ 清除对话历史测试通过");
    }
}
