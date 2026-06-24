package com.lx.cross.common;

/**
 * 当前登录用户线程上下文
 */
public class UserContext {
    private static final ThreadLocal<LoginUser> holder = new ThreadLocal<>();

    public static void set(LoginUser user) { holder.set(user); }
    public static LoginUser get() { return holder.get(); }
    public static Long getUserId() { LoginUser u = get(); return u != null ? u.getUserId() : null; }
    public static void remove() { holder.remove(); }
}
