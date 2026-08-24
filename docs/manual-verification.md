# Manual Real-Model Verification Record

## Environment

- Project directory: `<project-directory>`
- Service port: `8080`
- Model: DeepSeek `deepseek-v4-flash`
- API key: injected through an environment variable and never stored in the repository

## Start the Service

```powershell
cd <project-directory>
$env:DEEPSEEK_API_KEY="your-api-key"
.\mvnw.cmd spring-boot:run
```

Open `http://localhost:8080` in a browser, or execute requests from `ai-interview-agent.http` in an IDE.

## Three Real-Model Scenarios

### 1. Job Analysis

Call `POST /api/interview/execute` with `ANALYZE_JOB`. The request must include `role` and `jobDescription`. The expected JSON result contains core job requirements, matching candidate experience, and preparation recommendations.

### 2. Interview Question Generation

Call `POST /api/interview/stream` with `GENERATE_QUESTIONS`. The request must include `role` and `jobDescription`. The expected response type is `text/event-stream`; the page incrementally renders five interview questions.

### 3. Answer Review

Call `POST /api/interview/execute` with `REVIEW_ANSWER`. The request must include `role`, `question`, and `answer`. The expected result includes a score out of 100, strengths, weaknesses, and an improved answer structure.

## Error Scenario

Call `ANALYZE_JOB` without `jobDescription`. The expected result is HTTP 400:

```json
{
  "code": "INVALID_REQUEST",
  "message": "jobDescription must not be blank"
}
```

## Verification Matrix

| Item | Status | Result |
|---|---|---|
| `mvnw clean test package` | Completed | Five automated tests passed |
| Spring Boot application context | Completed | Health endpoint test passed |
| Tool-calling rubric tool | Completed | `interview_rubric` unit test passed |
| Real model call: job analysis | Completed | DeepSeek returned HTTP 200 JSON, approximately 2.6 KB |
| Real model call: SSE question generation | Completed | HTTP 200 `text/event-stream`, approximately 13.7 KB received |
| Real model call: answer review | Completed | DeepSeek returned HTTP 200 JSON, approximately 2.6 KB |
| Missing job description | Completed | HTTP 400 with `INVALID_REQUEST` |

## Conclusion

All three business scenarios were verified through DeepSeek's OpenAI-compatible API. The first SSE verification revealed that tool messages might not contain text. `InterviewAgentService` was updated to filter empty messages, and the SSE scenario was verified again successfully.
