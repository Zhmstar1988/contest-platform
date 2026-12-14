package com.contest.ops.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import com.contest.ops.service.OpsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/ops")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminOpsController {

    private final OpsService opsService;

    /**
     * 切换开关（保留）
     */
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }

    /**
     * 系统监控指标
     */
    @GetMapping("/metrics")
    public Result<Map<String, Object>> metrics() {
        return Result.ok(Map.of("service", opsService.getName()));
    }

    /**
     * Seata 分布式事务日志
     */
    @GetMapping("/seata-logs")
    public Result<List<Map<String, Object>>> seataLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(List.of());
    }

    /**
     * Redis 集群统计
     */
    @GetMapping("/redis-stats")
    public Result<Map<String, Object>> redisStats() {
        return Result.ok(Map.of());
    }

    /**
     * 错误日志查询
     */
    @GetMapping("/error-logs")
    public Result<List<Map<String, Object>>> errorLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(List.of());
    }
}
