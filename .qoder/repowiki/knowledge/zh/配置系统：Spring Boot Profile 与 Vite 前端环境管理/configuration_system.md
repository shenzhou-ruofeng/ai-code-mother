## 1. 系统概述
本项目采用前后端分离架构，配置系统分为后端（Spring Boot）和前端（Vue 3 + Vite）两部分。

- **后端**：基于 Spring Boot 的 `application.yml` 和 Profile 机制进行分层配置管理。通过 `spring.profiles.active` 激活特定环境（如 `local`），实现数据库、AI 服务密钥等敏感信息的隔离。
- **前端**：基于 Vite 构建，目前主要通过硬编码在 `request.ts` 中的 `baseURL` 进行 API 地址配置，缺乏多环境变量文件（`.env`）支持。

## 2. 关键配置文件

### 后端配置
- `src/main/resources/application.yml`：主配置文件，仅定义 `spring.profiles.active: local`，用于切换环境。
- `src/main/resources/application-local.yml`：本地开发环境配置，包含：
  - **数据库**：MySQL 连接信息（URL, username, password）。
  - **服务器**：端口 `8123`，上下文路径 `/api`。
  - **AI 集成**：LangChain4j 配置，包括 DeepSeek API 的 `base-url`、`api-key`、模型名称及超时参数。
  - **文档**：Knife4j/SpringDoc 的扫描路径与语言设置。

### 前端配置
- `ai-code-mother-frontend/vite.config.ts`：Vite 构建配置，定义了路径别名 `@` 指向 `src` 目录。
- `ai-code-mother-frontend/src/request.ts`：Axios 实例配置，硬编码了后端 API 地址 `http://localhost:8123/api`。
- `ai-code-mother-frontend/package.json`：定义了开发脚本 `dev` (vite) 和构建脚本 `build`。

## 3. 架构与约定

### 后端配置分层
1. **Profile 驱动**：利用 Spring Boot 的 Profile 特性，将不同环境的配置拆分为 `application-{profile}.yml`。当前仅实现了 `local` 环境。
2. **敏感信息管理**：AI API Key 和数据库密码直接明文存储在 `application-local.yml` 中。**注意**：在生产环境中，应通过环境变量或外部配置中心（如 Nacos、Vault）注入，避免提交至版本控制系统。
3. **自动化配置**：通过 `langchain4j-open-ai-spring-boot-starter` 自动绑定 `langchain4j.open-ai.*` 属性，简化 AI 客户端初始化。

### 前端配置现状
1. **硬编码 API 地址**：前端请求拦截器中直接写死了后端地址，导致开发与生产环境切换时需要修改代码。
2. **缺乏环境变量抽象**：未使用 `.env.development` 或 `.env.production` 文件，也未在 `vite.config.ts` 中定义 `define` 全局常量。

## 4. 开发者规范与建议

1. **后端配置扩展**：
   - 新增环境时，创建 `application-{env}.yml` 并在主文件中激活。
   - **严禁**将包含真实 API Key 的 `application-local.yml` 提交到公共仓库。建议使用 `.gitignore` 排除本地配置文件，或使用环境变量占位符（如 `${DEEPSEEK_API_KEY}`）。

2. **前端配置优化**：
   - 建议引入 `.env` 文件管理 API 地址：
     ```properties
     # .env.development
     VITE_API_BASE_URL=http://localhost:8123/api
     ```
   - 在 `request.ts` 中使用 `import.meta.env.VITE_API_BASE_URL` 替代硬编码地址。

3. **配置一致性**：
   - 确保前端的 `baseURL` 与后端 `server.servlet.context-path` 保持一致。
   - 跨域配置（`CorsConfig.java`）需与前端部署域名匹配。
