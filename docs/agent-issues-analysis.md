# Agent模式问题分析与修复方案

## 一、问题概述

从日志分析，Agent模式（`AgentChatService`）存在以下问题，分为 **关键问题** 和 **改进建议** 两类。

---

## 二、关键问题

### 问题1：SSE Emitter 生命周期未管理（导致 Broken Pipe 崩溃）

**现象**：
```
AsyncRequestNotUsableException: ServletOutputStream failed to flush: java.io.IOException: Broken pipe
IllegalStateException: ResponseBodyEmitter has already completed
```

**根因**：
`SseEmitter` 创建后没有注册 `onCompletion`、`onTimeout`、`onError` 回调。当客户端断开连接（如用户切换页面、网络中断）时：
1. 后端不知道客户端已断开，继续往已关闭的连接写数据 → `Broken pipe`
2. 第一次写入失败后 emitter 被标记为 completed，后续 `sendError()` 再次写入 → `IllegalStateException`

**影响位置**：`AgentChatService.java:192-214`（`streamChat` 方法）

**修复方案**：
```java
// 在 streamChat() 中创建 emitter 后，注册生命周期回调
SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

// 用 volatile 标记跟踪连接状态
AtomicBoolean completed = new AtomicBoolean(false);

emitter.onCompletion(() -> {
    completed.set(true);
    log.debug("SSE连接正常关闭，会话ID: {}", session.getSessionId());
});

emitter.onTimeout(() -> {
    completed.set(true);
    log.warn("SSE连接超时，会话ID: {}", session.getSessionId());
    emitter.complete();
});

emitter.onError(ex -> {
    completed.set(true);
    log.debug("SSE连接异常断开，会话ID: {}", session.getSessionId());
});
```

同时，所有 `sendEvent()` 调用需要增加连接状态检查：
```java
private void sendEvent(SseEmitter emitter, AtomicBoolean completed, AgentStreamResponse event) throws IOException {
    if (completed.get()) {
        log.debug("SSE已关闭，跳过发送事件: {}", event.getType());
        return;
    }
    try {
        String json = sseObjectMapper.writeValueAsString(event.toStreamChunkResponse());
        emitter.send(SseEmitter.event().name("message").data(json));
    } catch (IOException | IllegalStateException e) {
        completed.set(true);
        throw e instanceof IOException ? (IOException) e : new IOException(e);
    }
}
```

---

### 问题2：sendError 二次发送导致 IllegalStateException

**现象**：
```
Exception in thread "agent-chat-2" java.lang.IllegalStateException: ResponseBodyEmitter has already completed
    at com.zy.aiIntelligent.domain.ai.service.AgentChatService.sendEvent(AgentChatService.java:595)
    at com.zy.aiIntelligent.domain.ai.service.AgentChatService.sendError(AgentChatService.java:613)
    at com.zy.aiIntelligent.domain.ai.service.AgentChatService.doAgentChat(AgentChatService.java:248)
```

**根因**：`doAgentChat()` 第245行 catch 块中调用 `sendError()`，但此时 emitter 可能已因 Broken pipe 而 completed。

**影响位置**：`AgentChatService.java:245-251`

**修复方案**：
```java
// doAgentChat 的 catch 块改为：
} catch (Exception e) {
    log.error("Agent聊天执行失败，会话ID: {}", session.getSessionId(), e);
    try {
        if (!completed.get()) {
            sendError(emitter, completed, "处理失败: " + e.getMessage());
        }
    } catch (IOException | IllegalStateException ignored) {
        // 客户端已断开，忽略
    }
}
```

---

### 问题3：前端补充信息接口未处理 SSE 流

**现象**：`handleSubmitInfo` 中对 SSE 流式响应调用了 `response.json()`，导致解析失败。

**影响位置**：`AgentChatView.vue:493-497`

```typescript
// 当前代码（错误）
// TODO: 处理SSE流
const result = await response.json()  // SSE流不是JSON！
```

