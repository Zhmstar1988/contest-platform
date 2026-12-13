package com.contest.common;

import lombok.Data;
import java.io.Serializable;

@Data
public class Result<T> implements Serializable {
    private int code;
    private String msg;
    private T data;
    private long timestamp = System.currentTimeMillis();

    public static <T> Result<T> ok() { return build(200, "success", null); }
    public static <T> Result<T> ok(T data) { return build(200, "success", data); }
    public static <T> Result<T> ok(String msg, T data) { return build(200, msg, data); }
    public static <T> Result<T> fail(int code, String msg) { return build(code, msg, null); }
    public static <T> Result<T> fail(ErrorCode ec) { return build(ec.getCode(), ec.getMsg(), null); }
    public static <T> Result<T> fail(ErrorCode ec, String msg) { return build(ec.getCode(), msg, null); }
    public static <T> Result<T> fail(String msg) { return build(500, msg, null); }

    public static <T> Result<T> build(int code, String msg, T data) {
        Result<T> r = new Result<>();
        r.code = code; r.msg = msg; r.data = data;
        return r;
    }

    public boolean isSuccess() { return this.code == 200; }
}
