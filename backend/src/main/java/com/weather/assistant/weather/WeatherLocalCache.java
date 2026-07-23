package com.weather.assistant.weather;

import com.weather.assistant.weather.dto.WeatherNowResponse;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 进程内天气短缓存，降低聚合数据调用次数（后续可替换为 Redis）。
 */
@Component
public class WeatherLocalCache {

    /** 默认 TTL：15 分钟 */
    private static final Duration DEFAULT_TTL = Duration.ofMinutes(15);

    private final Map<String, CacheEntry> store = new ConcurrentHashMap<>();

    /**
     * 读取未过期缓存。
     *
     * @param city 城市
     * @return 命中则返回
     */
    public Optional<WeatherNowResponse> get(String city) {
        String key = normalizeKey(city);
        CacheEntry entry = store.get(key);
        if (entry == null) {
            return Optional.empty();
        }
        if (Instant.now().isAfter(entry.expireAt())) {
            store.remove(key, entry);
            return Optional.empty();
        }
        return Optional.of(entry.value());
    }

    /**
     * 写入缓存。
     *
     * @param city  城市
     * @param value 实况
     */
    public void put(String city, WeatherNowResponse value) {
        if (value == null) {
            return;
        }
        store.put(normalizeKey(city), new CacheEntry(value, Instant.now().plus(DEFAULT_TTL)));
    }

    private static String normalizeKey(String city) {
        return city == null ? "" : city.trim();
    }

    private record CacheEntry(WeatherNowResponse value, Instant expireAt) {
    }
}
