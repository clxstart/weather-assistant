package com.weather.assistant.common;

import com.weather.assistant.common.constant.ResultCode;

/**
 * 统一 API 响应包装。
 * <p>
 * code = {@link ResultCode#SUCCESS} 表示成功。
 */
public record ApiResponse<T>(int code, String message, T data) {

    /**
     * 成功响应。
     *
     * @param data 业务数据，可为 null
     * @param <T>  数据类型
     * @return 统一响应
     */
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(ResultCode.SUCCESS, "ok", data);
    }

    /**
     * 失败响应。
     *
     * @param code    业务错误码
     * @param message 错误说明
     * @param <T>     数据类型
     * @return 统一响应
     */
    public static <T> ApiResponse<T> fail(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
