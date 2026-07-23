package com.weather.assistant.advice;

import com.weather.assistant.common.constant.WeatherAdviceConstants;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 穿衣 / 出行规则引擎。
 * <p>
 * 优先用阈值规则给出可解释结论，再交给大模型润色话术。
 */
@Service
public class AdviceService {

    /**
     * 按摄氏温度生成建议。
     *
     * @param temperature 温度（℃），可为 null
     * @return 穿衣与出行列表（永不返回 null）
     */
    public AdviceResult fromTemperatureCelsius(Double temperature) {
        List<String> clothing = new ArrayList<>();
        List<String> outing = new ArrayList<>();

        if (temperature == null) {
            clothing.add("暂无温度数据，请按体感增减衣物");
            outing.add("关注临近预报后再安排出行");
            return new AdviceResult(unmodifiable(clothing), unmodifiable(outing));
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

        return new AdviceResult(unmodifiable(clothing), unmodifiable(outing));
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
