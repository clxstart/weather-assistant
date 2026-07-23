# Open-Meteo 能力边界（v1 调研）

调研日期：2026-07-23  
用途：支撑「缓存与落库」「规则策略」「城市搜索」决策票。

## 结论摘要

| 项 | 结论 |
|----|------|
| 是否 API Key | **公开免费端不需要 key**（`api.open-meteo.com` 等） |
| 开源 | 服务端可自托管（GitHub open-meteo/open-meteo）；公共 API 适合原型与非商业评估 |
| 商业使用 | 公共免费层 **不允许商业使用**；商业需订阅拿到 `customer-api.open-meteo.com` + key。个人学习/开源作品评估可先走免费层；若项目要商用需另决策 |
| 中国覆盖 | 实测北京 lat/lon 预报与空气质量均有返回；模型含 CMA 等，坐标全球可用 |
| 地理编码中文 | `geocoding-api.open-meteo.com` + `language=zh` 可搜「北京」等，返回 lat/lon/timezone/admin |

## 端点（v1 相关）

1. **预报** `GET https://api.open-meteo.com/v1/forecast`
2. **空气质量** `GET https://air-quality-api.open-meteo.com/v1/air-quality`
3. **地理编码** `GET https://geocoding-api.open-meteo.com/v1/search`

均以 **纬度 + 经度** 为主键；城市名必须先 geocoding。

## 免费层额度（pricing 页公开信息，以官方为准）

公开 / Open-Access 大约限制：

- 约 **600 calls / min**
- 约 **5_000 calls / hour**
- 约 **10_000 calls / day**
- 约 **300_000 calls / month**
- 商业使用：否

对个人本机 + 缓存的 v1 足够；**无缓存的高并发公网服务**会顶到限额。

## 实测字段（2026-07-23）

### Forecast（北京 39.9, 116.4）

请求示例：

```http
GET /v1/forecast?latitude=39.9&longitude=116.4
  &current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m
  &daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,uv_index_max
  &timezone=Asia/Shanghai&forecast_days=7
```

有用字段：

- `current`: 温度 °C、相对湿度 %、WMO `weather_code`、风速 km/h
- `daily`: 7 日最高/最低温、降水合计 mm、`uv_index_max`、`weather_code`
- `timezone` / `utc_offset_seconds` / `elevation`

可扩展（文档变量表，未全部实测）：小时降水概率、体感温度、能见度等——规格阶段按需勾选。

### Air Quality

```http
GET /v1/air-quality?latitude=39.9&longitude=116.4
  &current=european_aqi,pm2_5,pm10,us_aqi&timezone=Asia/Shanghai
```

实测返回：`european_aqi`、`us_aqi`、`pm2_5`、`pm10`。  
生活指数可用 AQI + PM 做「空气」维度；中国国标 AQI 算法若需要需自算或映射，**不要假设 API 直接给国标 AQI**。

### Geocoding

```http
GET /v1/search?name=北京&count=3&language=zh&format=json
```

返回：`name`, `latitude`, `longitude`, `timezone`, `country`, `admin1`, `admin2`, `population`, `feature_code` 等。  
同名多结果（如多处「北京」地名）——UI/规则需消歧（population / feature_code / admin1）。

## 对缓存 TTL 的建议线索

| 数据类型 | 建议 TTL 起点（待「缓存与落库」票拍板） | 理由 |
|----------|------------------------------------------|------|
| current 天气 | 10–30 min | current interval 约 900s 量级 |
| daily 预报 | 1–6 h | 日尺度变化慢 |
| air quality current | 30–60 min | interval 约 3600s |
| geocoding 城市→坐标 | 7–30 天或永久字典 | 坐标极少变 |

## 规则引擎可用输入（v1）

- 穿衣：温度、体感（若取）、风速、降水、湿度、weather_code  
- 出行：降水、风速、weather_code、能见度（若取）  
- 生活指数：`uv_index_max`、AQI/PM、降水、温度  
- 播报文案：上述字段 + 城市名 + 时区本地日期  

## 风险与后续票依赖

1. **商用许可**：若仓库要标「可商用部署」，需订阅或自托管并核许可证——可进 Out of scope 或单独票。  
2. **国标空气质量**：只有 EAQI/USAQI/PM 时，展示文案要写清标准来源。  
3. **同名城市**：城市搜索票必须处理多结果。  
4. **限额**：Redis + Scheduler 预热热门城市是保护免费层的关键设计。

## 参考

- https://open-meteo.com/en/docs  
- https://open-meteo.com/en/docs/air-quality-api  
- https://open-meteo.com/en/docs/geocoding-api  
- https://open-meteo.com/en/pricing  
- 实测调用：forecast / air-quality / geocoding（见上）
