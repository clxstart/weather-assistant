package com.weather.assistant.share.dto;

/**
 * 创建分享结果。
 *
 * @param shareId       分享 ID
 * @param pageUrl       分享页 URL
 * @param qrCodeBase64  二维码 data URL
 * @param imageUrl      海报图地址（二期）
 */
public record ShareCreatedResponse(
        String shareId,
        String pageUrl,
        String qrCodeBase64,
        String imageUrl
) {
}
