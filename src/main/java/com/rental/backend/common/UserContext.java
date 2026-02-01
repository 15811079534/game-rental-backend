package com.rental.backend.common;

/**
 * 用户上下文，用于在线程中存储当前登录用户信息
 */
public class UserContext {
    private static final ThreadLocal<Long> userIds = new ThreadLocal<>();
    private static final ThreadLocal<String> roles = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        userIds.set(userId);
    }

    public static Long getUserId() {
        return userIds.get();
    }

    public static void setRole(String role) {
        roles.set(role);
    }

    public static String getRole() {
        return roles.get();
    }

    public static void clear() {
        userIds.remove();
        roles.remove();
    }
}
