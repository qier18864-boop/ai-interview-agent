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
                .description("根据面试任务和目标岗位返回可执行的评价标准，供面试教练生成更具体的结果")
                .inputType(Request.class)
                .build();
    }

    private String buildRubric(Request request, ToolContext ignored) {
        String mode = request.mode() == null ? "" : request.mode().toUpperCase();
        String role = request.role() == null ? "目标岗位" : request.role();
        return switch (mode) {
            case "ANALYZE_JOB" -> "岗位：" + role + "。分析重点：技术栈匹配度、业务职责、必须项与加分项、简历缺口，以及可执行的补强建议。";
            case "GENERATE_QUESTIONS" -> "岗位：" + role + "。出题标准：优先覆盖岗位必须技能；问题分为基础、项目深挖、场景设计三类，每题给出考察点和回答方向。";
            case "REVIEW_ANSWER" -> "岗位：" + role + "。评分标准：技术正确性、项目真实性、结构清晰度、问题解决过程和岗位相关性；必须指出具体缺口并给出更好的回答结构。";
            default -> "岗位：" + role + "。通用标准：先确认问题目标，再结合岗位要求给出具体、可验证、能落地的建议。";
        };
    }

    @JsonClassDescription("面试评分规则请求")
    public record Request(
            @JsonProperty(value = "mode", required = true)
            @JsonPropertyDescription("任务类型：ANALYZE_JOB、GENERATE_QUESTIONS 或 REVIEW_ANSWER")
            String mode,
            @JsonProperty(value = "role", required = true)
            @JsonPropertyDescription("目标岗位名称")
            String role
    ) {
    }
}
