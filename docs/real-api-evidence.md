# DeepSeek 真实接口验证摘要

验证时间：2026-08-24

验证方式：临时环境变量注入 `DEEPSEEK_API_KEY`，启动打包后的 JAR，验证完成后关闭服务。项目源码和文档没有保存真实 Key。

## 结果摘要

| 场景 | HTTP | Content-Type | 结果 |
|---|---:|---|---|
| 岗位分析 | 200 | `application/json` | 返回 `threadId`、`mode` 和 `result`，结果以岗位分析报告开头 |
| 面试题生成 | 200 | `text/event-stream` | 收到约 13.7 KB 流式内容，包含“5 道面试题”和考察点 |
| 答案点评 | 200 | `application/json` | 返回 `threadId`、`mode` 和 `result`，包含评分表和改进建议 |
| 缺少岗位描述 | 400 | `application/json` | `INVALID_REQUEST / jobDescription 不能为空` |

## 脱敏响应片段

岗位分析：

```text
{"threadId":"manual-analyze-20260824-r2","mode":"ANALYZE_JOB","result":"# 岗位分析报告：AI 后端开发实习生..."}
```

SSE 流式开头：

```text
data:已
data:获取
data:出
data:题
data:标准
...
```

答案点评：

```text
{"threadId":"manual-review-20260824-r2","mode":"REVIEW_ANSWER","result":"已获取本任务的评价标准...总体评分：62 / 100..."}
```

异常响应：

```json
{"code":"INVALID_REQUEST","message":"jobDescription 不能为空"}
```

## 集成问题修复

首次 SSE 调用返回 500，原因是 Agent 流中包含没有文本内容的工具消息，直接执行 `map(Message::getText)` 会产生 Reactor 空值异常。已改为过滤空文本消息，重新调用后 SSE 返回 200 并完成流式输出验证。
