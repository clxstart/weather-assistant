package com.weather.assistant.weather.dto;

/**
 * 实时天气统一出参（与前端约定，后续映射聚合数据字段）。
 *
 * @param city        城市名
 * @param status      状态码：STUB / NOT_CONFIGURED / OK 等
 * @param weather     天气现象
 * @param temperature 温度（字符串，兼容带单位）
 * @param humidity    湿度
 * @param wind        风力描述
 * @param message     提示信息
 */
public record WeatherNowResponse(
        String city,
        String status,
        String weather,
        String temperature,
        String humidity,
        String wind,
        String message
) {
}
