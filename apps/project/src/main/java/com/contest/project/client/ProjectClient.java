package com.contest.project.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "project", path = "/internal/project")
public interface ProjectClient {
    @GetMapping("/health")
    Result<String> health();
}
