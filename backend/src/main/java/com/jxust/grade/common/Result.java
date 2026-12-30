package com.jxust.grade.common;

import lombok.Data;
import java.io.Serializable;

@Data
public class Result<T> implements Serializable {
    /** 状态码：200 成功，400 业务异常，401 未登录，403 无权限，500 服务器异常 */
    private int code;
    private String message;
    private T data;
    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage("操作成功");
        r.setData(data);
        return r;
    }
    public static <T> Result<T> ok(String message, T data) {
        Result<T> r = ok(data);
        r.setMessage(message);
        return r;
    }
    public static <T> Result<T> fail(int code, String message) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }
    public static <T> Result<T> fail(String message) {
        return fail(500, message);
    }
}
