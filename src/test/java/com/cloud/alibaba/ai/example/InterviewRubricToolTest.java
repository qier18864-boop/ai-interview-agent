package com.cloud.alibaba.ai.example;

import com.cloud.alibaba.ai.example.tools.InterviewRubricTool;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterviewRubricToolTest {

    private final ToolCallback tool = new InterviewRubricTool().toolCallback();

    @Test
    void exposesInterviewRubricTool() {
        assertEquals("interview_rubric", tool.getToolDefinition().name());
        assertTrue(tool.getToolDefinition().description().contains("evaluation criteria"));
    }

    @Test
    void returnsAnswerReviewRubric() {
        String result = tool.call("{\"mode\":\"REVIEW_ANSWER\",\"role\":\"AI Backend Development\"}");

        assertTrue(result.contains("technical correctness"));
        assertTrue(result.contains("AI Backend Development"));
    }
}
