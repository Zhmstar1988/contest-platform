package com.contest.user.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import com.contest.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/user")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    /**
     * 用户列表（分页）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(Map.of("service", userService.getName(), "page", page, "size", size));
    }

    /**
     * 修改用户角色
     */
    @PostMapping("/{id}/role")
    public Result<Void> updateRole(@PathVariable Long id, @RequestParam String role) {
        return Result.ok();
    }

    /**
     * 封禁用户
     */
    @PostMapping("/{id}/ban")
    public Result<Void> ban(@PathVariable Long id) {
        return Result.ok();
    }

    /**
     * 取消封禁
     */
    @PostMapping("/{id}/unban")
    public Result<Void> unban(@PathVariable Long id) {
        return Result.ok();
    }
}
