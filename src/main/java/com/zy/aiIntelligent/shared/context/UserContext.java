package com.zy.aiIntelligent.shared.context;

/**
 * 用户上下文工具类
 * 使用ThreadLocal在当前线程中存储用户ID
 *
 * @author: Larry
 * @Date: 2026/01/28
 * @Description:
 */
public class UserContext {

    private static final ThreadLocal<String> USER_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> CONVERSATION_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> USER_QUERY_HOLDER = new ThreadLocal<>();

    private UserContext() {
        // 私有构造函数，防止实例化
    }

    /**
     * 设置当前线程的用户ID
     */
    public static void setUserId(String userId) {
        USER_ID_HOLDER.set(userId);
    }

    /**
     * 获取当前线程的用户ID
     */
    public static String getUserId() {
        return USER_ID_HOLDER.get();
    }

    /**
     * 清除当前线程的用户ID
     * 使用完毕后建议调用，避免内存泄漏
     */
    public static void clearUserId() {
        USER_ID_HOLDER.remove();
    }

    /**
     * 检查当前线程是否有用户ID
     */
    public static boolean hasUserId() {
        return USER_ID_HOLDER.get() != null;
    }

    // ================== 会话ID相关方法 ==================

    /**
     * 设置当前线程的会话ID
     */
    public static void setConversationId(String conversationId) {
        CONVERSATION_ID_HOLDER.set(conversationId);
    }

    /**
     * 获取当前线程的会话ID
     */
    public static String getConversationId() {
        return CONVERSATION_ID_HOLDER.get();
    }

    /**
     * 清除当前线程的会话ID
     */
    public static void clearConversationId() {
        CONVERSATION_ID_HOLDER.remove();
    }

    // ================== 用户查询相关方法 ==================

    /**
     * 设置当前线程的用户查询
     */
    public static void setUserQuery(String userQuery) {
        USER_QUERY_HOLDER.set(userQuery);
    }

    /**
     * 获取当前线程的用户查询
     */
    public static String getUserQuery() {
        return USER_QUERY_HOLDER.get();
    }

    /**
     * 清除当前线程的用户查询
     */
    public static void clearUserQuery() {
        USER_QUERY_HOLDER.remove();
    }

    /**
     * 清除当前线程的所有上下文信息
     */
    public static void clear() {
        USER_ID_HOLDER.remove();
        CONVERSATION_ID_HOLDER.remove();
        USER_QUERY_HOLDER.remove();
    }
}
