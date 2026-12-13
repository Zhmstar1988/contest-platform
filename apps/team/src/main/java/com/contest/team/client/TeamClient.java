package com.contest.team.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "team", path = "/internal/team")
public interface TeamClient {
    @GetMapping("/health")
    Result<String> health();
}
