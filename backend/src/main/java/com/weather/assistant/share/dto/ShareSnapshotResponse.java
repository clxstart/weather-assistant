package com.weather.assistant.share.dto;

/**
 * 分享快照查询结果。
 *
 * @param shareId      分享 ID
 * @param city         城市
 * @param text         正文
 * @param pageUrl      页面链接
 * @param qrCodeBase64 二维码
 */
public record ShareSnapshotResponse(
        String shareId,
        String city,
        String text,
        String pageUrl,
        String qrCodeBase64
) {
}
