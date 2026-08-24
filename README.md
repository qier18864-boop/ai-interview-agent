# AI Interview Agent

An AI-powered interview preparation assistant for AI application development and AI backend roles. The project adapts the Spring AI Alibaba React Agent example to an interview-preparation scenario: an agent calls an interview-rubric tool before producing job analysis, interview questions, or answer reviews.

## Features

- **Job analysis**: Extracts core job requirements, compares them with a candidate profile, and prioritizes preparation topics.
- **Interview question generation**: Creates foundational, project deep-dive, and scenario-based questions for a target role.
- **Answer review**: Evaluates answers on technical correctness, clarity, project credibility, and relevance to the role.
- **Tool calling**: The agent calls `interview_rubric` to obtain task-specific evaluation criteria before responding.
- **Multi-turn conversations**: Uses React Agent `MemorySaver` and `threadId` to preserve context within one process.
- **SSE streaming**: Streams model output through `/api/interview/stream`.
- **Input validation**: Validates task-specific required fields and returns consistent error codes and messages.

## Tech Stack

`Java 17` `Spring Boot 3.5` `Spring AI Alibaba` `React Agent` `Tool Calling` `SSE` `JUnit 5`

## Architecture and Request Flow

```mermaid
flowchart LR
    UI[Browser] --> C[InterviewController]
    C --> V[Validation and Error Handling]
    V --> S[InterviewAgentService]
    S --> P[Task Prompt Builder]
    S --> A[ReactAgent]
    A --> T[interview_rubric Tool]
    A --> LLM[DeepSeek ChatModel]
    A --> M[MemorySaver<br/>threadId Context]
    A --> OUT[JSON Response or SSE Stream]
    OUT --> UI
```

Request execution order:

1. The browser submits a role, resume, question, or answer.
2. The controller validates common fields, then the service validates fields required by the selected task mode.
3. The service builds a structured prompt and creates the agent run configuration with `threadId`.
4. React Agent calls `interview_rubric` to obtain evaluation criteria, then calls the model to generate a response.
5. The synchronous endpoint returns JSON, while the streaming endpoint converts agent messages into SSE output.

## Getting Started

### Prerequisites

- JDK 17
- A DeepSeek API key

### Run Locally

PowerShell:

```powershell
$env:DEEPSEEK_API_KEY="your-api-key"
.\mvnw.cmd spring-boot:run
```

The API key is read from an environment variable and is never stored in source code. See `.env.example` for the required variable name. You can also run `Application` directly from an IDE.

## API Endpoints

### Synchronous execution

`POST /api/interview/execute`

Supported values for `mode`:

- `ANALYZE_JOB`
- `GENERATE_QUESTIONS`
- `REVIEW_ANSWER`

### Streaming execution

`POST /api/interview/stream` with the `text/event-stream` response type.

Complete request examples are available in [ai-interview-agent.http](./ai-interview-agent.http).

An invalid request returns a response similar to:

```json
{
  "code": "INVALID_REQUEST",
  "message": "jobDescription must not be blank"
}
```

## Key Learning Areas

1. `InterviewController` provides request validation and synchronous or streaming endpoints.
2. `InterviewAgentService` assembles task prompts and thread configuration.
3. `ReactAgent` manages the model reasoning and tool-calling loop.
4. `InterviewRubricTool` is a custom tool that returns evaluation criteria for each interview task.
5. `MemorySaver` stores multi-turn context by `threadId`.

## Testing and Verification

```powershell
.\mvnw.cmd clean test package
```

Automated tests cover the tool definition, tool output, Spring Boot application context, health endpoint, missing job descriptions, and invalid task modes. See [manual verification](./docs/manual-verification.md) for the real-model verification procedure and [real API evidence](./docs/real-api-evidence.md) for a sanitized summary of observed responses.

## Limitations

- `MemorySaver` stores in-process context only. Conversation history is lost after a restart and is not database persistence.
- The project does not include authentication, authorization, or rate limiting. It is intended as a demonstrable learning project.
- Model calls require a locally configured `DEEPSEEK_API_KEY` and use DeepSeek's OpenAI-compatible API with `deepseek-v4-flash`. Without a key, code-level tests still run but real AI output cannot be verified.

## Acknowledgement

This project is based on the Spring AI Alibaba official example and adapted for the AI interview-preparation use case. The repository only claims work that was implemented, tested, and can be explained by its author.
