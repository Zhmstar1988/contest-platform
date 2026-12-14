package com.contest.notification.controller;

import com.contest.common.Result;
import com.contest.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/notification")
@RequiredArgsConstructor
public class NotificationInternalController {

    private final NotificationService notificationService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    /**
     * Feign 内部调用：推送通知
     */
    @PostMapping("/push")
    public Result<Void> push(@RequestBody java.util.Map<String, Object> body) {
        return Result.ok();
    }
}
