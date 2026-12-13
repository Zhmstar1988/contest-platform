package com.contest.notification.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/notification")
@RequireRole("admin")
public class AdminNotificationController {
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }
}
