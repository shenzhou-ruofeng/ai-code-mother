# API接口文档

<cite>
**本文档引用的文件**
- [AppController.java](file://src/main/java/com/example/aicodemother/controller/AppController.java)
- [UserController.java](file://src/main/java/com/example/aicodemother/controller/UserController.java)
- [HealthController.java](file://src/main/java/com/example/aicodemother/controller/HealthController.java)
- [StaticResourceController.java](file://src/main/java/com/example/aicodemother/controller/StaticResourceController.java)
- [appController.ts](file://ai-code-mother-frontend/src/api/appController.ts)
- [userController.ts](file://ai-code-mother-frontend/src/api/userController.ts)
- [healthController.ts](file://ai-code-mother-frontend/src/api/healthController.ts)
- [staticResourceController.ts](file://ai-code-mother-frontend/src/api/staticResourceController.ts)
- [BaseResponse.java](file://src/main/java/com/example/aicodemother/common/BaseResponse.java)
- [ErrorCode.java](file://src/main/java/com/example/aicodemother/exception/ErrorCode.java)
- [UserConstant.java](file://src/main/java/com/example/aicodemother/constant/UserConstant.java)
- [AppAddRequest.java](file://src/main/java/com/example/aicodemother/model/dto/app/AppAddRequest.java)
- [AppDeployRequest.java](file://src/main/java/com/example/aicodemother/model/dto/app/AppDeployRequest.java)
- [UserLoginRequest.java](file://src/main/java/com/example/aicodemother/model/dto/user/UserLoginRequest.java)
- [application.yml](file://src/main/resources/application.yml)
- [SSE流式输出脚本命令（cURL版）.txt](file://SSE流式输出脚本命令（cURL版）.txt)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排除指南](#故障排除指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件为"AI代码生成平台"的完整API接口文档，覆盖应用管理API、用户管理API与健康检查API，并重点说明SSE流式接口与部署相关接口的使用方式。文档提供每个接口的HTTP方法、URL模式、请求参数、响应格式、错误码说明以及调用示例，帮助前端开发与第三方集成快速对接。

## 项目结构
后端采用Spring Boot REST风格设计，按功能模块划分控制器；前端通过统一请求封装调用后端接口。静态资源通过独立控制器提供预览能力。

```mermaid
graph TB
FE["前端应用<br/>ai-code-mother-frontend"] --> API["后端API控制器"]
API --> AC["AppController<br/>应用管理"]
API --> UC["UserController<br/>用户管理"]
API --> HC["HealthController<br/>健康检查"]
API --> SRC["StaticResourceController<br/>静态资源"]
AC --> SVC["业务服务层"]
UC --> SVC
SRC --> FS["本地文件系统"]
```

**图表来源**
- [AppController.java:43-351](file://src/main/java/com/example/aicodemother/controller/AppController.java#L43-L351)
- [UserController.java:34-179](file://src/main/java/com/example/aicodemother/controller/UserController.java#L34-L179)
- [HealthController.java:9-17](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L9-L17)
- [StaticResourceController.java:22-79](file://src/main/java/com/example/aicodemother/controller/StaticResourceController.java#L22-L79)

**章节来源**
- [AppController.java:43-351](file://src/main/java/com/example/aicodemother/controller/AppController.java#L43-L351)
- [UserController.java:34-179](file://src/main/java/com/example/aicodemother/controller/UserController.java#L34-L179)
- [HealthController.java:9-17](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L9-L17)
- [StaticResourceController.java:22-79](file://src/main/java/com/example/aicodemother/controller/StaticResourceController.java#L22-L79)

## 核心组件
- 统一响应体：所有接口返回统一结构，包含状态码、数据与消息。
- 错误码体系：定义标准错误码与含义，便于前端统一处理。
- 权限控制：基于注解的角色校验，区分普通用户与管理员操作。
- SSE流式输出：代码生成过程以Server-Sent Events实时推送增量内容。

**章节来源**
- [BaseResponse.java:9-31](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L9-L31)
- [ErrorCode.java:6-32](file://src/main/java/com/example/aicodemother/exception/ErrorCode.java#L6-L32)
- [UserConstant.java:7-27](file://src/main/java/com/example/aicodemother/constant/UserConstant.java#L7-L27)

## 架构总览
后端控制器负责路由与鉴权，业务服务层执行具体逻辑，静态资源控制器直接读取本地文件系统提供预览。前端通过API封装函数发起请求。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant FE as "前端API封装"
participant AC as "AppController"
participant UC as "UserController"
participant HC as "HealthController"
participant SRC as "StaticResourceController"
Client->>FE : 发起API调用
FE->>AC : 应用相关请求
FE->>UC : 用户相关请求
FE->>HC : 健康检查
FE->>SRC : 静态资源预览
AC-->>FE : 统一响应
UC-->>FE : 统一响应
HC-->>FE : 统一响应
SRC-->>FE : 文件/重定向
```

**图表来源**
- [appController.ts:1-169](file://ai-code-mother-frontend/src/api/appController.ts#L1-L169)
- [userController.ts:1-125](file://ai-code-mother-frontend/src/api/userController.ts#L1-L125)
- [healthController.ts:1-12](file://ai-code-mother-frontend/src/api/healthController.ts#L1-L12)
- [staticResourceController.ts:1-18](file://ai-code-mother-frontend/src/api/staticResourceController.ts#L1-L18)
- [AppController.java:43-351](file://src/main/java/com/example/aicodemother/controller/AppController.java#L43-L351)
- [UserController.java:34-179](file://src/main/java/com/example/aicodemother/controller/UserController.java#L34-L179)
- [HealthController.java:9-17](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L9-L17)
- [StaticResourceController.java:22-79](file://src/main/java/com/example/aicodemother/controller/StaticResourceController.java#L22-L79)

## 详细组件分析

### 应用管理API
- 基础路径：/app
- 认证要求：除公开列表外，多数接口需登录；管理员接口需管理员角色
- 统一响应：BaseResponse<T>，code/message/data

#### 1) 代码生成（SSE流式）
- 方法与路径：GET /app/chat/gen/code
- 认证：需要登录
- 请求参数（查询参数）：
  - appId: Long，应用ID（必填）
  - userMessage: String，用户输入的消息（必填）
- 响应：text/event-stream，逐块推送JSON字符串，事件类型包含数据与结束事件
- 特殊说明：
  - 使用SSE流式推送，前端需以事件流方式接收
  - 流结束时会发送事件名为"done"的结束信号
- 示例（cURL）：
  - 登录后使用SSE监听，参考脚本命令文件中的示例

#### 2) 应用部署
- 方法与路径：POST /app/deploy
- 认证：需要登录
- 请求体：AppDeployRequest（包含appId）
- 响应：BaseResponse<String>，返回部署URL

#### 3) 创建应用
- 方法与路径：POST /app/add
- 认证：需要登录
- 请求体：AppAddRequest（initPrompt必填）
- 响应：BaseResponse<Long>，返回新应用ID

#### 4) 更新应用（仅限应用创建者）
- 方法与路径：POST /app/update
- 认证：需要登录
- 请求体：AppUpdateRequest（包含id与appName）
- 响应：BaseResponse<Boolean>

#### 5) 删除应用（应用创建者或管理员）
- 方法与路径：POST /app/delete
- 认证：需要登录
- 请求体：DeleteRequest（id）
- 响应：BaseResponse<Boolean>

#### 6) 获取应用详情（封装类含用户信息）
- 方法与路径：GET /app/get/vo?id={id}
- 认证：需要登录
- 响应：BaseResponse<AppVO>

#### 7) 分页获取我的应用列表
- 方法与路径：POST /app/my/list/page/vo
- 认证：需要登录
- 请求体：AppQueryRequest（pageNum/pageSize等）
- 响应：BaseResponse<Page<AppVO>>
- 限制：每页最多20条

#### 8) 分页获取精选应用列表
- 方法与路径：POST /app/good/list/page/vo
- 认证：无需登录
- 请求体：AppQueryRequest
- 响应：BaseResponse<Page<AppVO>>
- 限制：每页最多20条

#### 9) 管理员操作（以下接口均需管理员角色）

##### 管理员删除应用
- 方法与路径：POST /app/admin/delete
- 请求体：DeleteRequest（id）
- 响应：BaseResponse<Boolean>

##### 管理员更新应用
- 方法与路径：POST /app/admin/update
- 请求体：AppAdminUpdateRequest（包含id等字段）
- 响应：BaseResponse<Boolean>

##### 管理员分页获取应用列表
- 方法与路径：POST /app/admin/list/page/vo
- 请求体：AppQueryRequest
- 响应：BaseResponse<Page<AppVO>>

##### 管理员获取应用详情
- 方法与路径：GET /app/admin/get/vo?id={id}
- 响应：BaseResponse<AppVO>

**接口调用示例（前端封装）**
- 参考前端API封装文件中对应函数的实现与注释，如添加应用、部署应用、SSE监听等。

**章节来源**
- [AppController.java:54-351](file://src/main/java/com/example/aicodemother/controller/AppController.java#L54-L351)
- [appController.ts:5-169](file://ai-code-mother-frontend/src/api/appController.ts#L5-L169)
- [AppAddRequest.java:10-34](file://src/main/java/com/example/aicodemother/model/dto/app/AppAddRequest.java#L10-L34)

### 用户管理API
- 基础路径：/user
- 认证要求：除公开查询外，多数接口需登录；部分接口需管理员角色

#### 1) 用户注册
- 方法与路径：POST /user/register
- 请求体：UserRegisterRequest（账号、密码、确认密码）
- 响应：BaseResponse<Long>，返回用户ID

#### 2) 用户登录
- 方法与路径：POST /user/login
- 请求体：UserLoginRequest（账号、密码）
- 响应：BaseResponse<LoginUserVO>，返回脱敏后的登录用户信息

#### 3) 获取当前登录用户
- 方法与路径：GET /user/get/login
- 响应：BaseResponse<LoginUserVO>

#### 4) 用户注销
- 方法与路径：POST /user/logout
- 响应：BaseResponse<Boolean>

#### 5) 管理员创建用户
- 方法与路径：POST /user/add
- 认证：管理员
- 请求体：UserAddRequest
- 响应：BaseResponse<Long>

#### 6) 管理员根据ID获取用户
- 方法与路径：GET /user/get?id={id}
- 认证：管理员
- 响应：BaseResponse<User>

#### 7) 获取用户封装类（脱敏）
- 方法与路径：GET /user/get/vo?id={id}
- 响应：BaseResponse<UserVO>

#### 8) 管理员删除用户
- 方法与路径：POST /user/delete
- 认证：管理员
- 请求体：DeleteRequest（id）
- 响应：BaseResponse<Boolean>

#### 9) 管理员更新用户
- 方法与路径：POST /user/update
- 认证：管理员
- 请求体：UserUpdateRequest（包含id）
- 响应：BaseResponse<Boolean>

#### 10) 管理员分页获取用户封装列表
- 方法与路径：POST /user/list/page/vo
- 认证：管理员
- 请求体：UserQueryRequest
- 响应：BaseResponse<Page<UserVO>>

**接口调用示例（前端封装）**
- 参考前端API封装文件中对应函数的实现与注释，如登录、注册、获取当前用户等。

**章节来源**
- [UserController.java:47-179](file://src/main/java/com/example/aicodemother/controller/UserController.java#L47-L179)
- [userController.ts:5-125](file://ai-code-mother-frontend/src/api/userController.ts#L5-L125)
- [UserLoginRequest.java:13-26](file://src/main/java/com/example/aicodemother/model/dto/user/UserLoginRequest.java#L13-L26)

### 健康检查API
- 基础路径：/health
- 方法与路径：GET /health/
- 认证：无需登录
- 响应：BaseResponse<String>，返回"OK"

**接口调用示例（前端封装）**
- 参考前端API封装文件中的健康检查函数。

**章节来源**
- [HealthController.java:12-16](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L12-L16)
- [healthController.ts:5-11](file://ai-code-mother-frontend/src/api/healthController.ts#L5-L11)

### 静态资源API（部署产物预览）
- 基础路径：/static
- 方法与路径：GET /static/{deployKey}/**（支持路径匹配）
- 认证：无需登录
- 功能：根据部署Key返回本地生成的静态文件，支持目录重定向与默认首页
- 响应：文件内容或301重定向
- 注意：该接口直接读取本地文件系统，需确保部署产物已生成且路径正确

**章节来源**
- [StaticResourceController.java:33-79](file://src/main/java/com/example/aicodemother/controller/StaticResourceController.java#L33-L79)
- [staticResourceController.ts:5-17](file://ai-code-mother-frontend/src/api/staticResourceController.ts#L5-L17)

## 依赖关系分析
- 控制器依赖服务层完成业务逻辑
- 统一响应与错误码贯穿所有接口
- 权限注解在控制器层面进行角色校验
- SSE接口依赖Spring WebFlux的Flux与ServerSentEvent

```mermaid
classDiagram
class AppController {
+chatToGenCode(appId,userMessage,request)
+deployApp(requestBody,request)
+addApp(requestBody,request)
+updateApp(requestBody,request)
+deleteApp(requestBody,request)
+getAppVOById(id)
+listMyAppVOByPage(requestBody,request)
+listGoodAppVOByPage(requestBody)
+deleteAppByAdmin(requestBody)
+updateAppByAdmin(requestBody)
+listAppVOByPageByAdmin(requestBody)
+getAppVOByIdByAdmin(id)
}
class UserController {
+register(requestBody)
+userLogin(requestBody,request)
+getLoginUser(request)
+userLogout(request)
+addUser(requestBody)
+getUserById(id)
+getUserVOById(id)
+deleteUser(requestBody)
+updateUser(requestBody)
+listUserVOByPage(requestBody)
}
class HealthController {
+healthCheck()
}
class StaticResourceController {
+serveStaticResource(deployKey,request)
}
class BaseResponse {
+code : int
+data : T
+message : String
}
class ErrorCode {
+SUCCESS
+PARAMS_ERROR
+NOT_LOGIN_ERROR
+NO_AUTH_ERROR
+NOT_FOUND_ERROR
+FORBIDDEN_ERROR
+SYSTEM_ERROR
+OPERATION_ERROR
}
AppController --> BaseResponse : "返回"
UserController --> BaseResponse : "返回"
HealthController --> BaseResponse : "返回"
AppController --> ErrorCode : "抛出"
UserController --> ErrorCode : "抛出"
```

**图表来源**
- [AppController.java:43-351](file://src/main/java/com/example/aicodemother/controller/AppController.java#L43-L351)
- [UserController.java:34-179](file://src/main/java/com/example/aicodemother/controller/UserController.java#L34-L179)
- [HealthController.java:9-17](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L9-L17)
- [StaticResourceController.java:22-79](file://src/main/java/com/example/aicodemother/controller/StaticResourceController.java#L22-L79)
- [BaseResponse.java:9-31](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L9-L31)
- [ErrorCode.java:6-32](file://src/main/java/com/example/aicodemother/exception/ErrorCode.java#L6-L32)

## 性能考虑
- SSE流式接口适合长耗时任务，前端应合理处理事件流与断线重连
- 分页查询限制每页最大数量，避免一次性返回过多数据
- 静态资源直接读取文件系统，建议部署时开启合适的缓存策略

## 故障排除指南
- 未登录或无权限
  - 现象：返回401相关错误码
  - 处理：先执行登录，再携带登录态调用受保护接口
- 参数错误
  - 现象：返回40000
  - 处理：检查请求参数是否符合接口定义
- 数据不存在
  - 现象：返回40400
  - 处理：确认资源ID是否存在
- 系统内部异常
  - 现象：返回50000
  - 处理：查看后端日志，联系维护人员

**章节来源**
- [ErrorCode.java:6-32](file://src/main/java/com/example/aicodemother/exception/ErrorCode.java#L6-L32)

## 结论
本API文档覆盖了应用管理、用户管理、健康检查与静态资源预览的完整接口规范。SSE流式接口适用于代码生成等长耗时任务，部署相关接口用于生成产物的在线预览。请严格遵循认证与参数要求，结合统一响应与错误码进行前端处理。

## 附录

### 统一响应结构
- 字段
  - code: 状态码
  - data: 数据对象
  - message: 描述信息

**章节来源**
- [BaseResponse.java:9-31](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L9-L31)

### 错误码一览
- SUCCESS: 0
- PARAMS_ERROR: 40000
- NOT_LOGIN_ERROR: 40100
- NO_AUTH_ERROR: 40101
- NOT_FOUND_ERROR: 40400
- FORBIDDEN_ERROR: 40300
- SYSTEM_ERROR: 50000
- OPERATION_ERROR: 50001

**章节来源**
- [ErrorCode.java:6-32](file://src/main/java/com/example/aicodemother/exception/ErrorCode.java#L6-L32)

### 认证与角色
- 登录态键：user_login
- 角色常量：user/admin
- 管理员接口需携带管理员角色

**章节来源**
- [UserConstant.java:7-27](file://src/main/java/com/example/aicodemother/constant/UserConstant.java#L7-L27)

### 接口调用示例（SSE）
- cURL示例：参考脚本命令文件中的登录与SSE监听步骤

**章节来源**
- [SSE流式输出脚本命令（cURL版）.txt:1-18](file://SSE流式输出脚本命令（cURL版）.txt#L1-L18)

### 前端请求封装
- 前端各API封装文件提供了请求方法与参数类型定义，可直接参考使用

**章节来源**
- [appController.ts:1-169](file://ai-code-mother-frontend/src/api/appController.ts#L1-L169)
- [userController.ts:1-125](file://ai-code-mother-frontend/src/api/userController.ts#L1-L125)
- [healthController.ts:1-12](file://ai-code-mother-frontend/src/api/healthController.ts#L1-L12)
- [staticResourceController.ts:1-18](file://ai-code-mother-frontend/src/api/staticResourceController.ts#L1-L18)