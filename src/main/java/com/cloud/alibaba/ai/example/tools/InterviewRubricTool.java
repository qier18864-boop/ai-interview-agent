package com.cloud.alibaba.ai.example.tools;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;

public class InterviewRubricTool {

    public ToolCallback toolCallback() {
        return FunctionToolCallback.builder("interview_rubric", this::buildRubric)
                .description("Returns actionable evaluation criteria for an interview task and target role so the interview coach can produce specific results")
                .inputType(Request.class)
                .build();
    }

    private String buildRubric(Request request, ToolContext ignored) {
        String mode = request.mode() == null ? "" : request.mode().toUpperCase();
        String role = request.role() == null ? "target role" : request.role();
        return switch (mode) {
            case "ANALYZE_JOB" -> "Role: " + role + ". Analysis focus: technology-stack fit, business responsibilities, required and preferred qualifications, resume gaps, and actionable preparation recommendations.";
            case "GENERATE_QUESTIONS" -> "Role: " + role + ". Question criteria: prioritize required skills; group questions into fundamentals, project deep dives, and scenario design; include focus areas and answer guidance for each question.";
            case "REVIEW_ANSWER" -> "Role: " + role + ". Scoring criteria: technical correctness, project credibility, structural clarity, problem-solving process, and role relevance; identify specific gaps and provide an improved answer structure.";
            default -> "Role: " + role + ". General criteria: confirm the task goal first, then provide specific, verifiable, and actionable recommendations based on role requirements.";
        };
    }

    @JsonClassDescription("Interview rubric request")
    public record Request(
            @JsonProperty(value = "mode", required = true)
            @JsonPropertyDescription("Task type: ANALYZE_JOB, GENERATE_QUESTIONS, or REVIEW_ANSWER")
            String mode,
            @JsonProperty(value = "role", required = true)
            @JsonPropertyDescription("Target role name")
            String role
    ) {
    }
}
