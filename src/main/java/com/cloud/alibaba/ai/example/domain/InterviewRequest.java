package com.cloud.alibaba.ai.example.domain;

import jakarta.validation.constraints.NotBlank;

public record InterviewRequest(
        @NotBlank(message = "must not be blank") String mode,
        @NotBlank(message = "must not be blank") String role,
        String jobDescription,
        String resume,
        String question,
        String answer,
        String threadId
) {
}
