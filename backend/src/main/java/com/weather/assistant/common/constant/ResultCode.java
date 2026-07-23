package com.weather.assistant.common.constant;

/**
 * 统一业务错误码（阿里巴巴规约：禁止魔法值散落在代码中）。
 */
public final class ResultCode {

    /** 成功 */
    public static final int SUCCESS = 0;

    /** 参数错误 */
    public static final int BAD_REQUEST = 400;

    /** 资源不存在 */
    public static final int NOT_FOUND = 404;

    /** 服务内部错误 */
    public static final int INTERNAL_ERROR = 500;

    private ResultCode() {
        // 工具类禁止实例化
    }
}
