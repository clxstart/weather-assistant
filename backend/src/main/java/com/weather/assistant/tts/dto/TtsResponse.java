package com.weather.assistant.tts.dto;

/**
 * TTS 响应。
 *
 * @param audioUrl 可播放地址，未接入时为 null
 * @param message  说明信息
 */
public record TtsResponse(String audioUrl, String message) {
}
