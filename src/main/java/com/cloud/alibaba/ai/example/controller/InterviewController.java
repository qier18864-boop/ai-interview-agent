package com.cloud.alibaba.ai.example.controller;

import com.cloud.alibaba.ai.example.domain.InterviewRequest;
import com.cloud.alibaba.ai.example.domain.InterviewResponse;
import com.cloud.alibaba.ai.example.service.InterviewAgentService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    private final InterviewAgentService interviewAgentService;

    public InterviewController(InterviewAgentService interviewAgentService) {
        this.interviewAgentService = interviewAgentService;
    }

    @PostMapping("/execute")
    public InterviewResponse execute(@Valid @RequestBody InterviewRequest request) throws Exception {
        return interviewAgentService.execute(request);
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@Valid @RequestBody InterviewRequest request) throws Exception {
        return interviewAgentService.stream(request);
    }

    @GetMapping("/health")
    public String health() {
        return "ai-interview-agent is running";
    }
}
