package com.contest.notification.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/notification")
public class NotificationInternalController {
    @GetMapping("/health")
    public Result<String> health() { return Result.ok("ok"); }
}
