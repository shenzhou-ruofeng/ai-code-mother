# AI集成架构

<cite>
**本文档引用的文件**
- [AiCodeGeneratorService.java](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorService.java)
- [AiCodeGeneratorServiceFactory.java](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorServiceFactory.java)
- [AiCodeGeneratorFacade.java](file://src/main/java/com/example/aicodemother/core/AiCodeGeneratorFacade.java)
- [HtmlCodeResult.java](file://src/main/java/com/example/aicodemother/ai/model/HtmlCodeResult.java)
- [MultiFileCodeResult.java](file://src/main/java/com/example/aicodemother/ai/model/MultiFileCodeResult.java)
- [CodeParserExecutor.java](file://src/main/java/com/example/aicodemother/core/parser/CodeParserExecutor.java)
- [CodeFileSaverExecutor.java](file://src/main/java/com/example/aicodemother/core/saver/CodeFileSaverExecutor.java)
- [CodeGenTypeEnum.java](file://src/main/java/com/example/aicodemother/model/enums/CodeGenTypeEnum.java)
- [application.yml](file://src/main/resources/application.yml)
- [pom.xml](file://pom.xml)
- [AppController.java](file://src/main/java/com/example/aicodemother/controller/AppController.java)
- [AppService.java](file://src/main/java/com/example/aicodemother/service/AppService.java)
- [AiCodeGeneratorServiceTest.java](file://src/test/java/com/example/aicodemother/ai/AiCodeGeneratorServiceTest.java)
- [codegen-html-system-prompt.txt](file://src/main/resources/prompt/codegen-html-system-prompt.txt)
- [codegen-multi-file-system-prompt.txt](file://src/main/resources/prompt/codegen-multi-file-system-prompt.txt)
</cite>

## 目录
1. [引言](#引言)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 引言
本文件面向AI代码生成系统的架构设计与集成模式，重点阐述以下主题：
- 工厂模式在AiCodeGeneratorServiceFactory中的应用，如何动态创建和管理不同类型的AI服务实例；
- AI服务接口的设计理念，包括generateHtmlCodeStream与generateMultiFileCodeStream等核心方法的抽象设计；
- AI服务与传统业务逻辑的解耦机制，通过接口隔离实现AI服务的可替换性与扩展性；
- 提供AI服务架构图、工厂模式实现与扩展机制说明。

## 项目结构
后端采用Spring Boot三层结构：控制层负责HTTP/SSE接入，服务层编排业务流程，核心层封装AI生成、解析与保存的组合逻辑；AI接口与工厂位于ai包，外观类位于core包，模型位于ai.model，解析与保存执行器位于core.parser与core.saver，枚举类型位于model.enums，系统提示词位于resources/prompt。

```mermaid
graph TB
subgraph "控制层"
AC["AppController<br/>SSE流式接口"]
end
subgraph "服务层"
AS["AppService<br/>接口"]
end
subgraph "核心层"
F["AiCodeGeneratorFacade<br/>外观类"]
P["CodeParserExecutor<br/>解析执行器"]
S["CodeFileSaverExecutor<br/>保存执行器"]
end
subgraph "AI层"
IF["AiCodeGeneratorService<br/>AI服务接口"]
FAC["AiCodeGeneratorServiceFactory<br/>工厂Bean"]
R_HTML["HtmlCodeResult"]
R_MF["MultiFileCodeResult"]
end
subgraph "资源"
PROMPT_HTML["codegen-html-system-prompt.txt"]
PROMPT_MF["codegen-multi-file-system-prompt.txt"]
end
AC --> AS
AS --> F
F --> IF
FAC --> IF
IF --> R_HTML
IF --> R_MF
F --> P
F --> S
IF -. 使用提示词 .-> PROMPT_HTML
IF -. 使用提示词 .-> PROMPT_MF
```

图表来源
- [AppController.java:54-79](file://src/main/java/com/example/aicodemother/controller/AppController.java#L54-L79)
- [AppService.java:32](file://src/main/java/com/example/aicodemother/service/AppService.java#L32)
- [AiCodeGeneratorFacade.java:36-82](file://src/main/java/com/example/aicodemother/core/AiCodeGeneratorFacade.java#L36-L82)
- [AiCodeGeneratorService.java:8-41](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorService.java#L8-L41)
- [AiCodeGeneratorServiceFactory.java:26-32](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorServiceFactory.java#L26-L32)
- [HtmlCodeResult.java:12-23](file://src/main/java/com/example/aicodemother/ai/model/HtmlCodeResult.java#L12-L23)
- [MultiFileCodeResult.java:10-31](file://src/main/java/com/example/aicodemother/ai/model/MultiFileCodeResult.java#L10-L31)
- [codegen-html-system-prompt.txt:1-19](file://src/main/resources/prompt/codegen-html-system-prompt.txt#L1-L19)
- [codegen-multi-file-system-prompt.txt:1-27](file://src/main/resources/prompt/codegen-multi-file-system-prompt.txt#L1-L27)

章节来源
- [application.yml:1-4](file://src/main/resources/application.yml#L1-L4)
- [pom.xml:32-98](file://pom.xml#L32-L98)

## 核心组件
- AI服务接口AiCodeGeneratorService：定义同步与流式两类生成能力，分别针对HTML与多文件场景，使用LangChain4j注解注入系统提示词。
- 工厂AiCodeGeneratorServiceFactory：基于Spring配置类，通过AiServices.builder装配ChatModel与StreamingChatModel，统一暴露AiCodeGeneratorService Bean。
- 外观类AiCodeGeneratorFacade：对外提供统一入口，按生成类型路由至对应生成方法，并在流式场景中聚合片段、解析与保存。
- 结果模型HtmlCodeResult与MultiFileCodeResult：封装生成结果的数据结构。
- 解析与保存执行器：根据生成类型选择对应的解析器与保存模板，完成结构化结果与文件落盘。
- 枚举CodeGenTypeEnum：统一管理生成类型，支撑外观类的分支调度。

章节来源
- [AiCodeGeneratorService.java:8-41](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorService.java#L8-L41)
- [AiCodeGeneratorServiceFactory.java:13-33](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorServiceFactory.java#L13-L33)
- [AiCodeGeneratorFacade.java:24-114](file://src/main/java/com/example/aicodemother/core/AiCodeGeneratorFacade.java#L24-L114)
- [HtmlCodeResult.java:10-24](file://src/main/java/com/example/aicodemother/ai/model/HtmlCodeResult.java#L10-L24)
- [MultiFileCodeResult.java:8-31](file://src/main/java/com/example/aicodemother/ai/model/MultiFileCodeResult.java#L8-L31)
- [CodeParserExecutor.java:14-36](file://src/main/java/com/example/aicodemother/core/parser/CodeParserExecutor.java#L14-L36)
- [CodeFileSaverExecutor.java:17-40](file://src/main/java/com/example/aicodemother/core/saver/CodeFileSaverExecutor.java#L17-L40)
- [CodeGenTypeEnum.java:10-42](file://src/main/java/com/example/aicodemother/model/enums/CodeGenTypeEnum.java#L10-L42)

## 架构总览
系统采用“接口隔离 + 外观门面 + 工厂装配”的架构模式，实现AI服务与业务逻辑的解耦与可替换性。控制层通过SSE将流式生成结果实时推送给前端，外观类负责生成、解析与保存的编排，工厂负责AI服务实例的创建与注入。

```mermaid
classDiagram
class AiCodeGeneratorService {
+generateHtmlCode(userMessage) HtmlCodeResult
+generateMultiFileCode(userMessage) MultiFileCodeResult
+generateHtmlCodeStream(userMessage) Flux~String~
+generateMultiFileCodeStream(userMessage) Flux~String~
}
class AiCodeGeneratorServiceFactory {
+aiCodeGeneratorService() AiCodeGeneratorService
}
class AiCodeGeneratorFacade {
+generateAndSaveCodeStream(userMessage, type, appId) Flux~String~
+generateAndSaveCode(userMessage, type, appId) File
-processCodeStream(stream, type, appId) Flux~String~
}
class CodeParserExecutor {
+executeParser(codeContent, type) Object
}
class CodeFileSaverExecutor {
+executeSaver(result, type, appId) File
}
class HtmlCodeResult {
+htmlCode : String
+description : String
}
class MultiFileCodeResult {
+htmlCode : String
+cssCode : String
+jsCode : String
+description : String
}
AiCodeGeneratorServiceFactory --> AiCodeGeneratorService : "创建并装配"
AiCodeGeneratorFacade --> AiCodeGeneratorService : "依赖接口"
AiCodeGeneratorFacade --> CodeParserExecutor : "解析"
AiCodeGeneratorFacade --> CodeFileSaverExecutor : "保存"
AiCodeGeneratorService --> HtmlCodeResult : "返回"
AiCodeGeneratorService --> MultiFileCodeResult : "返回"
```

图表来源
- [AiCodeGeneratorService.java:8-41](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorService.java#L8-L41)
- [AiCodeGeneratorServiceFactory.java:26-32](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorServiceFactory.java#L26-L32)
- [AiCodeGeneratorFacade.java:26-112](file://src/main/java/com/example/aicodemother/core/AiCodeGeneratorFacade.java#L26-L112)
- [CodeParserExecutor.java:27-33](file://src/main/java/com/example/aicodemother/core/parser/CodeParserExecutor.java#L27-L33)
- [CodeFileSaverExecutor.java:31-37](file://src/main/java/com/example/aicodemother/core/saver/CodeFileSaverExecutor.java#L31-L37)
- [HtmlCodeResult.java:12-23](file://src/main/java/com/example/aicodemother/ai/model/HtmlCodeResult.java#L12-L23)
- [MultiFileCodeResult.java:10-31](file://src/main/java/com/example/aicodemother/ai/model/MultiFileCodeResult.java#L10-L31)

## 详细组件分析

### 工厂模式与动态实例管理
- 工厂职责：通过Spring配置类AiCodeGeneratorServiceFactory，使用AiServices.builder将ChatModel与StreamingChatModel注入到AiCodeGeneratorService接口实现中，统一暴露Bean。
- 动态性：LangChain4j的AiServices会基于接口方法签名与注解生成代理实现，工厂仅负责装配模型实例，便于替换底层模型提供商。
- 可扩展性：新增AI服务类型只需新增接口方法与对应提示词资源，工厂保持不变；或通过扩展配置类提供新的Bean以实现多实现切换。

```mermaid
sequenceDiagram
participant C as "容器"
participant F as "AiCodeGeneratorServiceFactory"
participant Svc as "AiCodeGeneratorService(代理)"
participant M as "ChatModel/StreamingChatModel"
C->>F : 初始化配置类
F->>Svc : builder(AiCodeGeneratorService).chatModel(M).streamingChatModel(M)
Svc-->>C : 注册为Bean
C-->>M : 注入模型实例
```

图表来源
- [AiCodeGeneratorServiceFactory.java:26-32](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorServiceFactory.java#L26-L32)

章节来源
- [AiCodeGeneratorServiceFactory.java:13-33](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorServiceFactory.java#L13-L33)

### AI服务接口抽象设计
- 方法族设计：
  - 同步生成：generateHtmlCode、generateMultiFileCode，返回结构化结果对象；
  - 流式生成：generateHtmlCodeStream、generateMultiFileCodeStream，返回Flux<String>，适配SSE推送。
- 注解驱动：通过@SystemMessage(fromResource=...)绑定系统提示词资源，确保提示词与接口解耦。
- 类型隔离：HTML与多文件结果模型分离，便于后续扩展更多生成类型。

```mermaid
flowchart TD
Start(["进入接口方法"]) --> Type{"生成类型？"}
Type --> |HTML| SyncHtml["generateHtmlCode<br/>返回HtmlCodeResult"]
Type --> |多文件| SyncMF["generateMultiFileCode<br/>返回MultiFileCodeResult"]
Type --> |HTML流式| StreamHtml["generateHtmlCodeStream<br/>返回Flux<String>"]
Type --> |多文件流式| StreamMF["generateMultiFileCodeStream<br/>返回Flux<String>"]
SyncHtml --> End(["返回结果"])
SyncMF --> End
StreamHtml --> End
StreamMF --> End
```

图表来源
- [AiCodeGeneratorService.java:14-39](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorService.java#L14-L39)
- [codegen-html-system-prompt.txt:1-19](file://src/main/resources/prompt/codegen-html-system-prompt.txt#L1-L19)
- [codegen-multi-file-system-prompt.txt:1-27](file://src/main/resources/prompt/codegen-multi-file-system-prompt.txt#L1-L27)

章节来源
- [AiCodeGeneratorService.java:8-41](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorService.java#L8-L41)

### 外观类编排与流式处理
- 统一入口：generateAndSaveCode与generateAndSaveCodeStream根据CodeGenTypeEnum进行分支，调用对应AI服务方法。
- 流式处理：processCodeStream在doOnNext中累积片段，在doOnComplete中触发解析与保存，保证SSE实时返回与最终落盘的一致性。
- 错误处理：外观类对外抛出业务异常，内部捕获并记录日志，避免中断SSE流。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "AppController"
participant Svc as "AppService"
participant Facade as "AiCodeGeneratorFacade"
participant AI as "AiCodeGeneratorService"
participant Parser as "CodeParserExecutor"
participant Saver as "CodeFileSaverExecutor"
Client->>Ctrl : GET /app/chat/gen/code?appId&userMessage
Ctrl->>Svc : chatToGenCode(appId, userMessage, user)
Svc->>Facade : generateAndSaveCodeStream(...)
Facade->>AI : generateHtmlCodeStream(...) 或 generateMultiFileCodeStream(...)
AI-->>Facade : Flux<String> 片段
Facade->>Facade : doOnNext累积片段
AI-->>Facade : onComplete
Facade->>Parser : executeParser(累积结果, 类型)
Parser-->>Facade : 结构化结果
Facade->>Saver : executeSaver(结构化结果, 类型, appId)
Saver-->>Facade : 保存目录
Facade-->>Ctrl : Flux<ServerSentEvent<String>>
Ctrl-->>Client : SSE流
```

图表来源
- [AppController.java:54-79](file://src/main/java/com/example/aicodemother/controller/AppController.java#L54-L79)
- [AppService.java:32](file://src/main/java/com/example/aicodemother/service/AppService.java#L32)
- [AiCodeGeneratorFacade.java:36-112](file://src/main/java/com/example/aicodemother/core/AiCodeGeneratorFacade.java#L36-L112)
- [CodeParserExecutor.java:27-33](file://src/main/java/com/example/aicodemother/core/parser/CodeParserExecutor.java#L27-L33)
- [CodeFileSaverExecutor.java:31-37](file://src/main/java/com/example/aicodemother/core/saver/CodeFileSaverExecutor.java#L31-L37)

章节来源
- [AiCodeGeneratorFacade.java:24-114](file://src/main/java/com/example/aicodemother/core/AiCodeGeneratorFacade.java#L24-L114)

### 解析与保存执行器
- 解析执行器：根据类型选择HtmlCodeParser或MultiFileCodeParser，将原始代码内容转换为结构化结果对象。
- 保存执行器：根据类型选择HtmlCodeFileSaverTemplate或MultiFileCodeFileSaverTemplate，将结构化结果写入文件系统并返回保存目录。

```mermaid
flowchart TD
A["输入代码内容"] --> B{"生成类型？"}
B --> |HTML| P1["HtmlCodeParser.parseCode"]
B --> |多文件| P2["MultiFileCodeParser.parseCode"]
P1 --> R1["HtmlCodeResult"]
P2 --> R2["MultiFileCodeResult"]
R1 --> S1["HtmlCodeFileSaverTemplate.saveCode"]
R2 --> S2["MultiFileCodeFileSaverTemplate.saveCode"]
S1 --> D["返回保存目录"]
S2 --> D
```

图表来源
- [CodeParserExecutor.java:27-33](file://src/main/java/com/example/aicodemother/core/parser/CodeParserExecutor.java#L27-L33)
- [CodeFileSaverExecutor.java:31-37](file://src/main/java/com/example/aicodemother/core/saver/CodeFileSaverExecutor.java#L31-L37)

章节来源
- [CodeParserExecutor.java:14-36](file://src/main/java/com/example/aicodemother/core/parser/CodeParserExecutor.java#L14-L36)
- [CodeFileSaverExecutor.java:17-40](file://src/main/java/com/example/aicodemother/core/saver/CodeFileSaverExecutor.java#L17-L40)

### 接口隔离与可替换性
- 接口隔离：AiCodeGeneratorService仅定义生成相关契约，不包含解析与保存细节，降低耦合度；
- 可替换性：通过工厂装配不同的ChatModel/StreamingChatModel即可替换AI后端；新增生成类型只需扩展接口与执行器；
- 可扩展性：新增提示词资源与对应结果模型，无需改动外观类与控制器。

章节来源
- [AiCodeGeneratorService.java:8-41](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorService.java#L8-L41)
- [AiCodeGeneratorServiceFactory.java:26-32](file://src/main/java/com/example/aicodemother/ai/AiCodeGeneratorServiceFactory.java#L26-L32)
- [HtmlCodeResult.java:10-24](file://src/main/java/com/example/aicodemother/ai/model/HtmlCodeResult.java#L10-L24)
- [MultiFileCodeResult.java:8-31](file://src/main/java/com/example/aicodemother/ai/model/MultiFileCodeResult.java#L8-L31)

## 依赖关系分析
- Spring Boot与LangChain4j：通过OpenAI Starter与Reactor适配，支持流式响应与响应式编程；
- MyBatis-Flex：持久层框架，配合示例服务接口；
- Lombok：简化模型与服务类的样板代码；
- Knife4j：OpenAPI文档增强。

```mermaid
graph LR
POM["pom.xml 依赖声明"] --> SB["spring-boot-starter-web"]
POM --> LC["langchain4j + langchain4j-open-ai-spring-boot-starter"]
POM --> REACTOR["langchain4j-reactor"]
POM --> MBF["mybatis-flex-spring-boot3-starter"]
POM --> LOMBOK["lombok"]
POM --> HIKARI["HikariCP"]
POM --> HUTOOL["hutool-all"]
POM --> K4J["knife4j-openapi3-jakarta-spring-boot-starter"]
```

图表来源
- [pom.xml:32-98](file://pom.xml#L32-L98)

章节来源
- [pom.xml:32-98](file://pom.xml#L32-L98)

## 性能考虑
- 流式生成与SSE：利用Flux与ServerSentEvent实现实时增量返回，减少前端等待时间；
- 聚合策略：外观类在流式完成后一次性解析与保存，避免频繁IO；
- 并发与线程：LangChain4j与Reactor默认线程模型需结合实际QPS评估，必要时调整线程池与背压策略；
- 缓存与提示词：提示词资源建议缓存加载，避免重复读取。

## 故障排查指南
- 生成类型为空：外观类在入口处校验类型并抛出业务异常，检查调用方传参；
- 不支持的生成类型：枚举匹配失败或类型未覆盖，检查CodeGenTypeEnum与分支逻辑；
- 保存失败：外观类捕获异常并记录日志，检查文件权限与保存路径；
- 单元测试验证：通过AiCodeGeneratorServiceTest验证接口可用性与返回非空。

章节来源
- [AiCodeGeneratorFacade.java:36-54](file://src/main/java/com/example/aicodemother/core/AiCodeGeneratorFacade.java#L36-L54)
- [AiCodeGeneratorServiceTest.java:16-26](file://src/test/java/com/example/aicodemother/ai/AiCodeGeneratorServiceTest.java#L16-L26)

## 结论
该系统通过接口隔离、外观门面与工厂装配实现了AI服务与业务逻辑的高内聚低耦合，具备良好的可替换性与扩展性。工厂模式确保了AI服务实例的统一创建与注入，接口抽象兼顾同步与流式两种场景，外观类承担编排职责，解析与保存执行器进一步解耦生成结果的落地过程。整体架构适合在多模型、多提示词、多生成类型的演进中持续扩展。

## 附录
- 控制层SSE接口：AppController提供/text-event-stream的流式输出，包装为ServerSentEvent；
- 服务层接口：AppService定义chatToGenCode方法，作为外观类的上游；
- 测试用例：AiCodeGeneratorServiceTest验证HTML与多文件生成接口的基本可用性。

章节来源
- [AppController.java:54-79](file://src/main/java/com/example/aicodemother/controller/AppController.java#L54-L79)
- [AppService.java:32](file://src/main/java/com/example/aicodemother/service/AppService.java#L32)
- [AiCodeGeneratorServiceTest.java:16-26](file://src/test/java/com/example/aicodemother/ai/AiCodeGeneratorServiceTest.java#L16-L26)