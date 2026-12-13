package com.contest.notification.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "notification", path = "/internal/notification")
public interface NotificationClient {
    @GetMapping("/health")
    Result<String> health();
}
