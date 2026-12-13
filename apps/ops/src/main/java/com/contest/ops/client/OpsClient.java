package com.contest.ops.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "ops", path = "/internal/ops")
public interface OpsClient {
    @GetMapping("/health")
    Result<String> health();
}
