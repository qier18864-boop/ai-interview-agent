package com.cloud.alibaba.ai.example.domain;

import jakarta.validation.constraints.NotBlank;

public record InterviewRequest(
        @NotBlank(message = "mode 不能为空") String mode,
        @NotBlank(message = "role 不能为空") String role,
        String jobDescription,
        String resume,
        String question,
        String answer,
        String threadId
) {
}
