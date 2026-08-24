package com.cloud.alibaba.ai.example.service;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.cloud.alibaba.ai.example.domain.InterviewRequest;
import com.cloud.alibaba.ai.example.domain.InterviewResponse;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Locale;
import java.util.UUID;

@Service
public class InterviewAgentService {

    private final ReactAgent interviewAgent;

    public InterviewAgentService(ReactAgent interviewAgent) {
        this.interviewAgent = interviewAgent;
    }

    public InterviewResponse execute(InterviewRequest request) throws Exception {
        validate(request);
        String threadId = resolveThreadId(request);
        String mode = normalizeMode(request.mode());
        String result = interviewAgent.call(buildPrompt(request, mode), config(threadId)).getText();
        return new InterviewResponse(threadId, mode, result);
    }

    public Flux<String> stream(InterviewRequest request) throws Exception {
        validate(request);
        String threadId = resolveThreadId(request);
        String mode = normalizeMode(request.mode());
        return interviewAgent.streamMessages(buildPrompt(request, mode), config(threadId))
                .flatMap(message -> {
                    String text = message.getText();
                    return text == null || text.isBlank() ? Flux.empty() : Flux.just(text);
                });
    }

    private void validate(InterviewRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be blank");
        }
        String mode = normalizeMode(request.mode());
        if (request.role() == null || request.role().isBlank()) {
            throw new IllegalArgumentException("role must not be blank");
        }
        if (("ANALYZE_JOB".equals(mode) || "GENERATE_QUESTIONS".equals(mode))
                && isBlank(request.jobDescription())) {
            throw new IllegalArgumentException("jobDescription must not be blank");
        }
        if ("REVIEW_ANSWER".equals(mode)) {
            if (isBlank(request.question())) {
                throw new IllegalArgumentException("question must not be blank");
            }
            if (isBlank(request.answer())) {
                throw new IllegalArgumentException("answer must not be blank");
            }
        }
    }

    private String normalizeMode(String mode) {
        String normalized = mode == null ? "" : mode.trim().toUpperCase(Locale.ROOT);
        if (!normalized.equals("ANALYZE_JOB")
                && !normalized.equals("GENERATE_QUESTIONS")
                && !normalized.equals("REVIEW_ANSWER")) {
            throw new IllegalArgumentException("mode must be ANALYZE_JOB, GENERATE_QUESTIONS, or REVIEW_ANSWER");
        }
        return normalized;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private RunnableConfig config(String threadId) {
        return RunnableConfig.builder().threadId(threadId).build();
    }

    private String resolveThreadId(InterviewRequest request) {
        return request.threadId() == null || request.threadId().isBlank()
                ? UUID.randomUUID().toString()
                : request.threadId().trim();
    }

    private String buildPrompt(InterviewRequest request, String mode) {
        return """
                You are a rigorous AI interview coach for the target role: %s.
                Current task type: %s.
                You must call the interview_rubric tool to obtain task-specific evaluation criteria before responding.
                Use only the information provided by the user. Do not invent candidate experience. Respond in English with a clear structure and actionable recommendations.

                Job description:
                %s

                Candidate resume/background:
                %s

                Interview question:
                %s

                Candidate answer:
                %s

                Output requirements:
                ANALYZE_JOB: Provide core job requirements, matches, gaps, and a prioritized preparation plan.
                GENERATE_QUESTIONS: Provide five questions. Each question must include focus areas, difficulty, and answer guidance.
                REVIEW_ANSWER: Score the answer out of 100, identify strengths and specific issues, and provide an improved answer structure.
                """.formatted(
                request.role(),
                mode,
                valueOrDefault(request.jobDescription()),
                valueOrDefault(request.resume()),
                valueOrDefault(request.question()),
                valueOrDefault(request.answer())
        );
    }

    private String valueOrDefault(String value) {
        return value == null || value.isBlank() ? "Not provided" : value.trim();
    }
}
