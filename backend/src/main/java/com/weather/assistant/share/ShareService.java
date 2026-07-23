package com.weather.assistant.share;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.weather.assistant.common.constant.ResultCode;
import com.weather.assistant.common.constant.ShareConstants;
import com.weather.assistant.common.exception.BizException;
import com.weather.assistant.share.dto.ShareCreatedResponse;
import com.weather.assistant.share.dto.ShareSnapshotResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 分享服务：生成 shareId、页面链接与二维码。
 * 骨架使用进程内 Map；后续改为 MySQL 持久化。
 */
@Slf4j
@Service
public class ShareService {

    /** 内存快照存储（重启丢失） */
    private final Map<String, ShareSnapshotResponse> store = new ConcurrentHashMap<>();

    /**
     * 创建分享并生成二维码。
     *
     * @param city 城市
     * @param text 正文
     * @return 创建结果
     */
    public ShareCreatedResponse create(String city, String text) {
        String shareId = generateShareId();
        String pageUrl = ShareConstants.DEFAULT_SHARE_PAGE_BASE + shareId;
        String qrCode = toQrBase64(pageUrl);
        ShareSnapshotResponse snapshot = new ShareSnapshotResponse(shareId, city, text, pageUrl, qrCode);
        store.put(shareId, snapshot);
        log.info("创建分享 shareId={}, city={}", shareId, city);
        return new ShareCreatedResponse(shareId, pageUrl, qrCode, null);
    }

    /**
     * 按 ID 查询快照。
     *
     * @param shareId 分享 ID
     * @return 快照，不存在则为 empty
     */
    public Optional<ShareSnapshotResponse> find(String shareId) {
        return Optional.ofNullable(store.get(shareId));
    }

    private static String generateShareId() {
        String raw = UUID.randomUUID().toString().replace("-", "");
        return raw.substring(0, ShareConstants.SHARE_ID_LENGTH);
    }

    /**
     * 将链接编码为 PNG Base64 data URL。
     */
    private static String toQrBase64(String content) {
        try {
            BitMatrix matrix = new QRCodeWriter().encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    ShareConstants.QR_SIZE_PX,
                    ShareConstants.QR_SIZE_PX);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception ex) {
            log.error("二维码生成失败 content={}", content, ex);
            throw new BizException(ResultCode.INTERNAL_ERROR, "二维码生成失败");
        }
    }
}
