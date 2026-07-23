package com.weather.assistant.tts;

import com.weather.assistant.tts.dto.TtsResponse;
import org.springframework.stereotype.Service;

/**
 * 讯飞语音合成服务骨架。
 * 后续返回可播放 audioUrl 或 base64，供前端 Audio 播放。
 */
@Service
public class TtsService {

    /**
     * 文本转语音（占位实现）。
     *
     * @param text 待合成文本
     * @return TTS 结果
     */
    public TtsResponse synthesizeStub(String text) {
        int length = text == null ? 0 : text.length();
        return new TtsResponse(null, "TTS 未接入，文案长度=" + length);
    }
}
