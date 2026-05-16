package com.zy.aiIntelligent.domain.ai.services;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.zy.aiIntelligent.domain.ai.services.agent.MarketingStrategyAgent;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 营销助手会话管理器
 * 管理人机交互的会话状态，支持内存和Redis存储
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@Component
public class MarketingSessionManager {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private MarketingStrategyAgent marketingStrategyAgent;

    /**
     * 会话前缀
     */
    private static final String SESSION_PREFIX = "marketing:session:";

    /**
     * 会话过期时间（分钟）
     */
    private static final long SESSION_TIMEOUT = 30;

    /**
     * 内存存储（作为Redis的备用）
     */
    private final Map<String, SessionContext> memoryStore = new ConcurrentHashMap<>();

    /**
     * 会话上下文
     */
    public static class SessionContext {
        private String sessionId;
        private Long userId;
        private Map<String, Object> state;
        private String currentStage;
        private Map<String, Object> extractedInfo;
        private String missingFieldsPrompt;
        private long lastUpdateTime;

        public SessionContext(String sessionId, Long userId) {
            this.sessionId = sessionId;
            this.userId = userId;
            this.state = new HashMap<>();
            this.extractedInfo = new HashMap<>();
            this.currentStage = "extract_info";
            this.lastUpdateTime = System.currentTimeMillis();
        }

        public String getSessionId() {
            return sessionId;
        }

        public Long getUserId() {
            return userId;
        }

        public Map<String, Object> getState() {
            return state;
        }

        public String getCurrentStage() {
            return currentStage;
        }

        public void setCurrentStage(String currentStage) {
            this.currentStage = currentStage;
            this.lastUpdateTime = System.currentTimeMillis();
        }

        public Map<String, Object> getExtractedInfo() {
            return extractedInfo;
        }

        public void setExtractedInfo(Map<String, Object> extractedInfo) {
            this.extractedInfo = extractedInfo;
            this.lastUpdateTime = System.currentTimeMillis();
        }

        public String getMissingFieldsPrompt() {
            return missingFieldsPrompt;
        }

        public void setMissingFieldsPrompt(String missingFieldsPrompt) {
            this.missingFieldsPrompt = missingFieldsPrompt;
            this.lastUpdateTime = System.currentTimeMillis();
        }

        public long getLastUpdateTime() {
            return lastUpdateTime;
        }

        public void updateState(String key, Object value) {
            this.state.put(key, value);
            this.lastUpdateTime = System.currentTimeMillis();
        }

        public void updateState(Map<String, Object> updates) {
            if (updates != null) {
                this.state.putAll(updates);
            }
            this.lastUpdateTime = System.currentTimeMillis();
        }
    }

    /**
     * 创建新会话
     */
    public SessionContext createSession(Long userId, String initialInput) {
        String sessionId = UUID.randomUUID().toString();
        SessionContext context = new SessionContext(sessionId, userId);

        // 初始化状态
        context.getState().put("input", initialInput);
        context.getState().put("optimization_count", 0);

        saveSession(sessionId, context);
        log.info("创建营销助手会话，sessionId: {}, userId: {}", sessionId, userId);
        return context;
    }

    /**
     * 获取会话
     */
    public SessionContext getSession(String sessionId) {
        // 先从 Redis 获取
        SessionContext context = getFromRedis(sessionId);
        if (context == null) {
            // 从内存获取
            context = memoryStore.get(sessionId);
        }
        return context;
    }

    /**
     * 保存会话
     */
    public void saveSession(String sessionId, SessionContext context) {
        // 保存到 Redis
        saveToRedis(sessionId, context);
        // 同时保存到内存（作为备份）
        memoryStore.put(sessionId, context);
    }

    /**
     * 删除会话
     */
    public void deleteSession(String sessionId) {
        redisTemplate.delete(getRedisKey(sessionId));
        memoryStore.remove(sessionId);
        log.debug("删除营销助手会话，sessionId: {}", sessionId);
    }

    /**
     * 更新会话状态
     */
    public void updateSessionState(String sessionId, Map<String, Object> updates) {
        SessionContext context = getSession(sessionId);
        if (context != null) {
            context.updateState(updates);
            saveSession(sessionId, context);
        }
    }

    /**
     * 更新会话阶段
     */
    public void updateSessionStage(String sessionId, String stage) {
        SessionContext context = getSession(sessionId);
        if (context != null) {
            context.setCurrentStage(stage);
            saveSession(sessionId, context);
        }
    }

    /**
     * 设置需要补充的信息
     */
    public void setMissingFieldsInfo(String sessionId, Map<String, Object> extractedInfo, String prompt) {
        SessionContext context = getSession(sessionId);
        if (context != null) {
            context.setExtractedInfo(extractedInfo);
            context.setMissingFieldsPrompt(prompt);
            context.setCurrentStage("need_more_info");
            saveSession(sessionId, context);
        }
    }

    /**
     * 从 Redis 获取会话
     */
    @SuppressWarnings("unchecked")
    private SessionContext getFromRedis(String sessionId) {
        try {
            Object obj = redisTemplate.opsForValue().get(getRedisKey(sessionId));
            return (SessionContext) obj;
        } catch (Exception e) {
            log.warn("从Redis获取会话失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 保存到 Redis
     */
    private void saveToRedis(String sessionId, SessionContext context) {
        try {
            String key = getRedisKey(sessionId);
            redisTemplate.opsForValue().set(key, context, SESSION_TIMEOUT, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("保存会话到Redis失败: {}", e.getMessage());
        }
    }

    /**
     * 获取 Redis key
     */
    private String getRedisKey(String sessionId) {
        return SESSION_PREFIX + sessionId;
    }
}
