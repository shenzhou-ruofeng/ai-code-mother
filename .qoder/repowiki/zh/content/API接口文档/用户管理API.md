# 用户管理API

<cite>
**本文引用的文件**
- [UserController.java](file://src/main/java/com/example/aicodemother/controller/UserController.java)
- [UserService.java](file://src/main/java/com/example/aicodemother/service/UserService.java)
- [UserServiceImpl.java](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java)
- [User.java](file://src/main/java/com/example/aicodemother/model/entity/User.java)
- [UserRegisterRequest.java](file://src/main/java/com/example/aicodemother/model/dto/user/UserRegisterRequest.java)
- [UserLoginRequest.java](file://src/main/java/com/example/aicodemother/model/dto/user/UserLoginRequest.java)
- [UserUpdateRequest.java](file://src/main/java/com/example/aicodemother/model/dto/user/UserUpdateRequest.java)
- [UserQueryRequest.java](file://src/main/java/com/example/aicodemother/model/dto/user/UserQueryRequest.java)
- [LoginUserVO.java](file://src/main/java/com/example/aicodemother/model/vo/LoginUserVO.java)
- [UserVO.java](file://src/main/java/com/example/aicodemother/model/vo/UserVO.java)
- [AuthCheck.java](file://src/main/java/com/example/aicodemother/annotation/AuthCheck.java)
- [AuthInterceptor.java](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java)
- [BaseResponse.java](file://src/main/java/com/example/aicodemother/common/BaseResponse.java)
- [ResultUtils.java](file://src/main/java/com/example/aicodemother/common/ResultUtils.java)
- [UserMapper.java](file://src/main/java/com/example/aicodemother/mapper/UserMapper.java)
- [application.yml](file://src/main/resources/application.yml)
- [create_table.sql](file://sql/create_table.sql)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件为“用户管理API”的完整技术文档，覆盖用户注册、登录、登出、信息查询与管理等核心能力。文档面向后端开发者与前端集成人员，提供接口规范、认证与权限模型、会话管理机制、错误处理策略以及前后端对接建议。

## 项目结构
后端采用Spring Boot + MyBatis-Flex架构，用户模块位于包路径 com.example.aicodemother.controller、service、model、mapper等层次化目录中；前端位于 ai-code-mother-frontend 目录，使用Vue3+Vite进行页面与API调用集成。

```mermaid
graph TB
subgraph "后端"
C["UserController<br/>REST控制器"]
S["UserService<br/>服务接口"]
SI["UserServiceImpl<br/>服务实现"]
M["UserMapper<br/>数据映射"]
E["User实体"]
DTO["DTO/VO<br/>请求/响应载体"]
AOP["AuthInterceptor<br/>权限拦截器"]
end
subgraph "前端"
FE["页面与API集成<br/>如用户登录/注册页"]
end
C --> S
S --> SI
SI --> M
M --> E
C --> DTO
S --> DTO
AOP --> C
FE --> C
```

图表来源
- [UserController.java:1-180](file://src/main/java/com/example/aicodemother/controller/UserController.java#L1-L180)
- [UserService.java:1-94](file://src/main/java/com/example/aicodemother/service/UserService.java#L1-L94)
- [UserServiceImpl.java:1-192](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L1-L192)
- [UserMapper.java:1-15](file://src/main/java/com/example/aicodemother/mapper/UserMapper.java#L1-L15)
- [User.java:1-102](file://src/main/java/com/example/aicodemother/model/entity/User.java#L1-L102)

章节来源
- [application.yml:1-4](file://src/main/resources/application.yml#L1-L4)

## 核心组件
- 控制器层：提供REST接口，负责接收请求、参数校验、调用服务层并返回统一响应。
- 服务层：定义业务契约，包含注册、登录、登出、会话校验、分页查询等方法。
- 实现层：具体业务逻辑，含密码加密、会话状态维护、权限校验、查询条件组装等。
- 数据模型：User实体及DTO/VO载体，承载请求参数与对外响应数据。
- 权限控制：基于注解与AOP的权限拦截器，支持角色级访问控制。
- 统一响应：BaseResponse与ResultUtils提供统一的响应结构与错误码封装。

章节来源
- [UserController.java:1-180](file://src/main/java/com/example/aicodemother/controller/UserController.java#L1-L180)
- [UserService.java:1-94](file://src/main/java/com/example/aicodemother/service/UserService.java#L1-L94)
- [UserServiceImpl.java:1-192](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L1-L192)
- [BaseResponse.java:1-33](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L1-L33)
- [ResultUtils.java:1-52](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L1-L52)

## 架构总览
用户管理API遵循MVC与分层架构，结合Spring AOP实现权限拦截，使用会话存储登录状态，统一响应体便于前后端对接。

```mermaid
sequenceDiagram
participant F as "前端"
participant C as "UserController"
participant S as "UserService"
participant SI as "UserServiceImpl"
participant M as "UserMapper"
participant DB as "MySQL"
F->>C : "POST /user/register"
C->>SI : "userRegister(...)"
SI->>SI : "参数校验/去重/加密"
SI->>M : "保存用户"
M->>DB : "INSERT"
DB-->>M : "OK"
M-->>SI : "持久化结果"
SI-->>C : "返回新用户ID"
C-->>F : "BaseResponse{code,data,message}"
Note over F,C : "登录/登出/查询类似，登录时写入会话，登出时清理会话"
```

图表来源
- [UserController.java:47-55](file://src/main/java/com/example/aicodemother/controller/UserController.java#L47-L55)
- [UserServiceImpl.java:36-72](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L36-L72)
- [UserMapper.java:1-15](file://src/main/java/com/example/aicodemother/mapper/UserMapper.java#L1-L15)

## 详细组件分析

### 用户注册接口
- 接口地址：POST /user/register
- 认证要求：无需登录
- 请求参数：
  - userAccount：字符串，账号
  - userPassword：字符串，密码
  - checkPassword：字符串，确认密码
- 响应数据：
  - data：long，新用户ID
  - code：整型，0表示成功
  - message：字符串，提示信息
- 可能错误：
  - 参数为空或长度不合法
  - 两次密码不一致
  - 账号已存在
  - 数据库插入失败
- 安全机制：
  - 密码经固定盐值加MD5摘要后入库
  - 默认昵称与普通用户角色
- 前端集成要点：
  - 校验账号长度与密码长度
  - 确认密码一致性
  - 统一处理BaseResponse.code=0的成功分支

章节来源
- [UserController.java:47-55](file://src/main/java/com/example/aicodemother/controller/UserController.java#L47-L55)
- [UserRegisterRequest.java:1-31](file://src/main/java/com/example/aicodemother/model/dto/user/UserRegisterRequest.java#L1-L31)
- [UserServiceImpl.java:36-72](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L36-L72)
- [BaseResponse.java:1-33](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L1-L33)

### 用户登录接口
- 接口地址：POST /user/login
- 认证要求：无需登录
- 请求参数：
  - userAccount：字符串，账号
  - userPassword：字符串，密码
- 响应数据：
  - data：LoginUserVO，脱敏后的登录用户信息（含id、userAccount、userName、userAvatar、userProfile、userRole、createTime、updateTime）
  - code/message：同上
- 登录流程：
  - 参数校验
  - 使用固定盐值+MD5生成密文
  - 查询用户并比对密文
  - 将用户对象写入会话（session）
  - 返回脱敏VO
- 可能错误：
  - 参数为空或长度不合法
  - 用户不存在或密码错误
- 前端集成要点：
  - 登录成功后可调用“获取当前登录用户”接口获取最新信息
  - 后续需要鉴权的接口需携带Cookie/Session

章节来源
- [UserController.java:63-70](file://src/main/java/com/example/aicodemother/controller/UserController.java#L63-L70)
- [UserLoginRequest.java:1-28](file://src/main/java/com/example/aicodemother/model/dto/user/UserLoginRequest.java#L1-L28)
- [UserServiceImpl.java:92-116](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L92-L116)
- [LoginUserVO.java:1-57](file://src/main/java/com/example/aicodemother/model/vo/LoginUserVO.java#L1-L57)

### 获取当前登录用户
- 接口地址：GET /user/get/login
- 认证要求：需已登录（会话有效）
- 请求参数：无
- 响应数据：
  - data：LoginUserVO，脱敏后的当前登录用户信息
- 会话校验：
  - 从会话读取用户对象
  - 若为空则抛出未登录错误
  - 再次从数据库刷新用户最新信息
- 可能错误：
  - 未登录
  - 会话中的用户在数据库不存在

章节来源
- [UserController.java:72-76](file://src/main/java/com/example/aicodemother/controller/UserController.java#L72-L76)
- [UserServiceImpl.java:118-134](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L118-L134)

### 用户登出
- 接口地址：POST /user/logout
- 认证要求：需已登录
- 请求参数：无
- 响应数据：
  - data：boolean，true表示成功
- 行为：
  - 清除会话中的登录状态
- 可能错误：
  - 未登录状态下尝试登出

章节来源
- [UserController.java:83-88](file://src/main/java/com/example/aicodemother/controller/UserController.java#L83-L88)
- [UserServiceImpl.java:178-188](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L178-L188)

### 管理员接口：创建用户
- 接口地址：POST /user/add
- 认证要求：管理员
- 请求参数：
  - UserAddRequest（由业务需求决定，此处为占位说明）
- 行为：
  - 使用默认密码并加密后保存
  - 返回新用户ID
- 注意：
  - 需要具备管理员角色

章节来源
- [UserController.java:92-105](file://src/main/java/com/example/aicodemother/controller/UserController.java#L92-L105)
- [UserServiceImpl.java:96-104](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L96-L104)

### 管理员接口：按ID获取用户
- 接口地址：GET /user/get
- 认证要求：管理员
- 请求参数：id（long）
- 响应数据：User（完整用户信息，注意生产环境谨慎脱敏）

章节来源
- [UserController.java:110-117](file://src/main/java/com/example/aicodemother/controller/UserController.java#L110-L117)

### 管理员接口：按ID获取用户VO
- 接口地址：GET /user/get/vo
- 认证要求：管理员
- 请求参数：id（long）
- 响应数据：UserVO（脱敏后的用户信息）

章节来源
- [UserController.java:122-127](file://src/main/java/com/example/aicodemother/controller/UserController.java#L122-L127)
- [UserServiceImpl.java:136-154](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L136-L154)

### 管理员接口：删除用户
- 接口地址：POST /user/delete
- 认证要求：管理员
- 请求参数：DeleteRequest{id: long}
- 响应数据：boolean

章节来源
- [UserController.java:133-140](file://src/main/java/com/example/aicodemother/controller/UserController.java#L133-L140)

### 管理员接口：更新用户
- 接口地址：POST /user/update
- 认证要求：管理员
- 请求参数：UserUpdateRequest（包含id、userName、userAvatar、userProfile、userRole等）
- 响应数据：boolean

章节来源
- [UserController.java:145-156](file://src/main/java/com/example/aicodemother/controller/UserController.java#L145-L156)
- [UserUpdateRequest.java:1-42](file://src/main/java/com/example/aicodemother/model/dto/user/UserUpdateRequest.java#L1-L42)

### 管理员接口：分页获取用户VO列表
- 接口地址：POST /user/list/page/vo
- 认证要求：管理员
- 请求参数：UserQueryRequest（继承分页请求，包含id、userName、userAccount、userProfile、userRole、排序字段与顺序）
- 响应数据：Page<UserVO>（分页封装的脱敏用户列表）

章节来源
- [UserController.java:163-176](file://src/main/java/com/example/aicodemother/controller/UserController.java#L163-L176)
- [UserQueryRequest.java:1-41](file://src/main/java/com/example/aicodemother/model/dto/user/UserQueryRequest.java#L1-L41)
- [UserServiceImpl.java:156-175](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L156-L175)

### 权限与会话管理

#### 会话管理
- 登录成功后，将用户对象写入HTTP会话键值（常量USER_LOGIN_STATE）。
- 获取当前登录用户时，先从会话读取，再从数据库刷新，确保信息最新。
- 登出时移除会话中的登录状态。

章节来源
- [UserServiceImpl.java:114](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L114)
- [UserServiceImpl.java:118-134](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L118-L134)
- [UserServiceImpl.java:179-188](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L179-L188)

#### 权限验证
- 基于注解@AuthCheck与AOP拦截器AuthInterceptor实现。
- 支持指定必须的角色（如管理员），未满足角色将返回无权限错误。
- 对于需要登录但不要求角色的方法，可在控制器中不标注@AuthCheck。

章节来源
- [AuthCheck.java:1-18](file://src/main/java/com/example/aicodemother/annotation/AuthCheck.java#L1-L18)
- [AuthInterceptor.java:1-61](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L1-L61)
- [UserController.java:93](file://src/main/java/com/example/aicodemother/controller/UserController.java#L93)
- [UserController.java:111](file://src/main/java/com/example/aicodemother/controller/UserController.java#L111)
- [UserController.java:133](file://src/main/java/com/example/aicodemother/controller/UserController.java#L133)
- [UserController.java:146](file://src/main/java/com/example/aicodemother/controller/UserController.java#L146)
- [UserController.java:164](file://src/main/java/com/example/aicodemother/controller/UserController.java#L164)

### 数据模型与接口映射

```mermaid
classDiagram
class User {
+Long id
+String userAccount
+String userPassword
+String userName
+String userAvatar
+String userProfile
+String userRole
+LocalDateTime createTime
+LocalDateTime updateTime
+Integer isDelete
}
class LoginUserVO {
+Long id
+String userAccount
+String userName
+String userAvatar
+String userProfile
+String userRole
+LocalDateTime createTime
+LocalDateTime updateTime
}
class UserVO {
+Long id
+String userAccount
+String userName
+String userAvatar
+String userProfile
+String userRole
+LocalDateTime createTime
}
class UserRegisterRequest {
+String userAccount
+String userPassword
+String checkPassword
}
class UserLoginRequest {
+String userAccount
+String userPassword
}
class UserUpdateRequest {
+Long id
+String userName
+String userAvatar
+String userProfile
+String userRole
}
class UserQueryRequest {
+Long id
+String userName
+String userAccount
+String userProfile
+String userRole
}
User <|.. LoginUserVO : "属性映射"
User <|.. UserVO : "属性映射"
UserRegisterRequest --> User : "创建用户"
UserLoginRequest --> User : "登录校验"
UserUpdateRequest --> User : "更新用户"
UserQueryRequest --> User : "查询条件"
```

图表来源
- [User.java:1-102](file://src/main/java/com/example/aicodemother/model/entity/User.java#L1-L102)
- [LoginUserVO.java:1-57](file://src/main/java/com/example/aicodemother/model/vo/LoginUserVO.java#L1-L57)
- [UserVO.java:1-53](file://src/main/java/com/example/aicodemother/model/vo/UserVO.java#L1-L53)
- [UserRegisterRequest.java:1-31](file://src/main/java/com/example/aicodemother/model/dto/user/UserRegisterRequest.java#L1-L31)
- [UserLoginRequest.java:1-28](file://src/main/java/com/example/aicodemother/model/dto/user/UserLoginRequest.java#L1-L28)
- [UserUpdateRequest.java:1-42](file://src/main/java/com/example/aicodemother/model/dto/user/UserUpdateRequest.java#L1-L42)
- [UserQueryRequest.java:1-41](file://src/main/java/com/example/aicodemother/model/dto/user/UserQueryRequest.java#L1-L41)

## 依赖关系分析

```mermaid
graph LR
UC["UserController"] --> US["UserService"]
US --> USI["UserServiceImpl"]
USI --> UM["UserMapper"]
UM --> UE["User实体"]
UC --> DTO["DTO/VO"]
USI --> ER["错误码/异常"]
AOP["AuthInterceptor"] --> UC
```

图表来源
- [UserController.java:1-180](file://src/main/java/com/example/aicodemother/controller/UserController.java#L1-L180)
- [UserService.java:1-94](file://src/main/java/com/example/aicodemother/service/UserService.java#L1-L94)
- [UserServiceImpl.java:1-192](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L1-L192)
- [UserMapper.java:1-15](file://src/main/java/com/example/aicodemother/mapper/UserMapper.java#L1-L15)
- [User.java:1-102](file://src/main/java/com/example/aicodemother/model/entity/User.java#L1-L102)
- [AuthInterceptor.java:1-61](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L1-L61)

## 性能考虑
- 密码加密：采用固定盐值+MD5，简单高效，适合演示与内部系统；生产环境建议升级为更安全的哈希算法（如bcrypt/scrypt）。
- 查询索引：用户表包含唯一索引与用户名索引，有助于提升查询性能。
- 会话存储：基于HTTP会话，适合单实例部署；多实例需共享会话或迁移到令牌方案（JWT）。
- 分页查询：管理员列表接口支持分页与排序，避免一次性加载大量数据。

章节来源
- [UserServiceImpl.java:75-79](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L75-L79)
- [create_table.sql:16-31](file://sql/create_table.sql#L16-L31)

## 故障排查指南
- 常见错误码与含义（参考统一响应与异常体系）：
  - PARAMS_ERROR：参数为空或不合法
  - NOT_LOGIN_ERROR：未登录访问需要登录的接口
  - NO_AUTH_ERROR：无权限访问需要特定角色的接口
  - OPERATION_ERROR：操作失败（如未登录状态下的登出）
  - SYSTEM_ERROR：系统错误（如数据库异常）
- 登录失败排查：
  - 检查账号长度与密码长度
  - 确认密码是否经过固定盐值+MD5处理
  - 核对数据库中是否存在该账号且密码匹配
- 会话问题排查：
  - 确认浏览器Cookie可用
  - 多实例部署时检查会话共享配置
- 权限问题排查：
  - 确认当前登录用户的角色是否满足@AuthCheck.mustRole
  - 检查用户角色字段是否正确设置

章节来源
- [BaseResponse.java:1-33](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L1-L33)
- [ResultUtils.java:1-52](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L1-L52)
- [UserServiceImpl.java:92-116](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L92-L116)
- [UserServiceImpl.java:118-134](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L118-L134)
- [UserServiceImpl.java:178-188](file://src/main/java/com/example/aicodemother/service/impl/UserServiceImpl.java#L178-L188)
- [AuthInterceptor.java:33-57](file://src/main/java/com/example/aicodemother/aop/AuthInterceptor.java#L33-L57)

## 结论
本用户管理API提供了完整的用户生命周期管理能力，结合会话与角色权限控制，满足基础的用户注册、登录、登出与管理员管理需求。建议在生产环境中强化密码安全策略、引入令牌机制与会话共享方案，并完善日志与监控体系。

## 附录

### 统一响应结构
- 字段：
  - code：整型，0表示成功
  - data：泛型，实际响应数据
  - message：字符串，提示信息
- 成功与失败的构造方式参见工具类

章节来源
- [BaseResponse.java:1-33](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L1-L33)
- [ResultUtils.java:16-49](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16-L49)

### 数据库表结构（用户表）
- 关键列：
  - id：主键（雪花ID）
  - userAccount：唯一账号
  - userPassword：密码
  - userName/userAvatar/userProfile：用户信息
  - userRole：角色（默认user）
  - createTime/updateTime/isDelete：时间与逻辑删除标记
- 索引：
  - 唯一索引：uk_userAccount
  - 索引：idx_userName

章节来源
- [create_table.sql:16-31](file://sql/create_table.sql#L16-L31)