package com.weather.assistant.share.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 创建分享请求。
 *
 * @param city 城市
 * @param text 播报文案或分享正文
 */
public record CreateShareRequest(
        @NotBlank(message = "城市不能为空") String city,
        @NotBlank(message = "分享正文不能为空") String text
) {
}
