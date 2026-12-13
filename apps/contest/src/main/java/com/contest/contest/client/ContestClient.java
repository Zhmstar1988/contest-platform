package com.contest.contest.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "contest", path = "/internal/contest")
public interface ContestClient {
    @GetMapping("/health")
    Result<String> health();
}
