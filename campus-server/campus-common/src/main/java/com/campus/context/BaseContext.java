package com.campus.context;

/**
 * 基于 ThreadLocal 保存当前请求的登录信息
 * 由 JWT 拦截器写入，请求结束时清理
 */
public class BaseContext {

    public static ThreadLocal<Long> threadLocal = new ThreadLocal<>();

    /** 当前登录人id：管理端为员工id，用户端为用户id */
    public static ThreadLocal<Integer> roleThreadLocal = new ThreadLocal<>();

    /** 商家账号所属商家id */
    public static ThreadLocal<Long> merchantThreadLocal = new ThreadLocal<>();

    public static void setCurrentId(Long id) {
        threadLocal.set(id);
    }

    public static Long getCurrentId() {
        return threadLocal.get();
    }

    public static void removeCurrentId() {
        threadLocal.remove();
    }

    public static void setRole(Integer role) {
        roleThreadLocal.set(role);
    }

    public static Integer getRole() {
        return roleThreadLocal.get();
    }

    public static void setMerchantId(Long merchantId) {
        merchantThreadLocal.set(merchantId);
    }

    public static Long getMerchantId() {
        return merchantThreadLocal.get();
    }

    /** 请求结束时清理，避免线程复用导致串数据 */
    public static void clear() {
        threadLocal.remove();
        roleThreadLocal.remove();
        merchantThreadLocal.remove();
    }
}
