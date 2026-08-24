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
            throw new IllegalArgumentException("请求体不能为空");
        }
        String mode = normalizeMode(request.mode());
        if (request.role() == null || request.role().isBlank()) {
            throw new IllegalArgumentException("role 不能为空");
        }
        if (("ANALYZE_JOB".equals(mode) || "GENERATE_QUESTIONS".equals(mode))
                && isBlank(request.jobDescription())) {
            throw new IllegalArgumentException("jobDescription 不能为空");
        }
        if ("REVIEW_ANSWER".equals(mode)) {
            if (isBlank(request.question())) {
                throw new IllegalArgumentException("question 不能为空");
            }
            if (isBlank(request.answer())) {
                throw new IllegalArgumentException("answer 不能为空");
            }
        }
    }

    private String normalizeMode(String mode) {
        String normalized = mode == null ? "" : mode.trim().toUpperCase(Locale.ROOT);
        if (!normalized.equals("ANALYZE_JOB")
                && !normalized.equals("GENERATE_QUESTIONS")
                && !normalized.equals("REVIEW_ANSWER")) {
            throw new IllegalArgumentException("mode 必须是 ANALYZE_JOB、GENERATE_QUESTIONS 或 REVIEW_ANSWER");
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
                你是一名严谨的 AI 求职面试教练，目标岗位是：%s。
                当前任务类型：%s。
                你必须先调用 interview_rubric 工具获取本任务的评价标准，再完成回答。
                只使用用户提供的信息，不要编造候选人的经历。输出使用中文，结构清晰，给出可执行建议。

                岗位描述：
                %s

                候选人简历/背景：
                %s

                面试题：
                %s

                候选人回答：
                %s

                输出要求：
                ANALYZE_JOB：输出岗位核心要求、匹配项、缺口和优先级排序的准备计划。
                GENERATE_QUESTIONS：输出 5 道题，每道包含考察点、难度和回答要点。
                REVIEW_ANSWER：按 100 分制评分，指出做得好的地方、具体问题和一版更好的回答结构。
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
        return value == null || value.isBlank() ? "（未提供）" : value.trim();
    }
}
