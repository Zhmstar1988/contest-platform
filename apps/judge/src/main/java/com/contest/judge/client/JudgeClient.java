package com.contest.judge.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "judge", path = "/internal/judge")
public interface JudgeClient {
    @GetMapping("/health")
    Result<String> health();
}
