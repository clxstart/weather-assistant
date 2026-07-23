package com.weather.assistant.ai;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 骨架用 ChatModel：不调用外部大模型，按 Prompt 内容拼一段可读播报。
 * 真实环境应替换为讯飞星火等实现，接口签名保持不变。
 */
public class StubChatModel implements ChatModel {

    private static final int MAX_PROMPT_PREVIEW = 180;
    private static final String EMPTY_PROMPT_HINT = "暂无输入，请先查询天气。";

    @Override
    public ChatResponse call(Prompt prompt) {
        String userText = prompt == null ? "" : prompt.getContents();
        String content = "【Spring AI 骨架播报】" + summarize(userText);
        Generation generation = new Generation(new AssistantMessage(content));
        return new ChatResponse(List.of(generation));
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        // 流式能力骨架：一次性推送整段结果
        return Flux.just(call(prompt));
    }

    /**
     * 截断过长 prompt，避免日志/响应膨胀。
     */
    private static String summarize(String userText) {
        if (!StringUtils.hasText(userText)) {
            return EMPTY_PROMPT_HINT;
        }
        String trimmed = userText.replace('\n', ' ').trim();
        if (trimmed.length() > MAX_PROMPT_PREVIEW) {
            return trimmed.substring(0, MAX_PROMPT_PREVIEW) + "…";
        }
        return trimmed;
    }
}
