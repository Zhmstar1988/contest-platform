package com.contest.user.controller;

import com.contest.common.Result;
import com.contest.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("user pong");
    }

    /**
     * 更新用户资料
     */
    @PostMapping("/profile")
    public Result<Map<String, Object>> updateProfile(@RequestBody Map<String, Object> body) {
        return Result.ok(userService.getName(), body);
    }

    /**
     * 获取用户资料
     */
    @GetMapping("/profile")
    public Result<Map<String, Object>> getProfile(@RequestParam Long userId) {
        return Result.ok(Map.of("userId", userId, "service", userService.getName()));
    }

    /**
     * 获取用户成就列表
     */
    @GetMapping("/achievements")
    public Result<List<Map<String, Object>>> getAchievements(@RequestParam Long userId) {
        return Result.ok(List.of(Map.of("userId", userId)));
    }

    /**
     * 获取用户报名的竞赛（分页）
     */
    @GetMapping("/contests")
    public Result<Map<String, Object>> getContests(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(Map.of("userId", userId, "page", page, "size", size));
    }
}
