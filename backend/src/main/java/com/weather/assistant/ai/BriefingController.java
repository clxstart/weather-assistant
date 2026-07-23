package com.weather.assistant.ai;

import com.weather.assistant.advice.AdviceService;
import com.weather.assistant.ai.dto.BriefingRequest;
import com.weather.assistant.ai.dto.BriefingResponse;
import com.weather.assistant.common.ApiResponse;
import com.weather.assistant.common.constant.WeatherStatus;
import com.weather.assistant.weather.WeatherService;
import com.weather.assistant.weather.dto.WeatherNowResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 播报接口：实况 → 规则建议 → Spring AI 文案。
 */
@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class BriefingController {

    private static final String FALLBACK_WEATHER_LINE = "暂无实况";

    private final WeatherService weatherService;
    private final AdviceService adviceService;
    private final AiBriefingService aiBriefingService;

    /**
     * 生成天气播报与建议。
     *
     * @param request 请求体
     * @return 统一响应
     */
    @PostMapping("/briefing")
    public ApiResponse<BriefingResponse> briefing(@Valid @RequestBody BriefingRequest request) {
        WeatherNowResponse now = weatherService.getNow(request.city());
        AdviceService.AdviceResult advice = adviceService.fromWeather(now);
        String weatherLine = buildWeatherLine(now);
        String text = aiBriefingService.buildBriefing(
                now.city(),
                weatherLine,
                new AiBriefingService.AdviceLines(advice.clothing(), advice.outing()),
                request.style());
        BriefingResponse response = new BriefingResponse(
                now,
                advice.clothing(),
                advice.outing(),
                text,
                null);
        return ApiResponse.ok(response);
    }

    /**
     * 拼装实况摘要行，供大模型润色。
     */
    private static String buildWeatherLine(WeatherNowResponse now) {
        if (now == null) {
            return FALLBACK_WEATHER_LINE;
        }
        if (!WeatherStatus.OK.equals(now.status())) {
            return StringUtils.hasText(now.message()) ? now.message() : FALLBACK_WEATHER_LINE;
        }
        StringBuilder sb = new StringBuilder();
        if (StringUtils.hasText(now.weather())) {
            sb.append(now.weather());
        }
        if (StringUtils.hasText(now.temperature())) {
            if (!sb.isEmpty()) {
                sb.append("，");
            }
            sb.append(now.temperature()).append("℃");
        }
        if (StringUtils.hasText(now.humidity())) {
            if (!sb.isEmpty()) {
                sb.append("，");
            }
            sb.append("湿度").append(now.humidity()).append("%");
        }
        if (StringUtils.hasText(now.wind())) {
            if (!sb.isEmpty()) {
                sb.append("，");
            }
            sb.append(now.wind());
        }
        if (StringUtils.hasText(now.aqi())) {
            if (!sb.isEmpty()) {
                sb.append("，");
            }
            sb.append("AQI ").append(now.aqi());
        }
        return sb.isEmpty() ? FALLBACK_WEATHER_LINE : sb.toString();
    }
}
