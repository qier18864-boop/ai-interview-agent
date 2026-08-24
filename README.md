# AI Interview Agent

一个面向 AI 应用开发 / AI 后端岗位的求职面试助手。项目基于 Spring AI Alibaba 的 React Agent 示例完成场景改造，用 Agent 调用面试评分工具，再生成岗位分析、面试题和答案点评。

## 功能

- 岗位分析：提取岗位核心要求，对比候选人背景并给出准备优先级。
- 面试题生成：按岗位生成基础题、项目深挖题和场景设计题。
- 答案点评：按技术正确性、结构清晰度、项目真实性和岗位相关性评分。
- 工具调用：Agent 在回答前调用 `interview_rubric` 获取任务对应的评分规则。
- 多轮会话：通过 `threadId` 使用 React Agent 的 `MemorySaver` 保存同一线程上下文。
- SSE 流式输出：`/api/interview/stream` 实时返回模型生成内容。
- 输入保护：按任务类型校验必填字段，统一返回可读的错误码和错误信息。

## 技术栈

`Java 17` `Spring Boot 3.5` `Spring AI Alibaba` `React Agent` `Tool Calling` `SSE` `JUnit 5`

## 架构与请求链路

```mermaid
flowchart LR
    UI[浏览器页面] --> C[InterviewController]
    C --> V[参数校验与异常处理]
    V --> S[InterviewAgentService]
    S --> P[任务提示词组装]
    S --> A[ReactAgent]
    A --> T[interview_rubric Tool]
    A --> LLM[DeepSeek ChatModel]
    A --> M[MemorySaver<br/>threadId 上下文]
    A --> OUT[同步结果 / SSE 流]
    OUT --> UI
```

一次请求的执行顺序：

1. 浏览器提交岗位、简历、问题和答案。
2. Controller 先完成基础字段校验，业务层再按任务模式校验字段。
3. Service 生成结构化提示词，并用 `threadId` 创建 Agent 运行配置。
4. React Agent 先调用 `interview_rubric` 获取评价标准，再调用模型生成结果。
5. 同步接口返回 JSON；流式接口把 Agent 的消息转换为 SSE 输出。

## 启动

需要 JDK 17 和一个 DeepSeek API Key。

PowerShell：

```powershell
$env:DEEPSEEK_API_KEY="你的 API Key"
.\mvnw.cmd spring-boot:run
```

也可以参考 `.env.example` 配置环境变量，项目不会把真实密钥写入源码。

也可以在 IDE 中运行 `Application`。

## 接口

### 同步执行

`POST /api/interview/execute`

请求的 `mode` 支持：

- `ANALYZE_JOB`
- `GENERATE_QUESTIONS`
- `REVIEW_ANSWER`

### 流式执行

`POST /api/interview/stream`，响应类型为 `text/event-stream`。

完整请求示例见 [ai-interview-agent.http](./ai-interview-agent.http)。

错误请求会返回类似结果：

```json
{
  "code": "INVALID_REQUEST",
  "message": "jobDescription 不能为空"
}
```

## 项目学习重点

1. `InterviewController` 负责参数校验和同步 / 流式接口。
2. `InterviewAgentService` 负责组装任务提示词和线程配置。
3. `ReactAgent` 负责模型推理与工具调用循环。
4. `InterviewRubricTool` 是自定义 Tool，返回不同面试任务的评价标准。
5. `MemorySaver` 通过 `threadId` 保存多轮对话上下文。

## 测试与验证

```powershell
.\mvnw.cmd clean test package
```

当前自动化验证覆盖：Tool 定义、Tool 输出、Spring Boot 上下文、健康接口、缺少岗位描述和非法任务模式。手工真实模型验证步骤见 [docs/manual-verification.md](./docs/manual-verification.md)，真实响应摘要见 [docs/real-api-evidence.md](./docs/real-api-evidence.md)。

## 已知限制

- `MemorySaver` 只保存进程内上下文，服务重启后会丢失，不等同于数据库持久化。
- 当前没有用户登录、权限控制和限流，定位是可演示的学习项目。
- 模型调用依赖本地 `DEEPSEEK_API_KEY`，通过 OpenAI 兼容接口访问 DeepSeek `deepseek-v4-flash`；没有配置 Key 时只能执行代码测试，不能完成真实 AI 输出验证。

## 说明

本项目基于 Spring AI Alibaba 官方示例学习，并完成了面向 AI 求职场景的业务改造。简历中只描述自己实际完成、测试和能够解释的部分。
