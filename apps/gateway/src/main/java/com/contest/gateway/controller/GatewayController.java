package com.contest.gateway.controller;

import com.contest.common.Result;
import com.contest.gateway.service.GatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/gateway")
@RequiredArgsConstructor
public class GatewayController {

    private final GatewayService gatewayService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("gateway pong");
    }

    /**
     * 查看当前网关路由列表
     */
    @GetMapping("/routes")
    public Result<List<Map<String, Object>>> listRoutes() {
        return Result.ok(List.of());
    }
}
