package com.cloud.alibaba.ai.example;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest(properties = {
        "spring.ai.openai.api-key=test-key",
        "spring.ai.openai.base-url=http://localhost:18082",
        "spring.ai.openai.chat.options.model=deepseek-v4-flash"
})
@AutoConfigureMockMvc
class ApplicationContextTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointIsAvailable() throws Exception {
        mockMvc.perform(get("/api/interview/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("ai-interview-agent is running"));
    }

    @Test
    void analyzeJobRequiresJobDescription() throws Exception {
        mockMvc.perform(post("/api/interview/execute")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "mode": "ANALYZE_JOB",
                                  "role": "AI 后端开发实习生"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("jobDescription 不能为空")));
    }

    @Test
    void invalidModeReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/interview/execute")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "mode": "UNKNOWN",
                                  "role": "AI 后端开发实习生",
                                  "jobDescription": "Spring Boot AI 应用"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("mode 必须是")));
    }
}