**修复方案**：复用 `executeAgent` 中的 SSE 流解析逻辑：
```typescript
const handleSubmitInfo = async (info: any) => {
  // ... 省略前面代码 ...

  const assistantMessage: AgentMessageType = {
    id: (Date.now() + 1).toString(),
    role: 'assistant',
    content: '',
    timestamp: Date.now(),
    thinkingSteps: []
  }
  messages.value.push(assistantMessage)

  // 复用SSE流处理（与executeAgent相同的reader逻辑）
  const reader = response.body?.getReader()
  const decoder = new TextDecoder()
  if (!reader) throw new Error('无法读取响应流')

  let buffer = ''
  let accumulatedContent = ''
  let hasReceivedContent = false

  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    // ... 与 executeAgent 相同的解析逻辑 ...
  }
}
```

建议将SSE流解析逻辑抽取为独立函数 `processSSEStream(response, assistantMessage)` 避免重复代码。

---

## 三、改进建议

### 建议1：会话内存泄漏

**问题**：`activeSessions` (ConcurrentHashMap) 中的会话永远不会自动清除。如果客户端断开后不调用 `endSession`，会话对象会一直驻留内存。

**建议**：添加定时清理任务：
```java
@Scheduled(fixedRate = 300_000) // 每5分钟
public void cleanExpiredSessions() {
    long now = System.currentTimeMillis();
    activeSessions.entrySet().removeIf(entry -> {
        long lastActivity = entry.getValue().getLastActivity().getTime();
        return (now - lastActivity) > 30 * 60 * 1000; // 30分钟无活动
    });
}
```

### 建议2：图执行阻塞线程池

**问题**：`graph.invoke()` 是同步调用，执行时间约15秒（从日志看），期间线程被完全阻塞。线程池 core=5, max=20，高并发时可能耗尽。

**建议**：
- 短期：增大线程池或使用虚拟线程（Java 21+）
- 长期：考虑将图执行改为异步/响应式，用 `graph.stream()` 逐步推送节点结果

### 建议3：营销分析专家使用 Thread.sleep 模拟

**问题**：`executeMarketingAnalyst()` 使用 `Thread.sleep` 模拟思考过程，内容是硬编码的静态文本。

**影响位置**：`AgentChatService.java:405-424`

**建议**：接入真实的 LLM 调用或明确标注为 demo 模式。

### 建议4：前端 onUnmounted 未清理 SSE 连接

**问题**：`AgentChatView.vue:553-555` 中 `onUnmounted` 是空的，用户离开页面时不会关闭 SSE 连接，也不会调用 `endSession`。

**建议**：
```typescript
onUnmounted(() => {
  // 结束会话
  if (sessionId.value) {
    fetch(`/api/ai/agent/session/${sessionId.value}`, { method: 'DELETE' })
      .catch(() => {})
  }
})
```

---

## 四、修复优先级

| 优先级 | 问题 | 影响 | 预计工作量 |
|--------|------|------|-----------|
| P0 | SSE生命周期管理 | 每次客户端断开都会抛异常，日志被刷屏 | 0.5h |
| P0 | sendError二次发送 | 线程异常终止 | 0.5h |
| P1 | 前端补充信息SSE解析 | 补充信息功能完全不可用 | 1h |
| P2 | 前端onUnmounted清理 | 资源泄漏 | 0.5h |
| P2 | 会话内存泄漏 | 长期运行内存增长 | 0.5h |
| P3 | 图执行阻塞 | 高并发性能瓶颈 | 2-4h |
| P3 | 分析专家硬编码 | 功能不完整 | 视接入方式而定 |

---

## 五、总结

核心问题集中在 **SSE连接的生命周期管理不完善**。修复思路是：
1. 后端：添加 emitter 回调 + 状态标记，所有 send 操作前检查连接状态
2. 前端：补全 SSE 流解析（补充信息接口）+ 页面卸载时清理连接
3. 长期：考虑会话过期清理和线程池优化
