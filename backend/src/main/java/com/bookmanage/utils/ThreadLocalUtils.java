package com.bookmanage.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * ThreadLocal工具类
 * <p>
 * 基于ThreadLocal实现当前登录用户信息的线程级存储。
 * 在JWT拦截器中解析token后，将用户信息存入ThreadLocal，
 * 后续在同一请求线程中可以随时获取当前登录用户的信息。
 * </p>
 *
 * <p>
 * 存储的用户信息包括：
 * <ul>
 *     <li>id - 用户ID（Long类型）</li>
 *     <li>username - 用户名（String类型）</li>
 *     <li>role - 用户角色（String类型，admin或user）</li>
 * </ul>
 * </p>
 *
 * <p>
 * 重要提示：每次请求结束后必须调用remove()方法清除ThreadLocal，
 * 防止内存泄漏和线程复用导致的数据错乱问题。
 * </p>
 */
public class ThreadLocalUtils {

    /**
     * ThreadLocal实例，每个线程独立维护一份用户信息Map
     */
    private static final ThreadLocal<Map<String, Object>> THREAD_LOCAL = new ThreadLocal<>();

    /**
     * 设置当前线程的用户信息
     *
     * @param map 包含用户信息的Map（id、username、role）
     */
    public static void set(Map<String, Object> map) {
        THREAD_LOCAL.set(map);
    }

    /**
     * 获取当前线程的用户信息
     *
     * @return 包含用户信息的Map，如果未设置则返回null
     */
    public static Map<String, Object> get() {
        return THREAD_LOCAL.get();
    }

    /**
     * 清除当前线程的用户信息
     * <p>
     * 必须在每次请求结束后调用，防止内存泄漏。
     * 通常在拦截器的afterCompletion方法中调用。
     * </p>
     */
    public static void remove() {
        THREAD_LOCAL.remove();
    }

    /**
     * 获取当前登录用户的ID
     *
     * @return 用户ID，如果未登录则返回null
     */
    public static Long getCurrentId() {
        Map<String, Object> map = get();
        if (map != null && map.get("id") != null) {
            return Long.valueOf(map.get("id").toString());
        }
        return null;
    }

    /**
     * 获取当前登录用户的用户名
     *
     * @return 用户名，如果未登录则返回null
     */
    public static String getCurrentUsername() {
        Map<String, Object> map = get();
        if (map != null) {
            return (String) map.get("username");
        }
        return null;
    }

    /**
     * 获取当前登录用户的角色
     *
     * @return 用户角色（admin或user），如果未登录则返回null
     */
    public static String getCurrentRole() {
        Map<String, Object> map = get();
        if (map != null) {
            return (String) map.get("role");
        }
        return null;
    }
}
