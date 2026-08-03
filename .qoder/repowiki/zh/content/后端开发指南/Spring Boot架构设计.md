# Spring Boot架构设计

<cite>
**本文引用的文件**
- [AiCodeMotherApplication.java](file://src/main/java/com/example/aicodemother/AiCodeMotherApplication.java)
- [application.yml](file://src/main/resources/application.yml)
- [application-local.yml](file://src/main/resources/application-local.yml)
- [pom.xml](file://pom.xml)
- [CorsConfig.java](file://src/main/java/com/example/aicodemother/config/CorsConfig.java)
- [JsonConfig.java](file://src/main/java/com/example/aicodemother/config/JsonConfig.java)
- [UserController.java](file://src/main/java/com/example/aicodemother/controller/UserController.java)
- [UserService.java](file://src/main/java/com/example/aicodemother/service/UserService.java)
- [User.java](file://src/main/java/com/example/aicodemother/model/entity/User.java)
- [UserMapper.java](file://src/main/java/com/example/aicodemother/mapper/UserMapper.java)
- [GlobalExceptionHandler.java](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java)
- [AuthInterceptor.java](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java)
- [UserConstant.java](file://src/main/java/com/example/aicodemother/constant/UserConstant.java)
- [ResultUtils.java](file://src/main/java/com/example/aicodemother/common/ResultUtils.java)
</cite>

## 目录
1. [引言](#引言)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 引言
本文件面向开发者与架构师，系统性阐述基于Spring Boot的AI代码生成项目“ai-code-mother”的整体架构设计与实现要点。重点覆盖应用入口类配置与扫描机制、主启动类作用、application.yml配置项解析（含数据库连接、AI服务配置、CORS跨域设置）、Maven依赖管理、项目结构组织与模块化设计原则，并提供配置示例路径、最佳实践与常见问题解决方案，帮助快速理解并扩展该系统的AI代码生成应用模式。

## 项目结构
项目采用标准Spring Boot多模块分层结构，后端主体位于src/main/java与src/main/resources目录下，前端位于ai-code-mother-frontend目录。后端遵循“控制器-服务-持久层-模型-配置-异常-通用工具-切面-常量”分层组织，便于职责分离与可维护性。

```mermaid
graph TB
subgraph "后端"
A["应用入口<br/>AiCodeMotherApplication"]
B["配置<br/>application.yml / application-local.yml"]
C["Web配置<br/>CorsConfig / JsonConfig"]
D["控制器层<br/>UserController"]
E["服务层<br/>UserService"]
F["实体与映射<br/>User / UserMapper"]
G["异常与AOP<br/>GlobalExceptionHandler / AuthInterceptor"]
H["通用工具与常量<br/>ResultUtils / UserConstant"]
end
subgraph "外部依赖"
I["数据库驱动与连接池<br/>MySQL Connector / HikariCP"]
J["ORM框架<br/>MyBatis-Flex"]
K["AI服务集成<br/>LangChain4j OpenAI"]
L["测试与文档<br/>JUnit / Knife4j / OpenAPI"]
end
A --> B
A --> C
D --> E
E --> F
G --> D
H --> D
B --> I
B --> J
B --> K
B --> L
```

图表来源
- [AiCodeMotherApplication.java:1-16](file://src/main/java/com/example/aicodemother/AiCodeMotherApplication.java#L1-L16)
- [application.yml:1-4](file://src/main/resources/application.yml#L1-L4)
- [application-local.yml:1-49](file://src/main/resources/application-local.yml#L1-L49)
- [CorsConfig.java:1-26](file://src/main/java/com/example/aicodemother/config/CorsConfig.java#L1-L26)
- [JsonConfig.java:1-31](file://src/main/java/com/example/aicodemother/config/JsonConfig.java#L1-L31)
- [UserController.java:1-180](file://src/main/java/com/example/aicodemother/controller/UserController.java#L1-L180)
- [UserService.java:1-94](file://src/main/java/com/example/aicodemother/service/UserService.java#L1-L94)
- [User.java:1-102](file://src/main/java/com/example/aicodemother/model/entity/User.java#L1-L102)
- [UserMapper.java:1-15](file://src/main/java/com/example/aicodemother/mapper/UserMapper.java#L1-L15)
- [GlobalExceptionHandler.java:1-28](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L1-L28)
- [AuthInterceptor.java:1-61](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L1-L61)
- [UserConstant.java:1-29](file://src/main/java/com/example/aicodemother/constant/UserConstant.java#L1-L29)
- [ResultUtils.java:1-52](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L1-L52)

章节来源
- [AiCodeMotherApplication.java:1-16](file://src/main/java/com/example/aicodemother/AiCodeMotherApplication.java#L1-L16)
- [application.yml:1-4](file://src/main/resources/application.yml#L1-L4)
- [application-local.yml:1-49](file://src/main/resources/application-local.yml#L1-L49)

## 核心组件
- 应用入口与扫描
  - 主启动类使用Spring Boot注解启用自动装配与组件扫描，并通过注解开启MyBatis Mapper扫描，确保业务层按约定位置加载。
  - 参考路径：[AiCodeMotherApplication.java:7-8](file://src/main/java/com/example/aicodemother/AiCodeMotherApplication.java#L7-L8)

- 配置体系
  - application.yml作为环境激活入口，指定活动profile为local；具体属性在application-local.yml中定义，包含数据源、服务器端口与上下文路径、OpenAPI扫描包、Knife4j开关与语言、LangChain4j OpenAI相关配置等。
  - 参考路径：[application.yml:1-4](file://src/main/resources/application.yml#L1-L4)、[application-local.yml:1-49](file://src/main/resources/application-local.yml#L1-L49)

- Web与序列化配置
  - 全局CORS配置允许任意来源、凭证、方法与头部，满足前后端联调需求。
  - JSON序列化配置对Long类型进行字符串序列化，避免精度丢失。
  - 参考路径：[CorsConfig.java:13-22](file://src/main/java/com/example/aicodemother/config/CorsConfig.java#L13-L22)、[JsonConfig.java:20-27](file://src/main/java/com/example/aicodemother/config/JsonConfig.java#L20-L27)

- 控制器与服务
  - 控制器层提供用户注册、登录、登出、查询与分页等REST接口，统一返回封装。
  - 服务层定义用户领域操作契约，结合MyBatis-Flex进行数据访问。
  - 参考路径：[UserController.java:47-76](file://src/main/java/com/example/aicodemother/controller/UserController.java#L47-L76)、[UserService.java:19-94](file://src/main/java/com/example/aicodemother/service/UserService.java#L19-L94)

- 持久层与实体
  - 实体类映射数据库表，采用雪花ID生成策略与逻辑删除字段；Mapper接口继承Flex基础能力。
  - 参考路径：[User.java:29-99](file://src/main/java/com/example/aicodemother/model/entity/User.java#L29-L99)、[UserMapper.java:12-14](file://src/main/java/com/example/aicodemother/mapper/UserMapper.java#L12-L14)

- 异常与AOP
  - 全局异常处理器集中捕获业务异常与运行时异常，统一响应格式。
  - 权限拦截器基于注解实现用户角色校验，支持管理员权限控制。
  - 参考路径：[GlobalExceptionHandler.java:15-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L15-L25)、[AuthInterceptor.java:33-56](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L33-L56)

- 通用工具与常量
  - 统一响应工具类与用户角色常量，规范返回结构与权限标识。
  - 参考路径：[ResultUtils.java:16-49](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16-L49)、[UserConstant.java:12-24](file://src/main/java/com/example/aicodemother/constant/UserConstant.java#L12-L24)

章节来源
- [AiCodeMotherApplication.java:7-13](file://src/main/java/com/example/aicodemother/AiCodeMotherApplication.java#L7-L13)
- [CorsConfig.java:10-23](file://src/main/java/com/example/aicodemother/config/CorsConfig.java#L10-L23)
- [JsonConfig.java:14-28](file://src/main/java/com/example/aicodemother/config/JsonConfig.java#L14-L28)
- [UserController.java:34-176](file://src/main/java/com/example/aicodemother/controller/UserController.java#L34-L176)
- [UserService.java:19-94](file://src/main/java/com/example/aicodemother/service/UserService.java#L19-L94)
- [User.java:29-99](file://src/main/java/com/example/aicodemother/model/entity/User.java#L29-L99)
- [UserMapper.java:12-14](file://src/main/java/com/example/aicodemother/mapper/UserMapper.java#L12-L14)
- [GlobalExceptionHandler.java:11-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L11-L25)
- [AuthInterceptor.java:20-57](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L20-L57)
- [ResultUtils.java:7-49](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L7-L49)
- [UserConstant.java:7-24](file://src/main/java/com/example/aicodemother/constant/UserConstant.java#L7-L24)

## 架构总览
系统采用经典的三层架构与分层治理，结合Spring Boot自动装配与约定优于配置思想，形成清晰的职责边界与扩展点。

```mermaid
graph TB
Client["客户端/前端"] --> API["Web层<br/>Spring MVC"]
API --> Ctrl["控制器<br/>UserController"]
Ctrl --> Svc["服务层<br/>UserService"]
Svc --> Mapper["持久层<br/>UserMapper"]
Mapper --> DB["数据库<br/>MySQL"]
API --> Conf["配置<br/>CORS/JSON/LangChain4j"]
API --> AOP["AOP<br/>AuthInterceptor"]
API --> Ex["异常处理<br/>GlobalExceptionHandler"]
```

图表来源
- [UserController.java:34-176](file://src/main/java/com/example/aicodemother/controller/UserController.java#L34-L176)
- [UserService.java:19-94](file://src/main/java/com/example/aicodemother/service/UserService.java#L19-L94)
- [UserMapper.java:12-14](file://src/main/java/com/example/aicodemother/mapper/UserMapper.java#L12-L14)
- [CorsConfig.java:10-23](file://src/main/java/com/example/aicodemother/config/CorsConfig.java#L10-L23)
- [JsonConfig.java:14-28](file://src/main/java/com/example/aicodemother/config/JsonConfig.java#L14-L28)
- [AuthInterceptor.java:20-57](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L20-L57)
- [GlobalExceptionHandler.java:11-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L11-L25)

## 详细组件分析

### 应用入口与扫描机制
- 启动类作用
  - 使用Spring Boot注解启用自动装配与组件扫描，默认扫描启动类同级及子包下的组件。
  - 通过Mapper扫描注解指定Mapper接口所在的基础包，确保SQL映射与动态代理生效。
- 扫描范围
  - 建议保持启动类位于根包，保证能扫描到所有子包组件，避免遗漏。
- 参考路径
  - [AiCodeMotherApplication.java:7-8](file://src/main/java/com/example/aicodemother/AiCodeMotherApplication.java#L7-L8)

```mermaid
classDiagram
class AiCodeMotherApplication {
+main(args)
}
note for AiCodeMotherApplication "启用Spring Boot自动装配<br/>扫描Mapper接口包"
```

图表来源
- [AiCodeMotherApplication.java:7-13](file://src/main/java/com/example/aicodemother/AiCodeMotherApplication.java#L7-L13)

章节来源
- [AiCodeMotherApplication.java:7-13](file://src/main/java/com/example/aicodemother/AiCodeMotherApplication.java#L7-L13)

### 配置文件详解（application.yml与application-local.yml）
- 环境激活
  - application.yml中通过profiles.active指向local，实际配置集中在application-local.yml。
  - 参考路径：[application.yml:2-3](file://src/main/resources/application.yml#L2-L3)
- 服务器与上下文路径
  - server.port与server.servlet.context-path定义服务监听端口与API前缀。
  - 参考路径：[application-local.yml:10-13](file://src/main/resources/application-local.yml#L10-L13)
- 数据源与连接池
  - datasource.driver-class-name、url、username、password配置MySQL连接；HikariCP作为默认连接池。
  - 参考路径：[application-local.yml:5-9](file://src/main/resources/application-local.yml#L5-L9)
- 文档与接口扫描
  - springdoc.group-configs与knife4j.enable/language控制OpenAPI/Knife4j展示。
  - 参考路径：[application-local.yml:16-25](file://src/main/resources/application-local.yml#L16-L25)
- AI服务配置（LangChain4j OpenAI）
  - langchain4j.open-ai.chat-model与streaming-chat-model配置大模型服务地址、鉴权、模型名、日志开关、最大token、响应格式与重试次数。
  - 参考路径：[application-local.yml:26-46](file://src/main/resources/application-local.yml#L26-L46)

```mermaid
flowchart TD
Start(["读取配置"]) --> Env["激活 profile: local"]
Env --> Server["加载 server.port/context-path"]
Env --> DS["加载 datasource 连接信息"]
Env --> Doc["加载 springdoc/knife4j 文档配置"]
Env --> AI["加载 langchain4j.open-ai.* 配置"]
Server --> Ready(["服务就绪"])
DS --> Ready
Doc --> Ready
AI --> Ready
```

图表来源
- [application.yml:2-3](file://src/main/resources/application.yml#L2-L3)
- [application-local.yml:5-46](file://src/main/resources/application-local.yml#L5-L46)

章节来源
- [application.yml:1-4](file://src/main/resources/application.yml#L1-L4)
- [application-local.yml:1-49](file://src/main/resources/application-local.yml#L1-L49)

### CORS跨域与JSON序列化配置
- CORS全局放行
  - 允许任意来源、凭证、方法与头部，满足开发期前后端联调场景。
  - 参考路径：[CorsConfig.java:13-22](file://src/main/java/com/example/aicodemother/config/CorsConfig.java#L13-L22)
- JSON序列化优化
  - 对Long与long基本类型进行字符串序列化，避免前端接收超长整型精度丢失。
  - 参考路径：[JsonConfig.java:20-27](file://src/main/java/com/example/aicodemother/config/JsonConfig.java#L20-L27)

```mermaid
flowchart TD
Req["HTTP 请求"] --> CORS["CORS 放行规则匹配"]
CORS --> Allowed{"允许访问？"}
Allowed --> |是| JSON["Jackson 序列化 Long 为字符串"]
Allowed --> |否| Block["拒绝请求"]
JSON --> Resp["返回响应"]
```

图表来源
- [CorsConfig.java:13-22](file://src/main/java/com/example/aicodemother/config/CorsConfig.java#L13-L22)
- [JsonConfig.java:20-27](file://src/main/java/com/example/aicodemother/config/JsonConfig.java#L20-L27)

章节来源
- [CorsConfig.java:10-23](file://src/main/java/com/example/aicodemother/config/CorsConfig.java#L10-L23)
- [JsonConfig.java:14-28](file://src/main/java/com/example/aicodemother/config/JsonConfig.java#L14-L28)

### 控制器与服务交互流程
- 登录流程示意
  - 客户端提交登录请求，控制器调用服务层完成认证与脱敏，最终统一返回封装。
- 参考路径
  - [UserController.java:63-69](file://src/main/java/com/example/aicodemother/controller/UserController.java#L63-L69)
  - [UserService.java:53](file://src/main/java/com/example/aicodemother/service/UserService.java#L53)

```mermaid
sequenceDiagram
participant C as "客户端"
participant CTRL as "UserController"
participant SVC as "UserService"
participant RESP as "ResultUtils"
C->>CTRL : POST "/user/login"
CTRL->>SVC : userLogin(account,password,request)
SVC-->>CTRL : LoginUserVO
CTRL->>RESP : success(data)
RESP-->>CTRL : BaseResponse
CTRL-->>C : 返回统一封装响应
```

图表来源
- [UserController.java:63-69](file://src/main/java/com/example/aicodemother/controller/UserController.java#L63-L69)
- [UserService.java:53](file://src/main/java/com/example/aicodemother/service/UserService.java#L53)
- [ResultUtils.java:16](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16)

章节来源
- [UserController.java:63-69](file://src/main/java/com/example/aicodemother/controller/UserController.java#L63-L69)
- [UserService.java:53](file://src/main/java/com/example/aicodemother/service/UserService.java#L53)
- [ResultUtils.java:16](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16)

### 权限拦截与异常处理
- 权限拦截
  - 基于注解的环绕通知，从请求上下文中获取当前登录用户，校验所需角色，未达权限直接抛出业务异常。
  - 参考路径：[AuthInterceptor.java:33-56](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L33-L56)
- 全局异常
  - 统一捕获业务异常与运行时异常，记录日志并返回标准化错误响应。
  - 参考路径：[GlobalExceptionHandler.java:15-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L15-L25)

```mermaid
flowchart TD
Enter["进入受保护接口"] --> GetCtx["获取请求上下文与登录用户"]
GetCtx --> NeedRole{"是否需要角色？"}
NeedRole --> |否| Proceed["放行执行"]
NeedRole --> |是| CheckRole["校验用户角色"]
CheckRole --> Pass{"角色满足？"}
Pass --> |是| Proceed
Pass --> |否| Throw["抛出无权限异常"]
```

图表来源
- [AuthInterceptor.java:33-56](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L33-L56)
- [GlobalExceptionHandler.java:15-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L15-L25)

章节来源
- [AuthInterceptor.java:20-57](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L20-L57)
- [GlobalExceptionHandler.java:11-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L11-L25)

### 数据模型与持久层
- 实体映射
  - 用户实体采用注解映射数据库表字段，雪花ID生成与逻辑删除字段设计合理。
  - 参考路径：[User.java:29-99](file://src/main/java/com/example/aicodemother/model/entity/User.java#L29-L99)
- Mapper接口
  - 继承Flex基础Mapper，提供通用CRUD能力。
  - 参考路径：[UserMapper.java:12-14](file://src/main/java/com/example/aicodemother/mapper/UserMapper.java#L12-L14)

```mermaid
erDiagram
USER {
bigint id PK
varchar userAccount
varchar userPassword
varchar userName
varchar userAvatar
varchar userProfile
varchar userRole
datetime editTime
datetime createTime
datetime updateTime
int isDelete
}
```

图表来源
- [User.java:29-99](file://src/main/java/com/example/aicodemother/model/entity/User.java#L29-L99)

章节来源
- [User.java:29-99](file://src/main/java/com/example/aicodemother/model/entity/User.java#L29-L99)
- [UserMapper.java:12-14](file://src/main/java/com/example/aicodemother/mapper/UserMapper.java#L12-L14)

## 依赖分析
- Maven坐标与版本
  - 父POM采用Spring Boot Starter Parent，Java版本21。
  - 参考路径：[pom.xml:5-10](file://pom.xml#L5-L10)、[pom.xml:29](file://pom.xml#L29)
- 核心依赖
  - Web起步依赖、MySQL驱动、MyBatis-Flex起步与代码生成、LangChain4j OpenAI起步、Reactor响应式、HikariCP连接池、AOP、Hutool工具集、Knife4j OpenAPI、测试起步。
  - 参考路径：[pom.xml:32-98](file://pom.xml#L32-L98)
- 插件与编译
  - Spring Boot Maven插件排除Lombok；编译插件配置注解处理器路径，确保Lombok与测试编译均可用。
  - 参考路径：[pom.xml:100-151](file://pom.xml#L100-L151)

```mermaid
graph LR
POM["Maven POM"] --> SB["Spring Boot Starter Web"]
POM --> MYSQL["MySQL Connector J"]
POM --> FLEX["MyBatis-Flex Starter/Codegen"]
POM --> LC4J["LangChain4j OpenAI Starter"]
POM --> REACTOR["LangChain4j Reactor"]
POM --> HIKARI["HikariCP"]
POM --> AOP["Spring AOP"]
POM --> HUTOOL["Hutool All"]
POM --> TEST["Spring Boot Test"]
POM --> K4J["Knife4j OpenAPI"]
```

图表来源
- [pom.xml:32-98](file://pom.xml#L32-L98)

章节来源
- [pom.xml:5-10](file://pom.xml#L5-L10)
- [pom.xml:29](file://pom.xml#L29)
- [pom.xml:32-98](file://pom.xml#L32-L98)
- [pom.xml:100-151](file://pom.xml#L100-L151)

## 性能考虑
- 连接池与数据库
  - 使用HikariCP作为默认连接池，具备高性能与低延迟特性；建议结合业务QPS与慢查询监控调整连接数与超时参数。
- 序列化优化
  - Long类型字符串序列化避免精度问题，同时可能略微增加体积，需结合网络带宽与前端解析能力评估。
- AI服务调用
  - LangChain4j支持流式模型，建议在高并发场景下限制并发与引入熔断降级策略，避免上游服务抖动影响整体稳定性。
- 缓存与热点
  - 对高频读取的用户信息可引入Redis缓存，减少数据库压力；注意缓存一致性与失效策略。

## 故障排查指南
- 启动失败或端口占用
  - 检查server.port是否被占用；确认application-local.yml中端口与context-path配置正确。
  - 参考路径：[application-local.yml:10-13](file://src/main/resources/application-local.yml#L10-L13)
- 数据库连接异常
  - 核对datasource.url、username、password与driver-class-name；确认MySQL服务可达且库存在。
  - 参考路径：[application-local.yml:5-9](file://src/main/resources/application-local.yml#L5-L9)
- AI服务不可用
  - 检查langchain4j.open-ai.chat-model.base-url与api-key；确认网络可达与配额充足。
  - 参考路径：[application-local.yml:26-46](file://src/main/resources/application-local.yml#L26-L46)
- 权限不足
  - 确认登录态有效与用户角色；检查AuthInterceptor拦截逻辑与注解使用。
  - 参考路径：[AuthInterceptor.java:33-56](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L33-L56)
- 统一异常未生效
  - 确认@RestControllerAdvice与异常处理器注册；查看日志定位具体异常栈。
  - 参考路径：[GlobalExceptionHandler.java:11-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L11-L25)

章节来源
- [application-local.yml:5-46](file://src/main/resources/application-local.yml#L5-L46)
- [AuthInterceptor.java:33-56](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L33-L56)
- [GlobalExceptionHandler.java:11-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L11-L25)

## 结论
本项目以Spring Boot为核心，结合MyBatis-Flex与LangChain4j构建了可扩展的AI代码生成后端骨架。通过明确的分层设计、统一的响应封装、全局CORS与JSON配置、权限拦截与异常处理，形成了稳定可靠的工程化基座。建议在生产环境中进一步完善安全加固、限流熔断、缓存策略与可观测性建设，持续提升系统稳定性与可维护性。

## 附录
- 最佳实践清单
  - 将敏感配置放入环境变量或配置中心，避免硬编码在YAML中。
  - 为每个模块建立独立的Mapper与Service接口，保持职责单一。
  - 使用Knife4j/OpenAPI自动生成接口文档，配合单元测试保障质量。
  - 在AI服务调用处增加超时与重试策略，必要时引入异步与消息队列削峰。
- 常见问题速查
  - “找不到Mapper”：确认启动类扫描包与Mapper接口包一致。
  - “CORS跨域失败”：核对allowedOriginPatterns与allowCredentials组合。
  - “Long精度丢失”：确认已启用JSON字符串序列化配置。
  - “权限注解无效”：确保AOP与@EnableAspectJAutoProxy已启用。