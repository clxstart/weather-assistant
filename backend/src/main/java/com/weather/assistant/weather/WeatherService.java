package com.weather.assistant.weather;

import com.weather.assistant.config.WeatherProperties;
import com.weather.assistant.weather.dto.WeatherNowResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 天气领域服务：对接聚合数据、缓存（后续 Redis）。
 */
@Service
@RequiredArgsConstructor
public class WeatherService {

    private static final String STATUS_STUB = "STUB";
    private static final String STATUS_NOT_CONFIGURED = "NOT_CONFIGURED";

    private final WeatherProperties properties;

    /**
     * 查询城市实时天气。
     * 骨架阶段不请求外网，仅根据是否配置 key 返回占位状态。
     *
     * @param city 城市名，调用方需保证非空
     * @return 统一出参
     */
    public WeatherNowResponse getNow(String city) {
        String safeCity = city == null ? "" : city.trim();
        boolean configured = isJuheConfigured();
        return new WeatherNowResponse(
                safeCity,
                configured ? STATUS_STUB : STATUS_NOT_CONFIGURED,
                null,
                null,
                null,
                null,
                configured
                        ? "聚合数据 key 已配置，待实现真实查询"
                        : "未配置 JUHE_API_KEY，当前为骨架占位响应");
    }

    /**
     * 是否已配置聚合数据密钥。
     */
    private boolean isJuheConfigured() {
        if (properties.juhe() == null) {
            return false;
        }
        return StringUtils.hasText(properties.juhe().apiKey());
    }
}
