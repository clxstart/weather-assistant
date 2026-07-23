package com.weather.assistant.weather.juhe;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * 聚合数据 simpleWeather 原始响应结构（仅映射用到的字段）。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JuheSimpleWeatherResponse(
        Integer error_code,
        String reason,
        Result result
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Result(
            String city,
            Realtime realtime,
            List<FutureDay> future
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Realtime(
            String temperature,
            String humidity,
            String info,
            String wid,
            String direct,
            String power,
            String aqi
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FutureDay(
            String date,
            String temperature,
            String weather,
            Wid wid,
            String direct
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Wid(String day, String night) {
    }
}
