# DeepSeek Real API Verification Summary

Verification date: 2026-08-24

Method: inject `DEEPSEEK_API_KEY` as a temporary environment variable, start the packaged JAR, run the requests, and stop the service afterwards. No real key is stored in the source code or documentation.

## Result Summary

| Scenario | HTTP | Content-Type | Result |
|---|---:|---|---|
| Job analysis | 200 | `application/json` | Returned `threadId`, `mode`, and `result`; the result started with a job-analysis report |
| Interview question generation | 200 | `text/event-stream` | Received approximately 13.7 KB of streamed content, including five questions and focus areas |
| Answer review | 200 | `application/json` | Returned `threadId`, `mode`, and `result`, including a scorecard and improvement suggestions |
| Missing job description | 400 | `application/json` | `INVALID_REQUEST / jobDescription must not be blank` |

## Sanitized Response Excerpts

Job analysis:

```text
{"threadId":"manual-analyze-20260824-r2","mode":"ANALYZE_JOB","result":"# Job Analysis Report: AI Backend Development Intern..."}
```

Beginning of an SSE response:

```text
data:Evaluation
data:criteria
data:retrieved
...
```

Answer review:

```text
{"threadId":"manual-review-20260824-r2","mode":"REVIEW_ANSWER","result":"The evaluation criteria have been retrieved... Overall score: 62 / 100..."}
```

Error response:

```json
{"code":"INVALID_REQUEST","message":"jobDescription must not be blank"}
```

## Integration Issue Fixed

The first SSE request returned HTTP 500 because the agent stream contained tool messages without text content. Directly applying `map(Message::getText)` produced a Reactor null-value error. The implementation now filters messages with empty text; a subsequent request returned HTTP 200 and completed the streaming verification.
