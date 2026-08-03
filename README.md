<div align="center">

# 🤖 AI Code Mother

### 一句话描述需求，AI 帮你把网站做出来

一个基于 **Spring Boot 3 + Vue 3 + LangChain4j** 的全栈 AI 代码生成平台 —— 通过自然语言对话即可生成可运行的 **HTML 页面 / 多文件网页 / Vue 工程**，支持 **SSE 流式实时渲染、一键部署上线、代码下载**，从想法到上线，全程 AI 代劳。

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![Vue](https://img.shields.io/badge/Vue-3.5-4FC08D?logo=vuedotjs&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-5.8-3178C6?logo=typescript&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-7-646CFF?logo=vite&logoColor=white)
![LangChain4j](https://img.shields.io/badge/LangChain4j-1.1-00A86B)
![MyBatis-Flex](https://img.shields.io/badge/MyBatis--Flex-1.11-2496ED)
![Ant Design Vue](https://img.shields.io/badge/Ant%20Design%20Vue-4-1677FF)
![License](https://img.shields.io/badge/License-MIT-green)

</div>

---

## 📖 项目简介

**AI Code Mother** 是一个「AI 应用商店 + 代码生成引擎」二合一的 Web 平台：

- **作为用户**：浏览精选的 AI 应用，与它们对话，AI 会实时「写出」一个网页/网站/Vue 工程，你可以**在线预览、一键部署、打包下载**，还能把满意的应用**发布分享**给其他用户；
- **作为管理员**：管理用户、应用与对话数据，维护平台内容；
- **作为开发者**：本仓库是一个**完整的全栈工程范例**，覆盖 AI 流式接入、Agent 工具调用、工作流编排、SSE 实时通信、权限体系、文件存储、浏览器自动化截图等大量真实生产场景。

> 💡 项目亮点：把「生成 → 解析 → 保存 → 部署 → 截图验证」全链路打通，AI 生成的代码不是停留在对话里的文字，而是**真实可访问的网站**。

---

## ✨ 核心特性

| | 特性 | 说明 |
|---|------|------|
| ⚡ | **SSE 流式生成** | 基于 Reactor Flux，AI 生成内容逐字实时渲染，「边生成边展示」，告别长时间等待 |
| 🧩 | **三种代码生成模式** | 单文件 HTML / 多文件（HTML+CSS+JS）/ 完整 Vue 工程，按需选择 |
| 🔧 | **AI Agent 工具调用** | LangChain4j 工具调用：文件读写、修改、删除、目录浏览，让 AI 自主「写代码」 |
| 🚀 | **一键部署上线** | 生成代码自动部署为静态站点并返回访问 URL，秒级上线 |
| 🖼️ | **浏览器截图验证** | Selenium + ChromeDriver 自动截图，亲眼确认部署效果 |
| 📦 | **代码下载** | 生成的完整工程一键打包为 ZIP 下载到本地 |
| 💬 | **对话历史** | 游标分页加载历史消息，Redis 记忆多轮上下文，对话不丢失 |
| 👥 | **用户体系** | 注册 / 登录 / 角色权限（user / admin），AOP 注解式鉴权 |
| 🗂️ | **应用管理** | 创建应用、自定义初始 Prompt、封面、优先级、浏览/编辑权限控制 |
| 🏷️ | **Markdown 渲染** | marked + highlight.js，代码块语法高亮，阅读体验拉满 |
| 📤 | **文件上传** | 阿里云 OSS 对象存储，封面图等静态资源云端托管 |
| 🛠️ | **工作流编排** | LangGraph4j 有状态工作流，支撑复杂多步生成任务 |
| 📚 | **接口文档** | Knife4j 自动生成在线 API 文档，前后端联调无忧 |

---

## 🖼️ 界面预览

> 以下截图来自项目实际运行环境（真实数据）

<div align="center">

**🏠 主页** — AI 应用广场与快捷生成入口

![主页](docs/screenshots/home.png)

**💬 应用对话页** — 左侧对话流，右侧实时网页预览

![应用对话页](docs/screenshots/chat.png)

**✏️ 应用编辑页** — 应用信息与部署配置管理

![应用编辑页](docs/screenshots/edit.png)

**🔐 登录页**

![登录页](docs/screenshots/login.png)

</div>

---

## 🛠️ 技术栈

### 后端

| 分类 | 技术 |
|------|------|
| 核心框架 | Spring Boot 3.5 · Spring MVC · Reactor (WebFlux) |
| AI 能力 | LangChain4j 1.1 · LangGraph4j · DeepSeek API · 流式对话 · Agent 工具调用 |
| 数据层 | MyBatis-Flex 1.11 · MySQL 8 · HikariCP |
| 缓存与会话 | Redis · Spring Session · Caffeine 本地缓存 |
| 自动化 | Selenium 4 · WebDriverManager（ChromeDriver 动态版本匹配） |
| 文件存储 | 阿里云 OSS SDK |
| 工具库 | Hutool · Lombok · Knife4j（API 文档） |

### 前端

| 分类 | 技术 |
|------|------|
| 框架 | Vue 3.5 · TypeScript 5.8 · Vite 7 |
| UI | Ant Design Vue 4 |
| 状态与路由 | Pinia · Vue Router 4 |
| 网络 | Axios（SSE 订阅 · 拦截器 · 未登录跳转） |
| 渲染 | marked · highlight.js |
| 工程化 | ESLint · Prettier · vue-tsc · OpenAPI2TS 自动生成类型 |

### 基础设施

- **MySQL**：用户表 / 应用表 / 对话历史表（见 [sql/create_table.sql](sql/create_table.sql)）
- **Redis**：会话存储 + 对话记忆 + 缓存

---

## 🏗️ 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                        前端 (Vue 3)                          │
│   路由 / Pinia / Ant Design Vue / Axios / SSE 事件订阅       │
└──────────────────────────┬──────────────────────────────────┘
                           │ HTTP / SSE 流式
┌──────────────────────────▼──────────────────────────────────┐
│                     后端 (Spring Boot)                       │
│  Controller 层 ──► Service 层 ──► Facade 编排器              │
│                                    │                         │
│                 ┌──────────────────┼──────────────────┐      │
│                 ▼                  ▼                  ▼      │
│        LangChain4j AI 服务   解析执行器(Parser)   保存执行器  │
│        (流式生成/工具调用)   HTML/多文件/Vue工程   (Saver)    │
│                 │                  │                  │      │
│        Redis 对话记忆        规范化产物模型        本地文件系统 │
└──────────────────────────┬──────────────────────────────────┘
                           │
        ┌──────────────────┼───────────────────┐
        ▼                  ▼                   ▼
     MySQL 数据        部署服务(静态站点)    阿里云 OSS
                    Selenium 截图验证        (图片上传)
```

**核心流水线**：`AI 流式生成 → 消息流处理器解析 → 产物保存落盘 → 一键部署 → 浏览器截图验证 → 返回访问 URL`

---

## 🚀 快速开始

### 环境要求

| 依赖 | 版本要求 | 说明 |
|------|---------|------|
| JDK | 21+ | 项目基于 Java 21 编译 |
| Maven | 3.8+ | 后端构建（可使用项目自带 `mvnw`） |
| Node.js | 18+ | 前端构建（建议 20+） |
| MySQL | 8.0+ | 业务数据库 |
| Redis | 6.0+ | 会话与对话记忆 |
| Chrome | 最新版 | 部署截图功能需要（ChromeDriver 自动匹配版本） |

### 第 1 步：初始化数据库

```sql
-- 使用项目提供的建表脚本
source sql/create_table.sql;
```

### 第 2 步：配置后端

复制 `src/main/resources/application-local.yml` 并填写你的配置（**该文件已被 .gitignore 排除，不会提交**）：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_code_mother
    username: root
    password: 你的数据库密码
  data:
    redis:
      host: localhost
      port: 6379

langchain4j:
  open-ai:
    chat-model:
      base-url: https://api.deepseek.com
      api-key: 你的 DeepSeek API Key   # ⚠️ 请勿提交真实密钥
      model-name: deepseek-chat
    streaming-chat-model:
      base-url: https://api.deepseek.com
      api-key: 你的 DeepSeek API Key
      model-name: deepseek-chat

aliyun:
  oss:
    enable: true
    endpoint: oss-cn-xxx.aliyuncs.com
    access-key-id: 你的 AccessKey
    access-key-secret: 你的 Secret
    bucket-name: 你的 Bucket
    region: cn-xxx
```

### 第 3 步：启动后端

```bash
# 项目根目录（Windows 下用 mvnw.cmd）
mvn spring-boot:run
```

后端启动于 `http://localhost:8123/api`，接口文档：`http://localhost:8123/api/doc.html`

### 第 4 步：启动前端

```bash
cd ai-code-mother-frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`（Vite 已配置 `/api` 代理到后端 8123 端口，开箱即用）🎉

---

## 📂 项目结构

```
ai-code-mother
├── src/main/java/com/example/aicodemother
│   ├── ai/                 # AI 集成：生成服务、类型路由工厂、工具调用(读写/修改文件)
│   ├── core/               # 核心编排：Facade 流水线、流处理器、解析器、保存器
│   │   ├── parser/         #   HTML / 多文件 / Vue 工程解析器
│   │   ├── saver/          #   产物保存模板
│   │   ├── handler/        #   JSON / 文本流式消息处理
│   │   └── builder/        #   Vue 工程构建器
│   ├── controller/         # REST / SSE 接口层（应用、用户、对话、文件、部署）
│   ├── service/            # 业务服务层（含部署、下载、截图服务）
│   ├── model/              # 实体、枚举、DTO、VO
│   ├── langgraph4j/        # LangGraph4j 工作流示例
│   ├── config/             # 全局配置（CORS、OSS、Redis 记忆、推理模型）
│   ├── aop/                # 注解式鉴权拦截器
│   └── exception/          # 统一异常处理与错误码
├── src/main/resources
│   ├── prompt/             # 系统提示词模板（HTML/多文件/Vue/路由）
│   └── application.yml     # 配置入口（激活 local profile）
├── sql/create_table.sql    # 数据库初始化脚本
└── ai-code-mother-frontend # 前端工程（Vue 3 + TS + Vite）
    └── src
        ├── pages/          # 主页、应用对话、应用编辑、登录注册、后台管理
        ├── components/     # 应用卡片、详情弹窗、页头页脚
        ├── stores/         # Pinia 状态管理
        └── api/            # 接口封装（openapi2ts 自动生成）
```

---

## ⚙️ 配置说明

| 配置文件 | 是否提交 | 用途 |
|---------|---------|------|
| `src/main/resources/application.yml` | ✅ 提交 | Profile 入口 |
| `src/main/resources/application-local.yml` | ❌ 已忽略 | 本地环境：数据库、Redis、AI、OSS 等真实密钥 |
| `ai-code-mother-frontend/.env.development` | ✅ 提交 | 前端开发环境变量 |

> 🔒 **安全提示**：`application-local.yml` 已被 `.gitignore` 排除，请务必把 **API Key / OSS 密钥 / 数据库密码** 等敏感信息放在该文件中，切勿提交到 GitHub。部署服务器时建议通过环境变量注入。

---

## 📚 接口文档

后端内置 Knife4j，启动后访问：

- 在线文档：`http://localhost:8123/api/doc.html`
- OpenAPI JSON：`http://localhost:8123/api/v3/api-docs`

前端可用 `npm run openapi2ts` 根据接口定义自动生成 TypeScript 类型与请求封装。

---

## 🧪 测试

```bash
# 后端单元测试
mvn test

# 前端类型检查
cd ai-code-mother-frontend && npm run type-check
```

仓库已包含 AI 生成、工具调用、LangGraph4j 等核心链路的测试用例，覆盖：

- AI 代码生成服务与流式输出
- 文件工具（读写/修改/删除）的上下文传递
- 工作流编排的有状态/无状态执行
- SSE 流式消息处理

---

## 🤝 贡献指南

欢迎提交 Issue 与 PR！建议流程：

1. Fork 本仓库并创建新分支
2. 提交前运行 `npm run lint` 与 `mvn test` 保证质量
3. 保持提交信息清晰简洁

---

## 📄 License

[MIT](LICENSE) © AI Code Mother Contributors
