package com.weather.assistant.tts.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * TTS 请求。
 *
 * @param text 待合成文本
 */
public record TtsRequest(@NotBlank(message = "合成文本不能为空") String text) {
}
