package com.weather.assistant.share;

import com.weather.assistant.common.ApiResponse;
import com.weather.assistant.common.constant.ResultCode;
import com.weather.assistant.common.exception.BizException;
import com.weather.assistant.share.dto.CreateShareRequest;
import com.weather.assistant.share.dto.ShareCreatedResponse;
import com.weather.assistant.share.dto.ShareSnapshotResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 分享创建与查询接口。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ShareController {

    private final ShareService shareService;

    /**
     * 创建分享。
     */
    @PostMapping("/share")
    public ApiResponse<ShareCreatedResponse> create(@Valid @RequestBody CreateShareRequest request) {
        return ApiResponse.ok(shareService.create(request.city(), request.text()));
    }

    /**
     * 查询分享快照。
     */
    @GetMapping("/share/{shareId}")
    public ApiResponse<ShareSnapshotResponse> get(@PathVariable String shareId) {
        return shareService.find(shareId)
                .map(ApiResponse::ok)
                .orElseThrow(() -> new BizException(ResultCode.NOT_FOUND, "分享不存在或已过期"));
    }
}
