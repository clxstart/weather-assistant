package com.weather.assistant.tts;

import com.weather.assistant.common.ApiResponse;
import com.weather.assistant.tts.dto.TtsRequest;
import com.weather.assistant.tts.dto.TtsResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TTS REST 接口。
 */
@RestController
@RequestMapping("/api/tts")
@RequiredArgsConstructor
public class TtsController {

    private final TtsService ttsService;

    /**
     * 文本转语音。
     *
     * @param request 请求体
     * @return 统一响应
     */
    @PostMapping
    public ApiResponse<TtsResponse> synthesize(@Valid @RequestBody TtsRequest request) {
        return ApiResponse.ok(ttsService.synthesizeStub(request.text()));
    }
}
