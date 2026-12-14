package com.contest.gateway.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import com.contest.gateway.service.GatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/gateway")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminGatewayController {

    private final GatewayService gatewayService;

    /**
     * 切换开关（保留）
     */
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }

    /**
     * 全部路由定义
     */
    @GetMapping("/routes")
    public Result<List<Map<String, Object>>> listAllRoutes() {
        return Result.ok(List.of());
    }

    /**
     * 刷新路由配置
     */
    @PostMapping("/routes/refresh")
    public Result<Void> refresh() {
        return Result.ok();
    }
}
