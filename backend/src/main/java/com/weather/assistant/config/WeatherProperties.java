package com.weather.assistant.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 外部服务配置，前缀 weather.*（见 application.yml）。
 */
@ConfigurationProperties(prefix = "weather")
public record WeatherProperties(Juhe juhe, Xunfei xunfei) {

    /** 聚合数据 */
    public record Juhe(String baseUrl, String apiKey) {
    }

    /** 讯飞：星火 + TTS 可共用或分产品密钥 */
    public record Xunfei(Spark spark, Tts tts) {
    }

    /** 讯飞星火大模型 */
    public record Spark(String appId, String apiKey, String apiSecret) {
    }

    /** 讯飞语音合成 */
    public record Tts(String appId, String apiKey, String apiSecret) {
    }
}
