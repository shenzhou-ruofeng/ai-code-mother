## 1. 核心架构
本项目采用 **Spring Boot 全局异常处理 + 自定义业务异常 + 统一响应结构** 的模式。通过 `@RestControllerAdvice` 拦截所有未捕获的异常，将其转换为标准化的 JSON 响应返回给前端。

### 关键组件：
- **ErrorCode (枚举)**: 定义全局统一的错误码（如 `40000` 参数错误, `40100` 未登录）和对应的提示信息。
- **BusinessException (运行时异常)**: 业务逻辑中抛出的核心异常类，携带错误码和详细信息。
- **GlobalExceptionHandler (全局处理器)**: 负责捕获 `BusinessException` 和通用的 `RuntimeException`，并记录日志。
- **BaseResponse (统一响应)**: 所有 API 接口的返回包装类，包含 `code`, `data`, `message` 三个字段。
- **ThrowUtils (工具类)**: 提供静态方法简化条件判断与异常抛出逻辑。

## 2. 错误码定义 (`ErrorCode.java`)
系统使用五位数字作为状态码，前两位代表 HTTP 状态类别，后三位为具体业务标识：
- `0`: 成功 (`SUCCESS`)
- `40000`: 请求参数错误 (`PARAMS_ERROR`)
- `40100`: 未登录 (`NOT_LOGIN_ERROR`)
- `40101`: 无权限 (`NO_AUTH_ERROR`)
- `40300`: 禁止访问 (`FORBIDDEN_ERROR`)
- `40400`: 数据不存在 (`NOT_FOUND_ERROR`)
- `50000`: 系统内部异常 (`SYSTEM_ERROR`)
- `50001`: 操作失败 (`OPERATION_ERROR`)

## 3. 后端开发规范
### 3.1 异常抛出
在 Service 或 Controller 层进行业务校验时，应优先使用 `ThrowUtils` 以保持代码简洁：
```java
// 推荐写法
ThrowUtils.throwIf(StringUtils.isBlank(name), ErrorCode.PARAMS_ERROR, "名称不能为空");
ThrowUtils.throwIf(user == null, ErrorCode.NOT_FOUND_ERROR);

// 复杂逻辑或需要自定义消息时
if (complexCondition) {
    throw new BusinessException(ErrorCode.OPERATION_ERROR, "具体失败原因");
}
```

### 3.2 响应封装
Controller 层必须返回 `BaseResponse<T>` 类型。成功时使用 `ResultUtils.success(data)`，手动返回错误时应依赖全局异常处理，避免在 Controller 中直接构造错误响应。

## 4. 前端错误处理 (`request.ts`)
前端通过 Axios 拦截器统一处理后端返回的错误码：
- **40100 (未登录)**: 自动检测并重定向至登录页，同时提示“请先登录”。
- **其他错误**: 目前主要由各业务组件根据返回的 `code` 和 `message` 自行处理（如使用 `message.error` 提示）。

## 5. 最佳实践建议
1. **严禁吞掉异常**: 在 Service 层捕获异常后，除非有明确的补偿逻辑，否则应继续抛出或转换为 `BusinessException`。
2. **日志记录**: `GlobalExceptionHandler` 已配置日志记录，开发者无需在抛出异常前重复打印错误堆栈，以免日志冗余。
3. **敏感信息保护**: 全局处理器对 `RuntimeException` 统一返回“系统错误”，避免了将底层数据库或框架的详细堆栈信息泄露给前端。