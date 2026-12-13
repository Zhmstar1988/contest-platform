package com.contest.search.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "search", path = "/internal/search")
public interface SearchClient {
    @GetMapping("/health")
    Result<String> health();
}
