package com.weather.assistant.weather;

import com.weather.assistant.common.constant.ResultCode;
import com.weather.assistant.common.constant.WeatherStatus;
import com.weather.assistant.common.exception.BizException;
import com.weather.assistant.config.WeatherProperties;
import com.weather.assistant.weather.dto.WeatherNowResponse;
import com.weather.assistant.weather.juhe.JuheSimpleWeatherResponse;
import com.weather.assistant.weather.juhe.JuheWeatherClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 天气领域服务：聚合数据实时查询 + 本地短缓存。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherService {

    /** 聚合 error_code：成功 */
    private static final int JUHE_OK = 0;

    /** 常见：查询不到该城市 */
    private static final int JUHE_CITY_ERROR = 207301;

    private final WeatherProperties properties;
    private final JuheWeatherClient juheWeatherClient;
    private final WeatherLocalCache weatherLocalCache;

    /**
     * 查询城市实时天气。
     *
     * @param city 城市名
     * @return 统一出参；未配置 key 时 status=NOT_CONFIGURED，不抛异常
     */
    public WeatherNowResponse getNow(String city) {
        String safeCity = city == null ? "" : city.trim();
        if (!StringUtils.hasText(safeCity)) {
            throw new BizException(ResultCode.BAD_REQUEST, "城市不能为空");
        }
        if (!isJuheConfigured()) {
            return notConfigured(safeCity);
        }

        // 缓存命中直接返回（仅缓存成功结果）
        OptionalWeather cached = weatherLocalCache.get(safeCity)
                .map(OptionalWeather::hit)
                .orElseGet(OptionalWeather::miss);
        if (cached.hit()) {
            log.debug("天气缓存命中 city={}", safeCity);
            return cached.value();
        }

        JuheSimpleWeatherResponse raw = juheWeatherClient.queryByCity(safeCity);
        WeatherNowResponse mapped = mapResponse(safeCity, raw);
        if (WeatherStatus.OK.equals(mapped.status())) {
            weatherLocalCache.put(safeCity, mapped);
        }
        return mapped;
    }

    /**
     * 将聚合响应映射为前端统一结构。
     */
    WeatherNowResponse mapResponse(String requestCity, JuheSimpleWeatherResponse raw) {
        if (raw == null) {
            return upstreamError(requestCity, "聚合数据返回为空");
        }
        Integer code = raw.error_code();
        if (code == null) {
            return upstreamError(requestCity, "聚合数据缺少 error_code");
        }
        if (code == JUHE_OK) {
            return mapSuccess(requestCity, raw);
        }
        if (code == JUHE_CITY_ERROR) {
            return new WeatherNowResponse(
                    requestCity,
                    WeatherStatus.CITY_NOT_FOUND,
                    null, null, null, null, null, null,
                    firstNonBlank(raw.reason(), "未查询到该城市天气"));
        }
        log.warn("聚合数据业务失败 city={}, code={}, reason={}", requestCity, code, raw.reason());
        return upstreamError(requestCity, firstNonBlank(raw.reason(), "聚合数据查询失败，code=" + code));
    }

    private WeatherNowResponse mapSuccess(String requestCity, JuheSimpleWeatherResponse raw) {
        JuheSimpleWeatherResponse.Result result = raw.result();
        if (result == null || result.realtime() == null) {
            return upstreamError(requestCity, "聚合数据缺少 realtime 字段");
        }
        JuheSimpleWeatherResponse.Realtime rt = result.realtime();
        String cityName = StringUtils.hasText(result.city()) ? result.city() : requestCity;
        String wind = joinWind(rt.direct(), rt.power());
        return new WeatherNowResponse(
                cityName,
                WeatherStatus.OK,
                emptyToNull(rt.info()),
                emptyToNull(rt.temperature()),
                emptyToNull(rt.humidity()),
                emptyToNull(wind),
                emptyToNull(rt.aqi()),
                emptyToNull(rt.wid()),
                firstNonBlank(raw.reason(), "查询成功"));
    }

    private static WeatherNowResponse notConfigured(String city) {
        return new WeatherNowResponse(
                city,
                WeatherStatus.NOT_CONFIGURED,
                null, null, null, null, null, null,
                "未配置 JUHE_API_KEY，请在环境变量或 application-local.yml 中配置聚合数据密钥");
    }

    private static WeatherNowResponse upstreamError(String city, String message) {
        return new WeatherNowResponse(
                city,
                WeatherStatus.UPSTREAM_ERROR,
                null, null, null, null, null, null,
                message);
    }

    private boolean isJuheConfigured() {
        return properties.juhe() != null && StringUtils.hasText(properties.juhe().apiKey());
    }

    private static String joinWind(String direct, String power) {
        boolean hasDirect = StringUtils.hasText(direct);
        boolean hasPower = StringUtils.hasText(power);
        if (hasDirect && hasPower) {
            return direct.trim() + " " + power.trim();
        }
        if (hasDirect) {
            return direct.trim();
        }
        if (hasPower) {
            return power.trim();
        }
        return null;
    }

    private static String emptyToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private static String firstNonBlank(String first, String second) {
        return StringUtils.hasText(first) ? first.trim() : second;
    }

    /**
     * 缓存 Optional 小包装，避免嵌套 Optional 噪音。
     */
    private record OptionalWeather(boolean hit, WeatherNowResponse value) {
        static OptionalWeather hit(WeatherNowResponse value) {
            return new OptionalWeather(true, value);
        }

        static OptionalWeather miss() {
            return new OptionalWeather(false, null);
        }
    }
}
