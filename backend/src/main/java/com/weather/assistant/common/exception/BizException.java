package com.weather.assistant.common.exception;

/**
 * 业务异常：携带错误码，由全局处理器转换为统一响应。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
