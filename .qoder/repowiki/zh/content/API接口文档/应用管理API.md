# 应用管理API

<cite>
**本文档引用的文件**
- [AppController.java](file://src/main/java/com/example/aicodemother/controller/AppController.java)
- [AppService.java](file://src/main/java/com/example/aicodemother/service/AppService.java)
- [AppServiceImpl.java](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java)
- [AppAddRequest.java](file://src/main/java/com/example/aicodemother/model/dto/app/AppAddRequest.java)
- [AppUpdateRequest.java](file://src/main/java/com/example/aicodemother/model/dto/app/AppUpdateRequest.java)
- [AppAdminUpdateRequest.java](file://src/main/java/com/example/aicodemother/model/dto/app/AppAdminUpdateRequest.java)
- [AppQueryRequest.java](file://src/main/java/com/example/aicodemother/model/dto/app/AppQueryRequest.java)
- [AppDeployRequest.java](file://src/main/java/com/example/aicodemother/model/dto/app/AppDeployRequest.java)
- [App.java](file://src/main/java/com/example/aicodemother/model/entity/App.java)
- [BaseResponse.java](file://src/main/java/com/example/aicodemother/common/BaseResponse.java)
- [UserConstant.java](file://src/main/java/com/example/aicodemother/constant/UserConstant.java)
- [AppConstant.java](file://src/main/java/com/example/aicodemother/constant/AppConstant.java)
- [CodeGenTypeEnum.java](file://src/main/java/com/example/aicodemother/model/enums/CodeGenTypeEnum.java)
- [appController.ts](file://ai-code-mother-frontend/src/api/appController.ts)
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
本文件为“应用管理API”的权威技术文档，覆盖应用的创建、更新、删除、查询与分页查询、部署等完整能力，并重点阐述基于Server-Sent Events（SSE）的流式代码生成接口。文档提供每个接口的HTTP方法、URL路径、请求参数、响应格式、错误码及典型使用场景，帮助前后端开发者快速集成。

## 项目结构
后端采用Spring Boot + MyBatis-Flex架构，控制器位于controller包，业务逻辑在service层，数据模型在model包，常量与枚举在constant与enums包，统一响应体在common包。前端通过axios封装的request模块调用后端API。

```mermaid
graph TB
FE["前端应用<br/>appController.ts"] --> CTRL["AppController<br/>REST 控制器"]
CTRL --> SVC["AppService<br/>接口"]
SVC --> IMPL["AppServiceImpl<br/>实现"]
IMPL --> MAPPER["AppMapper.xml<br/>SQL 映射"]
IMPL --> FACADE["AiCodeGeneratorFacade<br/>代码生成门面"]
CTRL --> RESP["BaseResponse<br/>统一响应体"]
CTRL --> CONST["AppConstant<br/>应用常量"]
CTRL --> ENUM["CodeGenTypeEnum<br/>代码生成类型枚举"]
```

图表来源
- [AppController.java:43-351](file://src/main/java/com/example/aicodemother/controller/AppController.java#L43-L351)
- [AppService.java:23-135](file://src/main/java/com/example/aicodemother/service/AppService.java#L23-L135)
- [AppServiceImpl.java:47-329](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L47-L329)
- [BaseResponse.java:9-31](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L9-L31)
- [AppConstant.java:7-37](file://src/main/java/com/example/aicodemother/constant/AppConstant.java#L7-L37)
- [CodeGenTypeEnum.java:10-41](file://src/main/java/com/example/aicodemother/model/enums/CodeGenTypeEnum.java#L10-L41)

章节来源
- [AppController.java:43-351](file://src/main/java/com/example/aicodemother/controller/AppController.java#L43-L351)
- [AppService.java:23-135](file://src/main/java/com/example/aicodemother/service/AppService.java#L23-L135)
- [AppServiceImpl.java:47-329](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L47-L329)
- [BaseResponse.java:9-31](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L9-L31)
- [AppConstant.java:7-37](file://src/main/java/com/example/aicodemother/constant/AppConstant.java#L7-L37)
- [CodeGenTypeEnum.java:10-41](file://src/main/java/com/example/aicodemother/model/enums/CodeGenTypeEnum.java#L10-L41)

## 核心组件
- 控制器层：AppController 提供所有应用管理相关接口，包含用户操作与管理员操作两类。
- 服务层：AppService 定义应用管理业务契约；AppServiceImpl 实现具体逻辑，含SSE流式生成、部署、分页查询等。
- 统一响应：BaseResponse 封装通用响应结构，包含状态码、数据与消息。
- 常量与枚举：AppConstant 定义分页上限、输出/部署目录与主机；CodeGenTypeEnum 定义代码生成类型。
- 数据模型：App 实体映射数据库表字段；各DTO封装请求参数。

章节来源
- [AppController.java:43-351](file://src/main/java/com/example/aicodemother/controller/AppController.java#L43-L351)
- [AppService.java:23-135](file://src/main/java/com/example/aicodemother/service/AppService.java#L23-L135)
- [AppServiceImpl.java:47-329](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L47-L329)
- [BaseResponse.java:9-31](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L9-L31)
- [AppConstant.java:7-37](file://src/main/java/com/example/aicodemother/constant/AppConstant.java#L7-L37)
- [CodeGenTypeEnum.java:10-41](file://src/main/java/com/example/aicodemother/model/enums/CodeGenTypeEnum.java#L10-L41)

## 架构总览
应用管理API遵循MVC分层，控制器负责路由与参数校验，服务层负责业务规则与外部交互（如代码生成），持久层通过MyBatis-Flex完成数据访问。SSE接口通过Flux串流返回增量数据，前端以事件流形式接收。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "AppController"
participant Svc as "AppService"
participant Facade as "AiCodeGeneratorFacade"
participant DB as "数据库"
Client->>Ctrl : GET /app/chat/gen/code?appId=&userMessage=
Ctrl->>Svc : chatToGenCode(appId, userMessage, loginUser)
Svc->>DB : 校验应用与权限
Svc->>Facade : generateAndSaveCodeStream(prompt, type, appId)
Facade-->>Svc : Flux<String> 流式代码片段
Svc-->>Ctrl : Flux<String>
Ctrl-->>Client : SSE 事件流text/event-stream
Note over Client : 逐段接收"data"事件，最后收到"done"事件
```

图表来源
- [AppController.java:54-79](file://src/main/java/com/example/aicodemother/controller/AppController.java#L54-L79)
- [AppServiceImpl.java:53-75](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L53-L75)
- [AppService.java:25-32](file://src/main/java/com/example/aicodemother/service/AppService.java#L25-L32)

## 详细组件分析

### 1. 应用创建
- 方法与路径：POST /app/add
- 功能：创建新应用，自动派生应用名与默认代码生成类型，绑定当前登录用户。
- 请求体：AppAddRequest
  - 字段：appName、initPrompt（必填）、cover、codeGenType
- 成功响应：BaseResponse<Long>，data为新建应用ID
- 错误码：参数错误、业务异常、操作异常
- 权限：需登录

请求示例
- POST /app/add
- Content-Type: application/json
- 请求体示例：
  - {"appName":"示例应用","initPrompt":"生成一个任务清单网站","cover":"","codeGenType":"multi_file"}

响应示例
- 成功：{"code":200,"data":123456789,"message":""}
- 失败：{"code":400,"data":null,"message":"参数错误"}

章节来源
- [AppController.java:109-129](file://src/main/java/com/example/aicodemother/controller/AppController.java#L109-L129)
- [AppServiceImpl.java:124-146](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L124-L146)
- [AppAddRequest.java:11-34](file://src/main/java/com/example/aicodemother/model/dto/app/AppAddRequest.java#L11-L34)

### 2. 应用更新（用户）
- 方法与路径：POST /app/update
- 功能：用户仅能更新自己的应用名称。
- 请求体：AppUpdateRequest
  - 字段：id（必填）、appName
- 成功响应：BaseResponse<Boolean>
- 错误码：参数错误、未找到、无权限、操作异常

请求示例
- POST /app/update
- {"id":123456789,"appName":"新应用名"}

响应示例
- 成功：{"code":200,"data":true,"message":""}

章节来源
- [AppController.java:139-161](file://src/main/java/com/example/aicodemother/controller/AppController.java#L139-L161)
- [AppServiceImpl.java:148-167](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L148-L167)
- [AppUpdateRequest.java:11-24](file://src/main/java/com/example/aicodemother/model/dto/app/AppUpdateRequest.java#L11-L24)

### 3. 应用删除（用户）
- 方法与路径：POST /app/delete
- 功能：用户删除自己的应用；管理员可直接删除。
- 请求体：DeleteRequest（id）
- 成功响应：BaseResponse<Boolean>
- 错误码：参数错误、未找到、无权限、操作异常

请求示例
- POST /app/delete
- {"id":123456789}

响应示例
- 成功：{"code":200,"data":true,"message":""}

章节来源
- [AppController.java:171-187](file://src/main/java/com/example/aicodemother/controller/AppController.java#L171-L187)
- [AppServiceImpl.java:169-183](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L169-L183)

### 4. 应用详情查询（用户）
- 方法与路径：GET /app/get/vo?id={id}
- 功能：按ID获取应用详情（已脱敏封装，包含用户信息）。
- 成功响应：BaseResponse<AppVO>
- 错误码：参数错误、未找到

请求示例
- GET /app/get/vo?id=123456789

响应示例
- 成功：{"code":200,"data":{"id":...,"appName":"...","cover":"...","user":{...}},"message":""}

章节来源
- [AppController.java:196-204](file://src/main/java/com/example/aicodemother/controller/AppController.java#L196-L204)
- [AppServiceImpl.java:186-201](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L186-L201)

### 5. 我的应用分页查询（用户）
- 方法与路径：POST /app/my/list/page/vo
- 功能：分页查询当前登录用户创建的应用列表（最多每页20条）。
- 请求体：AppQueryRequest（支持id、appName、cover、initPrompt、codeGenType、deployKey、priority、userId、sortField、sortOrder）
- 成功响应：BaseResponse<Page<AppVO>>
- 错误码：参数错误、业务异常

请求示例
- POST /app/my/list/page/vo
- {"pageNum":1,"pageSize":10,"appName":"任务"}

响应示例
- 成功：{"code":200,"data":{"records":[{...}], "total":1,"pageSize":10,"pageNum":1},"message":""}

章节来源
- [AppController.java:214-231](file://src/main/java/com/example/aicodemother/controller/AppController.java#L214-L231)
- [AppServiceImpl.java:224-240](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L224-L240)
- [AppQueryRequest.java:11-54](file://src/main/java/com/example/aicodemother/model/dto/app/AppQueryRequest.java#L11-L54)

### 6. 精选应用分页查询
- 方法与路径：POST /app/good/list/page/vo
- 功能：分页查询精选应用（按优先级降序）。
- 请求体：AppQueryRequest
- 成功响应：BaseResponse<Page<AppVO>>

请求示例
- POST /app/good/list/page/vo
- {"pageNum":1,"pageSize":10}

响应示例
- 成功：{"code":200,"data":{"records":[{...}], "total":1,"pageSize":10,"pageNum":1},"message":""}

章节来源
- [AppController.java:240-257](file://src/main/java/com/example/aicodemother/controller/AppController.java#L240-L257)
- [AppServiceImpl.java:242-258](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L242-L258)

### 7. 应用部署
- 方法与路径：POST /app/deploy
- 功能：将指定应用的代码复制到部署目录，生成6位随机部署Key并返回可访问URL。
- 请求体：AppDeployRequest（appId）
- 成功响应：BaseResponse<String>（部署URL）
- 错误码：参数错误、未登录、未找到、无权限、系统异常、操作异常

请求示例
- POST /app/deploy
- {"appId":123456789}

响应示例
- 成功：{"code":200,"data":"http://localhost/{deployKey}/","message":""}

章节来源
- [AppController.java:88-98](file://src/main/java/com/example/aicodemother/controller/AppController.java#L88-L98)
- [AppServiceImpl.java:77-120](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L77-L120)
- [AppDeployRequest.java:11-19](file://src/main/java/com/example/aicodemother/model/dto/app/AppDeployRequest.java#L11-L19)

### 8. 管理员操作

#### 8.1 管理员删除应用
- 方法与路径：POST /app/admin/delete
- 角色要求：admin
- 请求体：DeleteRequest（id）
- 成功响应：BaseResponse<Boolean>

章节来源
- [AppController.java:270-282](file://src/main/java/com/example/aicodemother/controller/AppController.java#L270-L282)

#### 8.2 管理员更新应用
- 方法与路径：POST /app/admin/update
- 角色要求：admin
- 请求体：AppAdminUpdateRequest（id、appName、cover、priority）
- 成功响应：BaseResponse<Boolean>

章节来源
- [AppController.java:291-308](file://src/main/java/com/example/aicodemother/controller/AppController.java#L291-L308)
- [AppAdminUpdateRequest.java:11-35](file://src/main/java/com/example/aicodemother/model/dto/app/AppAdminUpdateRequest.java#L11-L35)

#### 8.3 管理员分页查询应用
- 方法与路径：POST /app/admin/list/page/vo
- 角色要求：admin
- 请求体：AppQueryRequest
- 成功响应：BaseResponse<Page<AppVO>>

章节来源
- [AppController.java:317-330](file://src/main/java/com/example/aicodemother/controller/AppController.java#L317-L330)

#### 8.4 管理员按ID查询应用详情
- 方法与路径：GET /app/admin/get/vo?id={id}
- 角色要求：admin
- 成功响应：BaseResponse<AppVO>

章节来源
- [AppController.java:339-348](file://src/main/java/com/example/aicodemother/controller/AppController.java#L339-L348)

### 9. SSE流式代码生成接口
- 方法与路径：GET /app/chat/gen/code
- 订阅类型：text/event-stream
- 请求参数：
  - appId：应用ID（正整数）
  - userMessage：用户提示词（非空）
- 响应格式：SSE事件流，每段为JSON对象，形如{"d":"增量代码片段"}
- 结束事件：event为"done"，data为空字符串
- 业务流程：
  1) 参数校验与登录态获取
  2) 校验应用存在性与归属（仅本人可对话）
  3) 解析代码生成类型（html/multi_file）
  4) 调用代码生成门面，返回Flux<String>流
  5) 包装为ServerSentEvent，末尾追加done事件

```mermaid
sequenceDiagram
participant C as "客户端"
participant Ctrl as "AppController.chatToGenCode"
participant Svc as "AppService.chatToGenCode"
participant Fac as "AiCodeGeneratorFacade"
participant R as "响应流"
C->>Ctrl : GET /app/chat/gen/code?appId=&userMessage=
Ctrl->>Svc : chatToGenCode(...)
Svc->>Svc : 校验应用与权限
Svc->>Fac : generateAndSaveCodeStream(...)
loop 流式返回
Fac-->>Svc : String 片段
Svc-->>Ctrl : String 片段
Ctrl-->>C : data : {"d" : "片段"}
end
Ctrl-->>C : event : done
```

图表来源
- [AppController.java:54-79](file://src/main/java/com/example/aicodemother/controller/AppController.java#L54-L79)
- [AppServiceImpl.java:53-75](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L53-L75)

客户端处理要点
- 使用浏览器内置EventSource或支持SSE的HTTP客户端
- 循环监听message事件，解析data中的JSON对象，取字段"d"作为增量代码片段
- 监听"done"事件后停止接收

cURL测试参考
- 登录获取Cookie后，使用GET + Accept: text/event-stream + --no-buffer

章节来源
- [AppController.java:54-79](file://src/main/java/com/example/aicodemother/controller/AppController.java#L54-L79)
- [AppServiceImpl.java:53-75](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L53-L75)
- [SSE流式输出脚本命令（cURL版）.txt:1-18](file://SSE流式输出脚本命令（cURL版）.txt#L1-L18)

### 10. 统一响应体与错误码
- 响应结构：BaseResponse<T>
  - code：状态码
  - data：泛型数据
  - message：消息
- 典型错误码（节选）
  - 400：参数错误
  - 401：未登录
  - 403：无权限
  - 404：未找到
  - 500：系统异常/操作异常

章节来源
- [BaseResponse.java:9-31](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L9-L31)

## 依赖关系分析

```mermaid
classDiagram
class AppController {
+deployApp()
+addApp()
+updateApp()
+deleteApp()
+getAppVOById()
+listMyAppVOByPage()
+listGoodAppVOByPage()
+chatToGenCode()
+deleteAppByAdmin()
+updateAppByAdmin()
+listAppVOByPageByAdmin()
+getAppVOByIdByAdmin()
}
class AppService {
<<interface>>
+chatToGenCode()
+deployApp()
+createApp()
+updateMyApp()
+deleteMyApp()
+getAppVO()
+getAppVOList()
+getMyAppVOPage()
+getFeaturedAppVOPage()
+adminDeleteApp()
+adminUpdateApp()
+adminPageApps()
+getQueryWrapper()
}
class AppServiceImpl {
+chatToGenCode()
+deployApp()
+createApp()
+updateMyApp()
+deleteMyApp()
+getAppVO()
+getAppVOList()
+getMyAppVOPage()
+getFeaturedAppVOPage()
+adminDeleteApp()
+adminUpdateApp()
+adminPageApps()
+getQueryWrapper()
}
AppController --> AppService : "依赖"
AppServiceImpl ..|> AppService : "实现"
```

图表来源
- [AppController.java:43-351](file://src/main/java/com/example/aicodemother/controller/AppController.java#L43-L351)
- [AppService.java:23-135](file://src/main/java/com/example/aicodemother/service/AppService.java#L23-L135)
- [AppServiceImpl.java:47-329](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L47-L329)

章节来源
- [AppController.java:43-351](file://src/main/java/com/example/aicodemother/controller/AppController.java#L43-L351)
- [AppService.java:23-135](file://src/main/java/com/example/aicodemother/service/AppService.java#L23-L135)
- [AppServiceImpl.java:47-329](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L47-L329)

## 性能考虑
- 分页限制：用户分页查询每页最多20条，避免大页扫描。
- N+1查询优化：批量加载用户信息，减少数据库往返。
- SSE流式输出：边生成边推送，降低单次响应体积与延迟。
- 部署复制：部署前检查源目录存在性，避免无效IO。

章节来源
- [AppServiceImpl.java:209-221](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L209-L221)
- [AppConstant.java:12-12](file://src/main/java/com/example/aicodemother/constant/AppConstant.java#L12-L12)

## 故障排除指南
- 参数错误：检查请求体字段是否符合DTO定义，数值型参数是否为正数。
- 未登录：确保携带正确的会话Cookie或Token。
- 无权限：确认当前用户与应用归属关系，或是否具备管理员角色。
- 未找到：确认应用ID是否存在。
- SSE无法接收：确认Accept头为text/event-stream，客户端支持SSE，服务器端口与路径正确。

章节来源
- [AppController.java:57-59](file://src/main/java/com/example/aicodemother/controller/AppController.java#L57-L59)
- [AppServiceImpl.java:55-65](file://src/main/java/com/example/aicodemother/service/impl/AppServiceImpl.java#L55-L65)
- [UserConstant.java:24-24](file://src/main/java/com/example/aicodemother/constant/UserConstant.java#L24-L24)

## 结论
本API提供了从应用生命周期管理到部署与流式代码生成的完整能力，结合SSE实现实时增量反馈，适合构建高效的AI驱动代码生成工作流。建议在生产环境进一步完善鉴权、限流与日志监控机制。

## 附录

### A. 接口一览表
- 创建应用：POST /app/add
- 更新应用（用户）：POST /app/update
- 删除应用（用户）：POST /app/delete
- 应用详情（用户）：GET /app/get/vo
- 我的应用分页：POST /app/my/list/page/vo
- 精选应用分页：POST /app/good/list/page/vo
- 应用部署：POST /app/deploy
- 管理员删除应用：POST /app/admin/delete
- 管理员更新应用：POST /app/admin/update
- 管理员分页查询：POST /app/admin/list/page/vo
- 管理员详情查询：GET /app/admin/get/vo
- 流式代码生成：GET /app/chat/gen/code

章节来源
- [AppController.java:88-348](file://src/main/java/com/example/aicodemother/controller/AppController.java#L88-L348)
- [appController.ts:5-168](file://ai-code-mother-frontend/src/api/appController.ts#L5-L168)

### B. 数据模型与枚举
- App实体字段：id、appName、cover、initPrompt、codeGenType、deployKey、deployedTime、priority、userId、editTime、createTime、updateTime、isDelete
- 代码生成类型：html、multi_file

章节来源
- [App.java:29-110](file://src/main/java/com/example/aicodemother/model/entity/App.java#L29-L110)
- [CodeGenTypeEnum.java:10-41](file://src/main/java/com/example/aicodemother/model/enums/CodeGenTypeEnum.java#L10-L41)

### C. 常量配置
- 最大分页大小：20
- 精选优先级：99
- 输出目录：tmp/code_output
- 部署目录：tmp/code_deploy
- 部署主机：http://localhost

章节来源
- [AppConstant.java:12-37](file://src/main/java/com/example/aicodemother/constant/AppConstant.java#L12-L37)