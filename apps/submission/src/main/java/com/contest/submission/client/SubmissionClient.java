package com.contest.submission.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "submission", path = "/internal/submission")
public interface SubmissionClient {
    @GetMapping("/health")
    Result<String> health();
}
