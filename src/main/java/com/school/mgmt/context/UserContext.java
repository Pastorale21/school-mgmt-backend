package com.school.mgmt.context;

/**
 * 当前登录用户上下文。基于 ThreadLocal,在 JwtInterceptor 解析完 token 后写入,
 * afterCompletion 必须 clear,否则 Tomcat 复用线程会把上一个请求的身份带过来。
 *
 * 调用约定:
 *   getUserId() / getRole() 在未登录时返回 null,调用方自己判;不抛异常。
 */
public final class UserContext {

    private static final ThreadLocal<UserInfo> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(Integer userId, String role) {
        HOLDER.set(new UserInfo(userId, role));
    }

    public static Integer getUserId() {
        UserInfo u = HOLDER.get();
        return u == null ? null : u.userId;
    }

    public static String getRole() {
        UserInfo u = HOLDER.get();
        return u == null ? null : u.role;
    }

    public static void clear() {
        HOLDER.remove();
    }

    private static final class UserInfo {
        private final Integer userId;
        private final String role;

        UserInfo(Integer userId, String role) {
            this.userId = userId;
            this.role = role;
        }
    }
}
