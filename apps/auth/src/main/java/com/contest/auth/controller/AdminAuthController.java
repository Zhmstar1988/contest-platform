package com.contest.auth.controller;

import com.contest.auth.service.AuthService;
import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/auth")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AuthService authService;

    /**
     * 切换认证服务开关
     */
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }

    /**
     * 获取认证服务统计
     */
    @GetMapping("/stat")
    public Result<Map<String, Object>> stat() {
        return Result.ok(Map.of("service", authService.getName()));
    }
}
