## 1. 系统概述
本项目采用 **SLF4J + Lombok** 作为日志记录方案，底层依赖 Spring Boot Starter Web 默认集成的 **Logback** 框架。日志主要用于业务逻辑追踪（如应用查询）和全局异常捕获。

## 2. 核心组件与配置
- **日志框架**：SLF4J (Simple Logging Facade for Java)
- **实现层**：Logback (通过 `spring-boot-starter-web` 引入)
- **初始化方式**：使用 Lombok 的 `@Slf4j` 注解在类级别自动生成 `log` 实例。
- **配置文件**：
  - `src/main/resources/application.yml`：指定激活 `local` 环境。
  - `src/main/resources/application-local.yml`：当前未发现显式的 `logging.level` 或 `logging.pattern` 配置，意味着项目沿用 Spring Boot 的默认日志输出格式和控制台输出策略。
  - **AI 交互日志**：在 `application-local.yml` 中开启了 Langchain4j 的请求/响应日志 (`log-requests: true`, `log-responses: true`)，用于调试 AI 代码生成过程中的 Prompt 和返回结果。

## 3. 使用模式与规范
- **注解驱动**：所有需要记录日志的类均通过 `@Slf4j` 注入 logger，例如 `AppController`、`GlobalExceptionHandler` 和 `AiCodeGeneratorFacade`。
- **日志级别策略**：
  - **INFO**：用于关键业务流程的状态确认，如 `AppController#getAppVOById` 中记录数据库查询结果。
  - **ERROR**：用于异常处理，如 `GlobalExceptionHandler` 中记录 `BusinessException` 和 `RuntimeException` 的堆栈信息，以及 `AiCodeGeneratorFacade` 中记录代码保存失败的错误。
- **结构化输出**：目前主要采用字符串模板格式化（如 `log.info("查询应用信息，id={}", id)`），未观察到复杂的 MDC（Mapped Diagnostic Context）或 JSON 结构化日志配置。

## 4. 开发者指南
- **引入日志**：在类上添加 `@Slf4j` 注解即可使用 `log` 对象。
- **记录规范**：
  - 避免在循环中打印大量 INFO 日志。
  - 异常日志应包含完整的堆栈信息（如 `log.error("msg", e)`）。
  - 敏感信息（如用户密码、API Key）严禁打印到日志中。
- **调试建议**：若需查看 AI 生成的原始 Prompt 或模型返回，可检查 `application-local.yml` 中 Langchain4j 相关的日志配置。