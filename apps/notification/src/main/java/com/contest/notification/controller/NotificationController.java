package com.contest.notification.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/notification")
@RequiredArgsConstructor
public class NotificationController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("notification pong"); }
}
