package org.jackhuang.ccl.util;

import java.util.Objects;

/**
 * 通用结果封装类
 * @param <T> 结果数据类型
 */
public class Result<T> {
    private final boolean success;
    private final T data;
    private final String message;
    private final Throwable error;

    private Result(boolean success, T data, String message, Throwable error) {
        this.success = success;
        this.data = data;
        this.message = message;
        this.error = error;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(true, data, null, null);
    }

    public static <T> Result<T> success(T data, String message) {
        return new Result<>(true, data, message, null);
    }

    public static <T> Result<T> failure(String message) {
        return new Result<>(false, null, message, null);
    }

    public static <T> Result<T> failure(String message, Throwable error) {
        return new Result<>(false, null, message, error);
    }

    public static <T> Result<T> failure(Throwable error) {
        return new Result<>(false, null, error.getMessage(), error);
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }

    public Throwable getError() {
        return error;
    }

    @Override
    public String toString() {
        if (success) {
            return "Result{success=true, data=" + data + "}";
        }
        return "Result{success=false, message='" + message + "', error=" + error + "}";
    }
}
