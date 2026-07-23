package com.weather.assistant.common.constant;

/**
 * 天气查询业务状态（写入响应 status 字段，便于前端分支展示）。
 */
public final class WeatherStatus {

    /** 查询成功 */
    public static final String OK = "OK";

    /** 未配置聚合数据密钥 */
    public static final String NOT_CONFIGURED = "NOT_CONFIGURED";

    /** 城市无法识别 */
    public static final String CITY_NOT_FOUND = "CITY_NOT_FOUND";

    /** 上游接口失败或超时 */
    public static final String UPSTREAM_ERROR = "UPSTREAM_ERROR";

    private WeatherStatus() {
    }
}
