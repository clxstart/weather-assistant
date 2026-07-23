package com.weather.assistant.weather;

import com.weather.assistant.common.constant.WeatherStatus;
import com.weather.assistant.config.WeatherProperties;
import com.weather.assistant.weather.dto.WeatherNowResponse;
import com.weather.assistant.weather.juhe.JuheSimpleWeatherResponse;
import com.weather.assistant.weather.juhe.JuheWeatherClient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;

/**
 * WeatherService 映射逻辑单测（不访问外网）。
 */
class WeatherServiceMapTest {

    private final WeatherService weatherService = new WeatherService(
            new WeatherProperties(new WeatherProperties.Juhe("https://apis.juhe.cn", "test-key"), null),
            mock(JuheWeatherClient.class),
            new WeatherLocalCache());

    @Test
    void mapSuccessRealtime() {
        JuheSimpleWeatherResponse raw = new JuheSimpleWeatherResponse(
                0,
                "查询成功!",
                new JuheSimpleWeatherResponse.Result(
                        "北京",
                        new JuheSimpleWeatherResponse.Realtime(
                                "16", "32", "晴", "00", "南风", "2级", "53"),
                        null));

        WeatherNowResponse now = weatherService.mapResponse("北京", raw);
        assertEquals(WeatherStatus.OK, now.status());
        assertEquals("北京", now.city());
        assertEquals("晴", now.weather());
        assertEquals("16", now.temperature());
        assertEquals("32", now.humidity());
        assertEquals("南风 2级", now.wind());
        assertEquals("53", now.aqi());
        assertEquals("00", now.wid());
    }

    @Test
    void mapCityNotFound() {
        JuheSimpleWeatherResponse raw = new JuheSimpleWeatherResponse(
                207301,
                "错误的查询城市名",
                null);
        WeatherNowResponse now = weatherService.mapResponse("火星", raw);
        assertEquals(WeatherStatus.CITY_NOT_FOUND, now.status());
        assertNull(now.temperature());
    }
}
