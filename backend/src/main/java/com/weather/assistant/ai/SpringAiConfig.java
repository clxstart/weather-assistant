package com.weather.assistant.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring AI 配置：注册 ChatModel 与 ChatClient。
 * <p>
 * 讯飞星火没有官方 starter 时，通过自定义 {@link ChatModel} 实现接入，
 * 业务层统一用 {@link ChatClient}，后续换模型不必改调用方。
 */
@Configuration
public class SpringAiConfig {

    /**
     * 默认 ChatModel：骨架阶段用本地占位实现；接入讯飞后可替换为 XunfeiSparkChatModel。
     */
    @Bean
    public ChatModel chatModel() {
        return new StubChatModel();
    }

    /**
     * 对外暴露的 ChatClient，封装提示词与调用链。
     */
    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
