package com.weather.assistant.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/** 启用 weather.* 配置绑定 */
@Configuration
@EnableConfigurationProperties(WeatherProperties.class)
public class AppConfig {
}
