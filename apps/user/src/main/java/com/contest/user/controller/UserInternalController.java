package com.contest.user.controller;

import com.contest.common.Result;
import com.contest.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/internal/user")
@RequiredArgsConstructor
public class UserInternalController {

    private final UserService userService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    /**
     * 根据 ID 查询用户（Feign 内部调用）
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        return Result.ok(Map.of("id", id, "service", userService.getName()));
    }

    /**
     * 校验用户角色
     */
    @PostMapping("/validate-role")
    public Result<Boolean> validateRole(@RequestParam Long userId, @RequestParam String role) {
        return Result.ok(true);
    }
}
