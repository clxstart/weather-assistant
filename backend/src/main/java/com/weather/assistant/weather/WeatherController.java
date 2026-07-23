package com.weather.assistant.weather;

import com.weather.assistant.common.ApiResponse;
import com.weather.assistant.weather.dto.WeatherNowResponse;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 天气查询 REST 接口。
 */
@Validated
@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService weatherService;

    /**
     * 实时天气（骨架：返回占位结构，后续接聚合数据）。
     *
     * @param city 城市名
     * @return 统一响应
     */
    @GetMapping("/now")
    public ApiResponse<WeatherNowResponse> now(@RequestParam @NotBlank(message = "城市不能为空") String city) {
        return ApiResponse.ok(weatherService.getNow(city));
    }
}
