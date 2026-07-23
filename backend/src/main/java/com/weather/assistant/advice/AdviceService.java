package com.weather.assistant.advice;

import com.weather.assistant.common.constant.WeatherAdviceConstants;
import com.weather.assistant.weather.dto.WeatherNowResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 穿衣 / 出行规则引擎。
 * <p>
 * 优先用阈值与天气现象给出可解释结论，再交给大模型润色话术。
 */
@Service
public class AdviceService {

    /**
     * 基于完整实况生成建议（温度 + 天气现象 + 风力关键词）。
     *
     * @param now 实况，可为 null
     * @return 穿衣与出行列表（永不返回 null）
     */
    public AdviceResult fromWeather(WeatherNowResponse now) {
        Double temperature = parseTemp(now == null ? null : now.temperature());
        String weather = now == null ? null : now.weather();
        String wind = now == null ? null : now.wind();
        return build(temperature, weather, wind);
    }

    /**
     * 按摄氏温度生成建议（兼容旧调用）。
     *
     * @param temperature 温度（℃），可为 null
     * @return 穿衣与出行列表
     */
    public AdviceResult fromTemperatureCelsius(Double temperature) {
        return build(temperature, null, null);
    }

    private AdviceResult build(Double temperature, String weather, String wind) {
        List<String> clothing = new ArrayList<>();
        List<String> outing = new ArrayList<>();

        applyTemperatureRules(temperature, clothing, outing);
        applyWeatherPhenomenonRules(weather, clothing, outing);
        applyWindRules(wind, clothing, outing);

        if (clothing.isEmpty()) {
            clothing.add("暂无足够数据，请按体感增减衣物");
        }
        if (outing.isEmpty()) {
            outing.add("关注临近预报后再安排出行");
        }
        return new AdviceResult(unmodifiable(clothing), unmodifiable(outing));
    }

    private static void applyTemperatureRules(Double temperature, List<String> clothing, List<String> outing) {
        if (temperature == null) {
            return;
        }
        if (temperature <= WeatherAdviceConstants.COLD_MAX) {
            clothing.add("厚羽绒服或大衣");
            clothing.add("帽子与手套");
            outing.add("尽量缩短户外停留时间");
        } else if (temperature <= WeatherAdviceConstants.COOL_MAX) {
            clothing.add("外套 + 长裤");
            clothing.add("可备薄毛衣");
            outing.add("早晚温差大，注意添衣");
        } else if (temperature <= WeatherAdviceConstants.MILD_MAX) {
            clothing.add("薄外套或长袖");
            outing.add("适合户外活动");
        } else {
            clothing.add("短袖透气衣物");
            clothing.add("注意防晒与补水");
            outing.add("高温时段减少剧烈运动");
        }
    }

    private static void applyWeatherPhenomenonRules(String weather, List<String> clothing, List<String> outing) {
        if (!StringUtils.hasText(weather)) {
            return;
        }
        String info = weather.trim();
        if (containsAny(info, "雨", "雷", "雪", "雹")) {
            clothing.add("备雨具 / 防水外套");
            outing.add("雨雪天气注意路面湿滑，减少非必要出行");
        }
        if (containsAny(info, "雾", "霾", "沙", "尘")) {
            outing.add("能见度或空气一般，敏感人群减少户外");
            clothing.add("可佩戴口罩");
        }
        if (containsAny(info, "晴") && !containsAny(info, "雨")) {
            outing.add("日照较强时可注意防晒");
        }
    }

    private static void applyWindRules(String wind, List<String> clothing, List<String> outing) {
        if (!StringUtils.hasText(wind)) {
            return;
        }
        // 粗略识别较高风力文案：4级及以上或「大风」
        if (containsAny(wind, "大风", "4级", "5级", "6级", "7级", "8级", "9级")) {
            clothing.add("防风外套，注意固定帽檐");
            outing.add("风力较大，高空坠物风险上升，谨慎骑行");
        }
    }

    private static boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static Double parseTemp(String temperature) {
        if (!StringUtils.hasText(temperature)) {
            return null;
        }
        try {
            return Double.parseDouble(temperature.replace("℃", "").trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static List<String> unmodifiable(List<String> source) {
        return Collections.unmodifiableList(source);
    }

    /**
     * 规则结果。
     *
     * @param clothing 穿衣建议
     * @param outing   出行建议
     */
    public record AdviceResult(List<String> clothing, List<String> outing) {
    }
}
