package com.contest.gateway.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "gateway", path = "/internal/gateway")
public interface GatewayClient {
    @GetMapping("/health")
    Result<String> health();
}
