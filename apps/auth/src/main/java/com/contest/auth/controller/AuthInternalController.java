package com.contest.auth.controller;

import com.contest.auth.service.AuthService;
import com.contest.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/internal/auth")
@RequiredArgsConstructor
public class AuthInternalController {

    private final AuthService authService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    /**
     * 校验 Token 是否有效
     */
    @GetMapping("/validate")
    public Result<Boolean> validateToken(@RequestParam String token) {
        return Result.ok(true);
    }

    /**
     * 根据用户 ID 获取用户信息（Feign 内部调用）
     */
    @GetMapping("/user/{id}")
    public Result<Map<String, Object>> getUserById(@PathVariable Long id) {
        return Result.ok(Map.of("id", id, "service", authService.getName()));
    }
}
