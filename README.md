# 天气助手

前后端分离的智能天气助手（骨架阶段）。

## 技术栈

| 层 | 选型 |
|----|------|
| 前端 | Vue 3 + Vite + TypeScript + Element Plus + Pinia |
| 后端 | Java 21 + Spring Boot 3 + **Spring AI** + Lombok |
| 天气 | 聚合数据（juhe.cn） |
| AI / 语音 | Spring AI ChatClient → 讯飞星火 ChatModel；讯飞 TTS |
| 缓存 / 库 | Redis（后续） / 骨架默认 H2，生产可切 MySQL |

## 目录

```
backend/     Spring Boot 后端
frontend/    Vue3 前端
easysdd/     规格与协作骨架（architecture / features / issues / compound）
```

## 本地启动

### 后端

```bash
cd backend
# 可选：复制并填写密钥
# cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml
mvn spring-boot:run
```

- 健康检查：`http://localhost:8080/api/health`
- Swagger：`http://localhost:8080/swagger-ui.html`

环境变量（可选）：

- `JUHE_API_KEY` 聚合数据 key
- `XUNFEI_APP_ID` / `XUNFEI_API_KEY` / `XUNFEI_API_SECRET` 讯飞

### 前端

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173`。开发时 `/api` 由 Vite 代理到 `8080`。

## 已有骨架接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/health` | 健康检查 |
| GET | `/api/weather/now?city=` | 实时天气（占位） |
| POST | `/api/weather/briefing` | 播报 + 建议（占位） |
| POST | `/api/tts` | TTS（占位） |
| POST | `/api/share` | 创建分享 + 二维码 |
| GET | `/api/share/{id}` | 分享快照 |

## 下一步

1. 接入聚合数据真实天气查询 + Redis 缓存  
2. 完善穿衣/出行规则字段（降水、风力等）  
3. 实现 `XunfeiSparkChatModel` 替换 `StubChatModel`，并接入讯飞 TTS  
4. 分享海报图与持久化分享记录  

架构说明见 `easysdd/architecture/DESIGN.md`。
