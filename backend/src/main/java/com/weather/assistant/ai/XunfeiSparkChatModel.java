package com.weather.assistant.ai;

import com.weather.assistant.config.WeatherProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 讯飞星火 ChatModel 占位实现（Spring AI 适配层）。
 * <p>
 * 后续在此完成 WebSocket/HTTP 鉴权与协议解析；业务侧继续只依赖 ChatModel / ChatClient。
 * 当前未启用为 Bean，避免无密钥时误用；接入时在 {@link SpringAiConfig} 中替换 Stub。
 */
@RequiredArgsConstructor
public class XunfeiSparkChatModel implements ChatModel {

    private final WeatherProperties.Spark spark;

    @Override
    public ChatResponse call(Prompt prompt) {
        if (!isConfigured()) {
            throw new IllegalStateException(
                    "讯飞星火未配置：请设置 XUNFEI_APP_ID / XUNFEI_API_KEY / XUNFEI_API_SECRET");
        }
        // TODO: 调用讯飞星火 HTTP/WebSocket，将 prompt 转为协议消息，再映射为 AssistantMessage
        String promptText = prompt == null ? "" : prompt.getContents();
        String text = "讯飞星火 ChatModel 骨架尚未实现真实调用。prompt=" + promptText;
        return new ChatResponse(List.of(new Generation(new AssistantMessage(text))));
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        return Flux.just(call(prompt));
    }

    private boolean isConfigured() {
        if (spark == null) {
            return false;
        }
        return StringUtils.hasText(spark.appId())
                && StringUtils.hasText(spark.apiKey())
                && StringUtils.hasText(spark.apiSecret());
    }
}
