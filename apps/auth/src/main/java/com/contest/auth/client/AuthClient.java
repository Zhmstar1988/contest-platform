package com.contest.auth.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "auth", path = "/internal/auth")
public interface AuthClient {
    @GetMapping("/health")
    Result<String> health();
}
