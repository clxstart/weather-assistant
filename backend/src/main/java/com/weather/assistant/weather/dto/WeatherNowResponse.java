package com.weather.assistant.weather.dto;

/**
 * 实时天气统一出参（映射聚合数据 simpleWeather）。
 *
 * @param city        城市名
 * @param status      状态：OK / NOT_CONFIGURED / CITY_NOT_FOUND / UPSTREAM_ERROR
 * @param weather     天气现象，如晴、多云
 * @param temperature 温度（℃，纯数字字符串）
 * @param humidity    湿度（%）
 * @param wind        风力描述，如「南风 2级」
 * @param aqi         空气质量指数，可能为空
 * @param wid         天气现象编码（聚合数据 wid）
 * @param message     提示信息
 */
public record WeatherNowResponse(
        String city,
        String status,
        String weather,
        String temperature,
        String humidity,
        String wind,
        String aqi,
        String wid,
        String message
) {
}
