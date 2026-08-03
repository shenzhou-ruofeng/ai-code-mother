本项目采用前后端分离的架构，针对 Java (Spring Boot) 和 Vue 3 (TypeScript) 技术栈分别实施了标准化的依赖管理方案。

### 1. 后端依赖管理 (Maven)
- **构建工具**：使用 Maven Wrapper (`mvnw`) 确保开发环境构建工具版本的一致性（当前配置为 Apache Maven 3.9.16）。
- **核心框架**：基于 `spring-boot-starter-parent` (v3.5.14) 进行版本继承，统一管理 Spring 生态组件的版本。
- **关键依赖**：
  - **AI 集成**：引入 `langchain4j` (v1.1.0) 及其 OpenAI starter 实现与大模型的交互。
  - **持久层**：使用 `mybatis-flex-spring-boot3-starter` (v1.11.7) 作为 ORM 框架，并配合 `mysql-connector-j` 连接数据库。
  - **工具库**：集成 `hutool-all` (v5.8.38) 提供通用工具类，以及 `lombok` (v1.18.36) 简化代码编写。
  - **文档**：通过 `knife4j-openapi3-jakarta-spring-boot-starter` (v4.4.0) 生成 API 接口文档。
- **版本策略**：大部分依赖未显式声明版本号，由 Spring Boot Parent 托管；第三方库（如 MyBatis-Flex, LangChain4j）则显式指定了具体版本以确保稳定性。

### 2. 前端依赖管理 (npm/pnpm)
- **包管理器**：使用 npm 进行依赖管理，通过 `package-lock.json` (lockfileVersion 3) 锁定依赖树，确保跨环境安装的确定性。
- **核心框架**：基于 Vue 3.5+、Vue Router 4.5+ 和 Pinia 3.0+ 构建响应式单页应用。
- **UI 与工具**：
  - **UI 组件库**：选用 `ant-design-vue` (v4.2.6) 作为基础 UI 解决方案。
  - **HTTP 客户端**：使用 `axios` (v1.17.0) 处理网络请求。
  - **代码高亮**：集成 `highlight.js` 用于展示 AI 生成的代码片段。
- **工程化依赖**：
  - **构建工具**：采用 Vite 7.0+ 提供极速的开发体验。
  - **类型检查**：通过 `vue-tsc` 和 `typescript` (~5.8.0) 确保代码类型安全。
  - **代码规范**：集成 ESLint 9.x 和 Prettier 3.5.3 维持代码风格统一。

### 3. 自动化依赖同步 (OpenAPI)
- **前后端契约**：前端通过 `@umijs/openapi` 工具链实现与后端的自动化对接。
- **配置逻辑**：在 `openapi2ts.config.ts` 中定义 schema 路径（指向后端 Knife4j 接口），并配置自定义钩子（如将 `int64` 映射为 `string`），自动从后端 Swagger/OpenAPI 文档生成前端的 API 调用函数和 TypeScript 类型定义，减少了手动维护接口类型的成本。