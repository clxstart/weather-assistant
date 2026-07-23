package com.weather.assistant.weather.juhe;

import com.weather.assistant.common.constant.ResultCode;
import com.weather.assistant.common.exception.BizException;
import com.weather.assistant.config.WeatherProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

/**
 * 聚合数据 simpleWeather HTTP 客户端。
 * <p>
 * 文档接口：GET {baseUrl}/simpleWeather/query?city=xx&key=xx
 * 参考：聚合数据全国天气预报产品。
 */
@Slf4j
@Component
public class JuheWeatherClient {

    /** 查询路径（相对 base-url） */
    private static final String QUERY_PATH = "/simpleWeather/query";

    private final WeatherProperties properties;
    private final RestClient restClient;

    public JuheWeatherClient(WeatherProperties properties, RestClient.Builder restClientBuilder) {
        this.properties = properties;
        this.restClient = restClientBuilder.build();
    }

    /**
     * 按城市名查询实时天气。
     *
     * @param city 城市中文名，如「北京」
     * @return 聚合原始响应
     */
    public JuheSimpleWeatherResponse queryByCity(String city) {
        WeatherProperties.Juhe juhe = properties.juhe();
        if (juhe == null || !StringUtils.hasText(juhe.apiKey())) {
            throw new BizException(ResultCode.BAD_REQUEST, "未配置聚合数据 JUHE_API_KEY");
        }
        String baseUrl = StringUtils.hasText(juhe.baseUrl())
                ? juhe.baseUrl().replaceAll("/$", "")
                : "https://apis.juhe.cn";

        // 中文城市名需要编码；不要使用 alreadyEncoded=true
        URI uri = UriComponentsBuilder
                .fromUriString(baseUrl + QUERY_PATH)
                .queryParam("city", city)
                .queryParam("key", juhe.apiKey())
                .encode()
                .build()
                .toUri();

        try {
            JuheSimpleWeatherResponse body = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(JuheSimpleWeatherResponse.class);
            if (body == null) {
                throw new BizException(ResultCode.INTERNAL_ERROR, "聚合数据返回空响应");
            }
            return body;
        } catch (BizException ex) {
            throw ex;
        } catch (RestClientException ex) {
            log.error("调用聚合数据失败 city={}", city, ex);
            throw new BizException(ResultCode.INTERNAL_ERROR, "聚合数据请求失败：" + rootMessage(ex));
        }
    }

    private static String rootMessage(Throwable ex) {
        String msg = ex.getMessage();
        return msg == null ? ex.getClass().getSimpleName() : msg;
    }
}
