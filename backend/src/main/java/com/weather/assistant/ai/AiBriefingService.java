package com.weather.assistant.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 自然语言播报服务：通过 Spring AI {@link ChatClient} 生成口语化文案。
 */
@Service
@RequiredArgsConstructor
public class AiBriefingService {

    private static final String DEFAULT_CLOTHING = "按体感穿衣";
    private static final String DEFAULT_OUTING = "注意临近天气";
    private static final String DEFAULT_STYLE = "口语、简洁";

    private final ChatClient chatClient;

    /**
     * 生成播报文案。
     *
     * @param city        城市名
     * @param weatherLine 实况摘要
     * @param advice      规则建议
     * @param style       风格，可空
     * @return 播报正文
     */
    public String buildBriefing(String city, String weatherLine, AdviceLines advice, String style) {
        String clothing = joinOrDefault(advice == null ? null : advice.clothing(), DEFAULT_CLOTHING);
        String outing = joinOrDefault(advice == null ? null : advice.outing(), DEFAULT_OUTING);
        String styleHint = StringUtils.hasText(style) ? style : DEFAULT_STYLE;

        // 系统提示：只润色，不编造天气数字
        String system = """
                你是天气播报助手。根据给定的真实天气与规则建议，生成一段中文口语播报。
                要求：不要编造未提供的数据；可轻微润色；控制在 120 字内；风格：%s。
                """.formatted(styleHint);

        String user = """
                城市：%s
                天气：%s
                穿衣建议：%s
                出行建议：%s
                请直接输出播报正文，不要标题。
                """.formatted(city, weatherLine, clothing, outing);

        return chatClient.prompt()
                .system(system)
                .user(user)
                .call()
                .content();
    }

    private static String joinOrDefault(List<String> items, String defaultValue) {
        if (CollectionUtils.isEmpty(items)) {
            return defaultValue;
        }
        return String.join("、", items);
    }

    /**
     * 规则建议行数据，供 prompt 拼接。
     *
     * @param clothing 穿衣
     * @param outing   出行
     */
    public record AdviceLines(List<String> clothing, List<String> outing) {
    }
}
