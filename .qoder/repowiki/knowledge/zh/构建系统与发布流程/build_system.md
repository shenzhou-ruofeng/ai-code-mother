该项目采用前后端分离的构建体系，分别使用 Maven 和 Vite 进行后端与前端的管理。

### 1. 后端构建 (Spring Boot + Maven)
- **核心工具**：使用 Apache Maven 作为依赖管理和构建工具，基于 `spring-boot-starter-parent` (v3.5.14)。
- **环境要求**：Java 21 (`java.version=21`)。
- **构建插件**：
  - `spring-boot-maven-plugin`：用于打包可执行的 JAR 文件，并配置了 Lombok 排除项。
  - `maven-compiler-plugin`：专门配置了注解处理器路径（Annotation Processor Paths），确保 Lombok 在编译期能正确生成代码。
- **依赖管理**：集成了 MyBatis-Flex、LangChain4j（AI 集成）、Hutool 等核心库。
- **Wrapper 支持**：项目根目录包含 `.mvn/wrapper` 及 `mvnw` 脚本，指定使用 Maven 3.9.16，确保开发环境一致性。

### 2. 前端构建 (Vue 3 + Vite)
- **核心工具**：使用 Vite (v7.0.0) 作为构建工具，配合 Vue 3 和 TypeScript。
- **脚本命令**：
  - `npm run dev`：启动开发服务器。
  - `npm run build`：执行类型检查 (`vue-tsc`) 并进行生产环境打包 (`vite build`)。
  - `npm run openapi2ts`：通过 `@umijs/openapi` 根据后端接口自动生成前端 TypeScript 类型定义和请求代码。
- **代码规范**：集成了 ESLint 和 Prettier，通过 `npm run lint` 和 `npm run format` 维持代码风格统一。

### 3. 架构与约定
- **自动化集成**：前端通过 `openapi2ts` 实现了与后端 API 定义的同步，减少了手动维护接口类型的成本。
- **静态资源处理**：后端通过 `StaticResourceController` 处理生成的代码文件，前端构建产物通常部署在 Nginx 或类似静态服务器上，并通过 CORS 与后端交互。

### 4. 开发者注意事项
- **版本对齐**：后端开发需确保本地 JDK 版本为 21，并使用项目自带的 `mvnw` 以避免 Maven 版本冲突。
- **接口同步**：修改后端 Controller 后，建议在前端运行 `npm run openapi2ts` 更新接口定义。
- **缺乏 CI/CD 配置**：当前仓库根目录未发现 Dockerfile 或 CI 配置文件（如 GitHub Actions/GitLab CI），部署可能依赖手动脚本或外部平台配置。