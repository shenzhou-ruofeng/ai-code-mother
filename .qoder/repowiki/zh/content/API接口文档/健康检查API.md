# 健康检查API

<cite>
**本文引用的文件**
- [HealthController.java](file://src/main/java/com/example/aicodemother/controller/HealthController.java)
- [BaseResponse.java](file://src/main/java/com/example/aicodemother/common/BaseResponse.java)
- [ResultUtils.java](file://src/main/java/com/example/aicodemother/common/ResultUtils.java)
- [ErrorCode.java](file://src/main/java/com/example/aicodemother/exception/ErrorCode.java)
- [GlobalExceptionHandler.java](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java)
- [application.yml](file://src/main/resources/application.yml)
- [request.ts](file://ai-code-mother-frontend/src/request.ts)
- [healthController.ts](file://ai-code-mother-frontend/src/api/healthController.ts)
- [接口文档.md](file://ai-code-mother-frontend/接口文档.md)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与可靠性考虑](#性能与可靠性考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向运维团队与自动化系统，系统化说明健康检查API的设计与使用方法，涵盖服务可用性检测、状态监控、负载均衡健康检查以及自动化运维集成。文档基于实际代码实现，明确端点路径、响应格式、状态码含义与最佳实践，并提供常见问题排查与性能监控建议。

## 项目结构
后端采用Spring Boot工程，健康检查端点位于控制器层；前端通过Axios封装的请求模块调用后端接口。整体结构清晰，职责分离明确。

```mermaid
graph TB
FE["前端应用<br/>Vue + Axios"] --> API["健康检查接口<br/>GET /health/"]
API --> CTRL["HealthController<br/>@RestController @RequestMapping('/health')"]
CTRL --> RESP["统一响应模型<br/>BaseResponse<T>"]
RESP --> UTIL["响应工具类<br/>ResultUtils.success(data)"]
CTRL --> EXC["全局异常处理<br/>GlobalExceptionHandler"]
```

图表来源
- [HealthController.java:1-18](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L1-L18)
- [BaseResponse.java:1-33](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L1-L33)
- [ResultUtils.java:1-52](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L1-L52)
- [GlobalExceptionHandler.java:1-27](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L1-L27)
- [request.ts:1-48](file://ai-code-mother-frontend/src/request.ts#L1-L48)
- [healthController.ts:1-12](file://ai-code-mother-frontend/src/api/healthController.ts#L1-L12)

章节来源
- [HealthController.java:1-18](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L1-L18)
- [application.yml:1-4](file://src/main/resources/application.yml#L1-L4)
- [request.ts:1-48](file://ai-code-mother-frontend/src/request.ts#L1-L48)
- [healthController.ts:1-12](file://ai-code-mother-frontend/src/api/healthController.ts#L1-L12)

## 核心组件
- 健康检查控制器：提供只读、无副作用的健康检查端点，返回统一响应模型。
- 统一响应模型：定义通用的响应结构，便于前端与自动化系统解析。
- 响应工具类：提供成功与失败的便捷构造方法，确保响应一致性。
- 全局异常处理：捕获业务异常与运行时异常，转换为标准响应格式。
- 前端请求封装：Axios实例配置基础URL、超时与凭证，统一拦截处理。

章节来源
- [HealthController.java:12-16](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L12-L16)
- [BaseResponse.java:10-31](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L10-L31)
- [ResultUtils.java:16-18](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16-L18)
- [GlobalExceptionHandler.java:15-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L15-L25)
- [request.ts:5-9](file://ai-code-mother-frontend/src/request.ts#L5-L9)

## 架构总览
健康检查端点遵循REST风格，使用GET方法访问，返回统一响应体。前端通过封装的请求函数发起调用，后端控制器直接返回“OK”字符串，经工具类包装为标准响应。

```mermaid
sequenceDiagram
participant Client as "客户端/监控系统"
participant Front as "前端请求封装<br/>request.ts"
participant API as "健康检查接口<br/>/health/"
participant Ctrl as "HealthController"
participant Util as "ResultUtils"
participant Model as "BaseResponse"
Client->>Front : 调用 healthCheck()
Front->>API : GET /health/
API->>Ctrl : 路由到 healthCheck()
Ctrl->>Util : success("OK")
Util->>Model : 构造响应对象
Model-->>Front : 返回统一响应
Front-->>Client : 解析响应
```

图表来源
- [healthController.ts:6-11](file://ai-code-mother-frontend/src/api/healthController.ts#L6-L11)
- [request.ts:5-9](file://ai-code-mother-frontend/src/request.ts#L5-L9)
- [HealthController.java:14-16](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L14-L16)
- [ResultUtils.java:16-18](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16-L18)
- [BaseResponse.java:18-22](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L18-L22)

## 详细组件分析

### 健康检查端点
- 端点路径：/health/
- 方法：GET
- 功能：返回服务可用性状态，当前实现为“OK”
- 响应：统一响应模型，code为0表示成功，data为“OK”，message为空或“ok”

```mermaid
flowchart TD
Start(["请求进入"]) --> Route["匹配路由 /health/"]
Route --> Handler["调用 healthCheck()"]
Handler --> Build["ResultUtils.success('OK')"]
Build --> Wrap["BaseResponse 封装"]
Wrap --> Send["返回响应"]
Send --> End(["结束"])
```

图表来源
- [HealthController.java:12-16](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L12-L16)
- [ResultUtils.java:16-18](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16-L18)
- [BaseResponse.java:18-22](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L18-L22)

章节来源
- [HealthController.java:12-16](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L12-L16)
- [healthController.ts:6-11](file://ai-code-mother-frontend/src/api/healthController.ts#L6-L11)
- [request.ts:5-9](file://ai-code-mother-frontend/src/request.ts#L5-L9)

### 统一响应模型与工具类
- BaseResponse：包含code、data、message字段，用于承载所有接口的标准响应。
- ResultUtils：提供success(data)等静态方法，简化响应构造。
- ErrorCode：定义标准错误码枚举，便于前后端约定。

```mermaid
classDiagram
class BaseResponse {
+int code
+T data
+String message
}
class ResultUtils {
+success(data) BaseResponse
+error(errorCode) BaseResponse
+error(code, message) BaseResponse
}
class ErrorCode {
+int code
+String message
}
ResultUtils --> BaseResponse : "构造响应"
BaseResponse --> ErrorCode : "可承载错误码"
```

图表来源
- [BaseResponse.java:10-31](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L10-L31)
- [ResultUtils.java:16-18](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16-L18)
- [ErrorCode.java:6-32](file://src/main/java/com/example/aicodemother/exception/ErrorCode.java#L6-L32)

章节来源
- [BaseResponse.java:10-31](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L10-L31)
- [ResultUtils.java:16-18](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16-L18)
- [ErrorCode.java:6-32](file://src/main/java/com/example/aicodemother/exception/ErrorCode.java#L6-L32)

### 前端调用流程
- 前端通过封装的request.ts创建Axios实例，设置基础URL、超时与凭证。
- 健康检查函数healthCheck.ts仅负责发起GET请求至/health/。
- 响应在request.ts中被统一拦截处理，便于后续扩展。

```mermaid
sequenceDiagram
participant FE as "前端模块<br/>healthController.ts"
participant AX as "Axios实例<br/>request.ts"
participant BE as "后端接口<br/>/health/"
FE->>AX : GET /health/
AX->>BE : 发起HTTP请求
BE-->>AX : 返回统一响应
AX-->>FE : 返回响应数据
```

图表来源
- [healthController.ts:6-11](file://ai-code-mother-frontend/src/api/healthController.ts#L6-L11)
- [request.ts:5-9](file://ai-code-mother-frontend/src/request.ts#L5-L9)

章节来源
- [healthController.ts:6-11](file://ai-code-mother-frontend/src/api/healthController.ts#L6-L11)
- [request.ts:5-9](file://ai-code-mother-frontend/src/request.ts#L5-L9)

## 依赖关系分析
- 控制器依赖响应工具类与统一响应模型，保证返回格式一致。
- 全局异常处理器与错误码配合，确保异常场景也能返回标准响应。
- 前端请求封装与后端基础URL耦合，便于集中配置与切换环境。

```mermaid
graph LR
CTRL["HealthController"] --> UTIL["ResultUtils"]
UTIL --> MODEL["BaseResponse"]
CTRL --> EXC["GlobalExceptionHandler"]
EXC --> ERR["ErrorCode"]
FE["healthController.ts"] --> REQ["request.ts"]
REQ --> BASE["基础URL: http://localhost:8123/api"]
```

图表来源
- [HealthController.java:14-16](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L14-L16)
- [ResultUtils.java:16-18](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16-L18)
- [BaseResponse.java:18-22](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L18-L22)
- [GlobalExceptionHandler.java:15-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L15-L25)
- [ErrorCode.java:6-32](file://src/main/java/com/example/aicodemother/exception/ErrorCode.java#L6-L32)
- [healthController.ts:6-11](file://ai-code-mother-frontend/src/api/healthController.ts#L6-L11)
- [request.ts:5-9](file://ai-code-mother-frontend/src/request.ts#L5-L9)

章节来源
- [HealthController.java:14-16](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L14-L16)
- [ResultUtils.java:16-18](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16-L18)
- [BaseResponse.java:18-22](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L18-L22)
- [GlobalExceptionHandler.java:15-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L15-L25)
- [ErrorCode.java:6-32](file://src/main/java/com/example/aicodemother/exception/ErrorCode.java#L6-L32)
- [healthController.ts:6-11](file://ai-code-mother-frontend/src/api/healthController.ts#L6-L11)
- [request.ts:5-9](file://ai-code-mother-frontend/src/request.ts#L5-L9)

## 性能与可靠性考虑
- 健康检查端点为只读、无副作用，适合高频探测，但当前实现不包含数据库连接、外部服务连通性等深度检查。
- 建议：
  - 在生产环境增加更全面的健康检查（如数据库连通性、缓存可用性、关键外部服务探活），以提升监控准确性。
  - 配置合理的探测间隔与超时时间，避免对服务造成不必要的压力。
  - 对于高可用部署，结合负载均衡器的健康检查机制，确保流量仅导向健康节点。
  - 使用统一的响应格式与错误码，便于自动化系统快速识别服务状态。

[本节为通用指导，无需引用具体文件]

## 故障排查指南
- 常见问题
  - 端点无法访问：确认基础URL与后端端口配置是否正确；检查网络连通性与防火墙策略。
  - 响应异常：若出现非2xx状态码，需查看全局异常处理器是否捕获到异常并返回标准错误响应。
  - 前端拦截逻辑：当响应中code为特定值时，前端会触发登录跳转逻辑，需确认认证状态。
- 排查步骤
  - 使用curl或浏览器直接访问/health/，观察响应结构与状态码。
  - 检查后端日志，定位异常是否被全局异常处理器捕获。
  - 核对前端Axios实例的基础URL与超时设置，确保请求可达。
- 参考响应与状态
  - 成功响应：code为0，data为“OK”，message为空或“ok”。
  - 前端文档中的响应状态与参数定义可作为参考。

章节来源
- [GlobalExceptionHandler.java:15-25](file://src/main/java/com/example/aicodemother/exception/GlobalExceptionHandler.java#L15-L25)
- [request.ts:24-39](file://ai-code-mother-frontend/src/request.ts#L24-L39)
- [接口文档.md:2005-2027](file://ai-code-mother-frontend/接口文档.md#L2005-L2027)

## 结论
健康检查API提供了简洁可靠的可用性检测能力，统一的响应模型与错误码约定便于运维与自动化系统集成。建议在生产环境中扩展更深入的健康检查维度，并结合负载均衡与监控平台，构建完善的可观测性体系。

[本节为总结，无需引用具体文件]

## 附录

### 接口定义与使用
- 端点：GET /health/
- 响应格式：统一响应模型
  - 字段：code（整数）、data（字符串）、message（字符串）
  - 成功示例：code为0，data为“OK”，message为空或“ok”
- 状态码说明
  - 200：接口正常返回，code为0表示成功
  - 其他：由全局异常处理器转换为标准错误响应

章节来源
- [HealthController.java:12-16](file://src/main/java/com/example/aicodemother/controller/HealthController.java#L12-L16)
- [BaseResponse.java:12-16](file://src/main/java/com/example/aicodemother/common/BaseResponse.java#L12-L16)
- [ResultUtils.java:16-18](file://src/main/java/com/example/aicodemother/common/ResultUtils.java#L16-L18)
- [接口文档.md:2005-2027](file://ai-code-mother-frontend/接口文档.md#L2005-L2027)

### 自动化运维集成建议
- 负载均衡健康检查：使用GET /health/作为探针端点，结合响应码与响应体判断节点健康。
- 监控告警：将健康检查结果纳入监控系统，设置阈值与告警规则。
- 容器编排：在Kubernetes等平台配置liveness/readiness探针，指向/health/端点。
- 日志与追踪：结合后端日志与全局异常处理器，定位异常根因。

[本节为通用指导，无需引用具体文件]