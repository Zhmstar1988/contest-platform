package com.contest.notification.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import com.contest.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/notification")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminNotificationController {

    private final NotificationService notificationService;

    /**
     * 切换开关（保留）
     */
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }

    /**
     * 系统广播
     */
    @PostMapping("/broadcast")
    public Result<Void> broadcast(@RequestBody Map<String, Object> body) {
        return Result.ok();
    }

    /**
     * 通知发送日志（分页）
     */
    @GetMapping("/log")
    public Result<List<Map<String, Object>>> log(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(List.of());
    }
}
