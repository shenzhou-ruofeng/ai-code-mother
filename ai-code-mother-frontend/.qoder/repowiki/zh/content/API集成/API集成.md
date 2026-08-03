# API集成

<cite>
**本文引用的文件**
- [src/request.ts](file://src/request.ts)
- [src/api/index.ts](file://src/api/index.ts)
- [src/api/typings.d.ts](file://src/api/typings.d.ts)
- [src/api/userController.ts](file://src/api/userController.ts)
- [src/api/appController.ts](file://src/api/appController.ts)
- [src/api/healthController.ts](file://src/api/healthController.ts)
- [src/api/staticResourceController.ts](file://src/api/staticResourceController.ts)
- [src/stores/loginUser.ts](file://src/stores/loginUser.ts)
- [src/pages/user/UserLoginPage.vue](file://src/pages/user/UserLoginPage.vue)
- [src/pages/user/UserRegisterPage.vue](file://src/pages/user/UserRegisterPage.vue)
- [接口文档.md](file://接口文档.md)
- [package.json](file://package.json)
</cite>

## 目录
1. [引言](#引言)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [组件详解](#组件详解)
6. [依赖关系分析](#依赖关系分析)
7. [性能考量](#性能考量)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 引言
本文件面向前端“API集成”模块，系统化阐述RESTful API设计规范、请求/响应处理机制、错误处理策略，以及HTTP客户端封装（基于Axios）的实现原理（请求/响应拦截器、认证态管理）。同时提供API调用示例、参数校验规则、数据模型定义与错误码说明，帮助开发者快速理解并正确使用API层。

## 项目结构
API集成相关代码主要分布在以下位置：
- HTTP客户端封装：src/request.ts
- API控制器聚合导出：src/api/index.ts
- 各业务控制器：src/api/userController.ts、src/api/appController.ts、src/api/healthController.ts、src/api/staticResourceController.ts
- 类型定义：src/api/typings.d.ts
- 登录态状态管理：src/stores/loginUser.ts
- 页面使用示例：src/pages/user/UserLoginPage.vue、src/pages/user/UserRegisterPage.vue
- 接口文档：接口文档.md
- 依赖声明：package.json

```mermaid
graph TB
subgraph "API层"
IDX["api/index.ts"]
UC["api/userController.ts"]
AC["api/appController.ts"]
HC["api/healthController.ts"]
SRC["api/staticResourceController.ts"]
TYP["api/typings.d.ts"]
end
subgraph "HTTP客户端"
REQ["request.ts"]
end
subgraph "状态与页面"
STORE["stores/loginUser.ts"]
LP["pages/user/UserLoginPage.vue"]
RP["pages/user/UserRegisterPage.vue"]
end
IDX --> UC
IDX --> AC
IDX --> HC
IDX --> SRC
UC --> REQ
AC --> REQ
HC --> REQ
SRC --> REQ
LP --> UC
RP --> UC
STORE --> UC
STORE --> REQ
```

图表来源
- [src/api/index.ts:1-15](file://src/api/index.ts#L1-L15)
- [src/api/userController.ts:1-125](file://src/api/userController.ts#L1-L125)
- [src/api/appController.ts:1-169](file://src/api/appController.ts#L1-L169)
- [src/api/healthController.ts:1-12](file://src/api/healthController.ts#L1-L12)
- [src/api/staticResourceController.ts:1-18](file://src/api/staticResourceController.ts#L1-L18)
- [src/request.ts:1-48](file://src/request.ts#L1-L48)
- [src/stores/loginUser.ts:1-37](file://src/stores/loginUser.ts#L1-L37)
- [src/pages/user/UserLoginPage.vue:1-89](file://src/pages/user/UserLoginPage.vue#L1-L89)
- [src/pages/user/UserRegisterPage.vue:1-106](file://src/pages/user/UserRegisterPage.vue#L1-L106)

章节来源
- [src/api/index.ts:1-15](file://src/api/index.ts#L1-L15)
- [src/request.ts:1-48](file://src/request.ts#L1-L48)
- [package.json:1-43](file://package.json#L1-L43)

## 核心组件
- HTTP客户端封装（Axios实例）
  - 基础配置：基础URL、超时、跨域凭证携带
  - 请求拦截器：统一注入请求前逻辑（占位，当前为空）
  - 响应拦截器：统一处理响应，包含未登录重定向逻辑
- API控制器
  - 用户控制器：登录、注册、登出、查询等
  - 应用控制器：增删改查、分页、部署、聊天生成代码等
  - 健康检查与静态资源服务
- 类型定义
  - 统一响应包装BaseResponseXXX
  - 业务请求体与返回体类型
- 登录态状态管理
  - Pinia Store维护登录用户信息，拉取并缓存登录态

章节来源
- [src/request.ts:1-48](file://src/request.ts#L1-L48)
- [src/api/userController.ts:1-125](file://src/api/userController.ts#L1-L125)
- [src/api/appController.ts:1-169](file://src/api/appController.ts#L1-L169)
- [src/api/healthController.ts:1-12](file://src/api/healthController.ts#L1-L12)
- [src/api/staticResourceController.ts:1-18](file://src/api/staticResourceController.ts#L1-L18)
- [src/api/typings.d.ts:1-233](file://src/api/typings.d.ts#L1-L233)
- [src/stores/loginUser.ts:1-37](file://src/stores/loginUser.ts#L1-L37)

## 架构总览
API集成采用“控制器函数 + Axios实例”的分层设计：
- 控制器函数负责拼装请求方法、路径、参数与头部
- Axios实例负责网络传输、拦截器、会话保持
- 响应拦截器集中处理未登录等通用逻辑
- 页面组件通过控制器函数发起API调用，结合Pinia Store管理登录态

```mermaid
sequenceDiagram
participant View as "页面组件"
participant Ctrl as "API控制器"
participant Axios as "HTTP客户端(request.ts)"
participant Srv as "后端服务"
View->>Ctrl : 调用控制器函数(传入参数/请求体)
Ctrl->>Axios : 发起HTTP请求(方法/路径/头/数据)
Axios->>Srv : 发送请求(携带凭证)
Srv-->>Axios : 返回响应(含code/data/message)
Axios-->>Ctrl : 返回响应
Ctrl-->>View : 返回Promise结果
View->>View : 解析code/data/message并渲染
```

图表来源
- [src/api/userController.ts:82-92](file://src/api/userController.ts#L82-L92)
- [src/request.ts:1-48](file://src/request.ts#L1-L48)

## 组件详解

### HTTP客户端封装（request.ts）
- 基础配置
  - 基础URL指向后端API根路径
  - 超时设置为60秒
  - withCredentials为true，支持携带Cookie进行会话认证
- 请求拦截器
  - 当前为空实现，预留扩展点（如统一注入Token、埋点、签名等）
- 响应拦截器
  - 统一解析响应体中的code字段
  - 针对未登录（code=40100）且非获取用户信息的请求，触发提示与跳转至登录页
  - 对于非2xx响应，透传错误给上层处理

```mermaid
flowchart TD
Start(["进入响应拦截器"]) --> Parse["读取响应体中的 code 字段"]
Parse --> Is401{"code 是否为 40100？"}
Is401 --> |否| ReturnRes["直接返回响应"]
Is401 --> |是| CheckURL["判断是否为获取用户信息请求<br/>且当前不在登录页"]
CheckURL --> |是| Warn["提示未登录"] --> Redirect["跳转到登录页(带redirect)"] --> End
CheckURL --> |否| ReturnRes
ReturnRes --> End(["结束"])
```

图表来源
- [src/request.ts:24-45](file://src/request.ts#L24-L45)

章节来源
- [src/request.ts:1-48](file://src/request.ts#L1-L48)

### API控制器（userController/appController/healthController/staticResourceController）
- 设计原则
  - 每个控制器函数对应一个REST端点
  - 显式声明HTTP方法、路径、Content-Type、请求体或查询参数
  - 使用统一泛型响应类型（如BaseResponseXxx）
- 用户控制器
  - 登录、注册、登出、查询用户、分页查询等
  - 示例：用户登录控制器函数明确使用POST方法与JSON头
- 应用控制器
  - 应用增删改查、分页、部署、聊天生成代码等
  - 示例：聊天生成代码使用GET并返回ServerSentEvent字符串数组
- 健康检查与静态资源
  - 健康检查返回字符串
  - 静态资源按部署Key路由转发

```mermaid
classDiagram
class UserController {
+addUser(body)
+deleteUser(body)
+getUserById(params)
+getLoginUser()
+getUserVoById(params)
+listUserVoByPage(body)
+userLogin(body)
+userLogout()
+register(body)
+updateUser(body)
}
class AppController {
+addApp(body)
+deleteAppByAdmin(body)
+getAppVoByIdByAdmin(params)
+listAppVoByPageByAdmin(body)
+updateAppByAdmin(body)
+chatToGenCode(params)
+deleteApp(body)
+deployApp(body)
+getAppVoById(params)
+listGoodAppVoByPage(body)
+listMyAppVoByPage(body)
+updateApp(body)
}
class HealthController {
+healthCheck()
}
class StaticResourceController {
+serveStaticResource(params)
}
UserController --> RequestClient["使用 request.ts"]
AppController --> RequestClient
HealthController --> RequestClient
StaticResourceController --> RequestClient
```

图表来源
- [src/api/userController.ts:1-125](file://src/api/userController.ts#L1-L125)
- [src/api/appController.ts:1-169](file://src/api/appController.ts#L1-L169)
- [src/api/healthController.ts:1-12](file://src/api/healthController.ts#L1-L12)
- [src/api/staticResourceController.ts:1-18](file://src/api/staticResourceController.ts#L1-L18)
- [src/request.ts:1-48](file://src/request.ts#L1-L48)

章节来源
- [src/api/userController.ts:1-125](file://src/api/userController.ts#L1-L125)
- [src/api/appController.ts:1-169](file://src/api/appController.ts#L1-L169)
- [src/api/healthController.ts:1-12](file://src/api/healthController.ts#L1-L12)
- [src/api/staticResourceController.ts:1-18](file://src/api/staticResourceController.ts#L1-L18)

### 类型定义（typings.d.ts）
- 统一响应包装
  - BaseResponseXxx：包含code、data、message三要素
- 业务类型
  - 用户：User、UserVO、UserAddRequest、UserLoginRequest、UserRegisterRequest、UserUpdateRequest、UserQueryRequest等
  - 应用：App、AppVO、AppAddRequest、AppUpdateRequest、AppDeployRequest、AppQueryRequest等
  - 分页：PageUserVO、PageAppVO
  - 其他：DeleteRequest、LoginUserVO、ServerSentEventString等

章节来源
- [src/api/typings.d.ts:1-233](file://src/api/typings.d.ts#L1-L233)

### 登录态状态管理（loginUser.ts）
- 功能
  - 默认登录态为“未登录”
  - 提供拉取登录用户信息的方法，成功后写入store
  - 提供设置登录态的函数
- 使用场景
  - 登录成功后调用拉取登录用户信息，刷新UI
  - 页面初始化时可调用以恢复登录态

章节来源
- [src/stores/loginUser.ts:1-37](file://src/stores/loginUser.ts#L1-L37)

### 页面使用示例（UserLoginPage/UserRegisterPage）
- 登录页
  - 表单校验：账号必填；密码必填且不少于8位
  - 提交后调用用户登录控制器函数
  - 成功后拉取登录用户信息并跳转首页
- 注册页
  - 表单校验：账号必填；密码必填且不少于8位；确认密码需与密码一致
  - 提交后调用注册控制器函数
  - 成功后提示并跳转登录页

章节来源
- [src/pages/user/UserLoginPage.vue:1-89](file://src/pages/user/UserLoginPage.vue#L1-L89)
- [src/pages/user/UserRegisterPage.vue:1-106](file://src/pages/user/UserRegisterPage.vue#L1-L106)

## 依赖关系分析
- 外部依赖
  - axios：HTTP客户端
  - ant-design-vue：消息提示与UI组件
  - pinia：状态管理
  - vue、vue-router：框架与路由
- 内部依赖
  - 所有控制器均依赖request.ts
  - 页面组件依赖控制器与store
  - store依赖用户控制器用于拉取登录态

```mermaid
graph LR
AX["axios"] --> REQ["request.ts"]
ANT["ant-design-vue"] --> LP["UserLoginPage.vue"]
ANT --> RP["UserRegisterPage.vue"]
PIN["pinia"] --> STORE["loginUser.ts"]
VR["vue-router"] --> LP
VR --> RP
CTRL["api/*"] --> REQ
LP --> CTRL
RP --> CTRL
STORE --> CTRL
```

图表来源
- [package.json:16-22](file://package.json#L16-L22)
- [src/request.ts:1-48](file://src/request.ts#L1-L48)
- [src/api/index.ts:1-15](file://src/api/index.ts#L1-L15)
- [src/pages/user/UserLoginPage.vue:1-89](file://src/pages/user/UserLoginPage.vue#L1-L89)
- [src/pages/user/UserRegisterPage.vue:1-106](file://src/pages/user/UserRegisterPage.vue#L1-L106)
- [src/stores/loginUser.ts:1-37](file://src/stores/loginUser.ts#L1-L37)

章节来源
- [package.json:1-43](file://package.json#L1-L43)

## 性能考量
- 超时与重试
  - 客户端已设置较长超时，建议根据接口特性在控制器层增加重试策略（如幂等操作）
- 并发控制
  - 对高频请求（如分页列表）建议引入防抖/节流或请求合并
- 缓存策略
  - 对只读数据（如静态资源、健康检查）可考虑本地缓存或CDN加速
- 体积优化
  - 将控制器按需导入，避免一次性加载所有API模块

## 故障排查指南
- 未登录自动跳转
  - 现象：收到code=40100时被重定向到登录页
  - 排查：确认是否为获取用户信息请求；确认登录态是否有效
- 请求失败
  - 现象：响应拦截器捕获非2xx错误
  - 排查：检查请求URL、方法、头信息与请求体；查看后端日志
- 登录/注册失败
  - 现象：接口返回非0 code或message提示
  - 排查：核对表单校验规则与请求体字段；确认账号是否存在
- 静态资源无法访问
  - 现象：静态资源404或跨域问题
  - 排查：确认部署Key与路径；确认withCredentials与CORS配置

章节来源
- [src/request.ts:24-45](file://src/request.ts#L24-L45)
- [src/pages/user/UserLoginPage.vue:47-60](file://src/pages/user/UserLoginPage.vue#L47-L60)
- [src/pages/user/UserRegisterPage.vue:66-78](file://src/pages/user/UserRegisterPage.vue#L66-L78)

## 结论
本API集成模块以Axios为核心，通过控制器函数抽象REST端点，配合统一响应包装与拦截器机制，实现了清晰、可维护的前端网络层。建议后续在认证拦截器中注入Token、完善错误分类与统一提示、对高频接口增加缓存与并发控制，以进一步提升稳定性与用户体验。

## 附录

### RESTful API设计规范
- 路径命名
  - 使用名词复数形式，语义清晰（如/user、/app）
- 方法选择
  - GET：查询、获取详情
  - POST：新增、提交、执行动作（如登录、注册、部署）
- 请求头
  - JSON请求使用application/json
  - 表单请求使用application/x-www-form-urlencoded
- 响应格式
  - 统一使用BaseResponseXxx包装，包含code、data、message
  - code=0表示成功，其他值表示业务错误或系统异常

章节来源
- [接口文档.md:26-770](file://接口文档.md#L26-L770)
- [src/api/userController.ts:1-125](file://src/api/userController.ts#L1-L125)
- [src/api/appController.ts:1-169](file://src/api/appController.ts#L1-L169)

### 请求/响应处理机制
- 请求流程
  - 页面组件调用控制器函数
  - 控制器函数组装请求并调用request.ts
  - request.ts通过Axios发送请求
- 响应流程
  - 响应拦截器统一解析code
  - 未登录时触发跳转
  - 上层根据code/data/message进行UI更新

章节来源
- [src/request.ts:12-45](file://src/request.ts#L12-L45)
- [src/api/userController.ts:82-92](file://src/api/userController.ts#L82-L92)

### 错误处理策略
- 未登录处理
  - code=40100时提示并跳转登录页
- 业务错误
  - 由接口返回message，前端展示提示
- 系统错误
  - 由响应拦截器捕获并向上抛出

章节来源
- [src/request.ts:24-45](file://src/request.ts#L24-L45)

### HTTP客户端封装实现要点
- Axios实例
  - baseURL、timeout、withCredentials
- 拦截器
  - 请求拦截器：预留注入逻辑
  - 响应拦截器：统一处理未登录与错误传播

章节来源
- [src/request.ts:5-45](file://src/request.ts#L5-L45)

### API调用示例（路径参考）
- 用户登录
  - 路径：/user/login
  - 方法：POST
  - 请求体：UserLoginRequest
  - 参考：[src/api/userController.ts:82-92](file://src/api/userController.ts#L82-L92)
- 用户注册
  - 路径：/user/register
  - 方法：POST
  - 请求体：UserRegisterRequest
  - 参考：[src/api/userController.ts:102-112](file://src/api/userController.ts#L102-L112)
- 获取登录用户信息
  - 路径：/user/get/login
  - 方法：GET
  - 参考：[src/api/userController.ts:44-50](file://src/api/userController.ts#L44-L50)
- 应用分页查询（我的）
  - 路径：/app/my/list/page/vo
  - 方法：POST
  - 请求体：AppQueryRequest
  - 参考：[src/api/appController.ts:144-156](file://src/api/appController.ts#L144-L156)
- 聊天生成代码
  - 路径：/app/chat/gen/code
  - 方法：GET
  - 返回：ServerSentEvent字符串数组
  - 参考：[src/api/appController.ts:74-87](file://src/api/appController.ts#L74-L87)

### 参数验证规则
- 登录页
  - 账号：必填
  - 密码：必填且不少于8位
- 注册页
  - 账号：必填
  - 密码：必填且不少于8位
  - 确认密码：必填且与密码一致
- 控制器函数参数
  - 查询参数使用params传递
  - 请求体使用data传递

章节来源
- [src/pages/user/UserLoginPage.vue:6-17](file://src/pages/user/UserLoginPage.vue#L6-L17)
- [src/pages/user/UserRegisterPage.vue:5-26](file://src/pages/user/UserRegisterPage.vue#L5-L26)
- [src/api/userController.ts:29-42](file://src/api/userController.ts#L29-L42)
- [src/api/appController.ts:74-87](file://src/api/appController.ts#L74-L87)

### 数据模型定义（摘要）
- 统一响应
  - BaseResponseAppVO、BaseResponseBoolean、BaseResponseLoginUserVO、BaseResponsePageAppVO、BaseResponsePageUserVO、BaseResponseString、BaseResponseUser、BaseResponseUserVO、BaseResponseLong
- 用户模型
  - User、UserVO、UserAddRequest、UserLoginRequest、UserRegisterRequest、UserUpdateRequest、UserQueryRequest
- 应用模型
  - App、AppVO、AppAddRequest、AppUpdateRequest、AppDeployRequest、AppQueryRequest
- 分页模型
  - PageUserVO、PageAppVO
- 其他
  - DeleteRequest、LoginUserVO、ServerSentEventString

章节来源
- [src/api/typings.d.ts:1-233](file://src/api/typings.d.ts#L1-L233)

### 错误码说明（参考）
- 未登录
  - code=40100：触发未登录处理
- 成功
  - code=0：表示成功
- 其他
  - 由具体接口返回message说明原因

章节来源
- [src/request.ts:28](file://src/request.ts#L28)
- [接口文档.md:78-99](file://接口文档.md#L78-L99)