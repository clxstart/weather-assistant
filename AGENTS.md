# AGENTS.md

本文件是 AI 协作的项目级硬约束入口。所有 easysdd 子工作流默认遵守本文件的所有规则。

## 代码规范

- **Java**：遵循《阿里巴巴 Java 开发手册》约定
  - 禁止魔法值，提取为常量类（`common/constant`）
  - DTO 放各模块 `dto` 包；Controller 薄、Service 承载业务
  - 统一响应 `ApiResponse` + 错误码 `ResultCode`；业务异常用 `BizException`
  - 异常必须记日志，禁止空 catch
  - 类/方法/关键分支使用**中文注释**；命名英文、语义清晰
  - 工具类构造私有；集合返回优先不可变视图
  - 允许使用 **Lombok**（`@RequiredArgsConstructor`、`@Slf4j` 等）减少样板代码；不要滥用 `@Data` 覆盖不可变 DTO
- **前端**：Vue 3 + TS，中文注释；API 类型与后端 DTO 对齐
- **AI**：业务只依赖 Spring AI `ChatClient`/`ChatModel`，讯飞以自定义 ChatModel 接入

## 禁止事项

- 禁止把 API Key、密钥提交进仓库
- 禁止在前端暴露聚合数据 / 讯飞密钥
- 禁止未经确认删除用户已有文档或生产数据
- 禁止静默返回假天气数据冒充真实 API（骨架占位必须带明确 status/message）

## 已知坑

- 骨架阶段 Redis 自动配置已 exclude，本机无 Redis 也可启动；天气使用 `WeatherLocalCache` 15 分钟 TTL
- 分享数据仅内存存储，进程重启后失效
- Spring AI 官方无讯飞 starter，使用 `StubChatModel` / `XunfeiSparkChatModel` 适配
- 聚合数据接口：`GET {base-url}/simpleWeather/query?city=&key=`；密钥只放环境变量 / `application-local.yml`

## UI 验证要求

- 涉及前端视觉/交互的改动，必须在浏览器里人工验证
