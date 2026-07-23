package com.weather.assistant.ai.dto;

import com.weather.assistant.weather.dto.WeatherNowResponse;

import java.util.List;

/**
 * 播报响应：实况 + 建议 + 文案 + 可选 TTS 地址。
 *
 * @param weather  实况
 * @param clothing 穿衣建议列表（不为 null）
 * @param outing   出行建议列表（不为 null）
 * @param text     自然语言播报
 * @param ttsUrl   语音地址，未接入时为 null
 */
public record BriefingResponse(
        WeatherNowResponse weather,
        List<String> clothing,
        List<String> outing,
        String text,
        String ttsUrl
) {
}
