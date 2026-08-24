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
                                  "role": "AI Backend Development Intern"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("jobDescription must not be blank")));
    }

    @Test
    void invalidModeReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/interview/execute")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "mode": "UNKNOWN",
                                  "role": "AI Backend Development Intern",
                                  "jobDescription": "Build AI applications with Spring Boot"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("mode must be")));
    }
}
