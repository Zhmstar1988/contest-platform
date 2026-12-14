package com.contest.notification.controller;

import com.contest.common.Result;
import com.contest.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("notification pong");
    }

    /**
     * 通知列表（分页）
     */
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(List.of());
    }

    /**
     * 标记单条已读
     */
    @PostMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        return Result.ok();
    }

    /**
     * 全部标记已读
     */
    @PostMapping("/read-all")
    public Result<Void> markAllRead(@RequestParam Long userId) {
        return Result.ok();
    }

    /**
     * 未读数量
     */
    @GetMapping("/unread-count")
    public Result<Integer> unreadCount(@RequestParam Long userId) {
        return Result.ok(0);
    }
}
