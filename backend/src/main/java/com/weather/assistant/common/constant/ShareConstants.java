package com.weather.assistant.common.constant;

/**
 * 分享模块常量。
 */
public final class ShareConstants {

    /** 分享 ID 长度（去横线 UUID 截取） */
    public static final int SHARE_ID_LENGTH = 12;

    /** 二维码边长（像素） */
    public static final int QR_SIZE_PX = 200;

    /** 骨架阶段前端分享页基址（后续改配置项） */
    public static final String DEFAULT_SHARE_PAGE_BASE = "http://localhost:5173/s/";

    private ShareConstants() {
    }
}
