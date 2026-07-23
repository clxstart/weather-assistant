package com.weather.assistant.ai.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 播报请求体。
 *
 * @param city  城市，必填
 * @param style 播报风格，可选，如「口语」「简洁」
 */
public record BriefingRequest(
        @NotBlank(message = "城市不能为空") String city,
        String style
) {
}
