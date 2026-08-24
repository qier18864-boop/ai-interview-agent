# 手工真实验证记录

## 环境

- 项目目录：`<project-directory>`
- 启动端口：`8080`
- 模型配置：DeepSeek `deepseek-v4-flash`
- API Key：不写入仓库，通过环境变量注入

## 启动

```powershell
cd <project-directory>
$env:DEEPSEEK_API_KEY="你的 API Key"
.\mvnw.cmd spring-boot:run
```

浏览器访问 `http://localhost:8080`，或使用 IDE 打开 `ai-interview-agent.http`。

## 三个真实场景

### 1. 岗位分析

调用 `POST /api/interview/execute`，使用 `ANALYZE_JOB`，必须提供 `role` 和 `jobDescription`。预期返回 JSON，包含岗位核心要求、匹配项和准备建议。

### 2. 面试题生成

调用 `POST /api/interview/stream`，使用 `GENERATE_QUESTIONS`，必须提供 `role` 和 `jobDescription`。预期响应类型为 `text/event-stream`，页面会逐步显示 5 道面试题。

### 3. 答案点评

调用 `POST /api/interview/execute`，使用 `REVIEW_ANSWER`，必须提供 `role`、`question` 和 `answer`。预期返回 100 分制评分、优点、问题和改进后的回答结构。

## 异常场景

不提供 `jobDescription` 调用 `ANALYZE_JOB`，预期 HTTP 400：

```json
{
  "code": "INVALID_REQUEST",
  "message": "jobDescription 不能为空"
}
```

## 记录表

| 验证项 | 当前状态 | 结果记录 |
|---|---|---|
| `mvnw clean test package` | 已完成 | 5 项自动化测试通过 |
| Spring Boot 上下文加载 | 已完成 | 健康接口测试通过 |
| Tool Calling 规则工具 | 已完成 | `interview_rubric` 单元测试通过 |
| 岗位分析真实模型调用 | 已完成 | DeepSeek HTTP 200，返回 JSON 结果，响应约 2.6 KB |
| 面试题 SSE 真实流式调用 | 已完成 | HTTP 200，`text/event-stream`，收到约 13.7 KB 流式内容 |
| 答案点评真实模型调用 | 已完成 | DeepSeek HTTP 200，返回 JSON 结果，响应约 2.6 KB |
| 缺少岗位描述异常 | 已完成 | HTTP 400，返回 `INVALID_REQUEST` |

## 本次真实验证结论

三个业务场景均已通过 DeepSeek OpenAI 兼容接口验证。SSE 初次验证发现工具消息可能没有文本内容，已在 `InterviewAgentService` 中过滤空消息并重新验证通过。
