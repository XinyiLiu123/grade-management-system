package com.jxust.grade.security;

import com.jxust.grade.common.BusinessException;

/**
 * 当前登录用户上下文（基于 ThreadLocal，请求结束后由拦截器清理）
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    /** 获取当前用户，未登录抛出 401 */
    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        return user;
    }

    /** 获取当前学生的业务ID */
    public static Long studentId() {
        LoginUser user = require();
        if (!"STUDENT".equals(user.getRole()) || user.getRefId() == null) {
            throw new BusinessException(403, "仅学生可访问该功能");
        }
        return user.getRefId();
    }

    /** 获取当前教师的业务ID */
    public static Long teacherId() {
        LoginUser user = require();
        if (!"TEACHER".equals(user.getRole()) || user.getRefId() == null) {
            throw new BusinessException(403, "仅教师可访问该功能");
        }
        return user.getRefId();
    }
}
