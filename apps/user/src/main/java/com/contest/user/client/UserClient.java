package com.contest.user.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "user", path = "/internal/user")
public interface UserClient {
    @GetMapping("/health")
    Result<String> health();
}
