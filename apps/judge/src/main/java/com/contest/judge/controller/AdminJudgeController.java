package com.contest.judge.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import com.contest.judge.entity.JudgeAssignmentDO;
import com.contest.judge.service.JudgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/judge")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminJudgeController {

    private final JudgeService judgeService;

    /**
     * 切换开关（保留）
     */
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }

    /**
     * 评审员列表（分页）
     */
    @GetMapping("/list")
    public Result<List<JudgeAssignmentDO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(List.of());
    }

    /**
     * 评审员负载状态
     */
    @GetMapping("/{id}/load")
    public Result<Map<String, Object>> loadStatus(@PathVariable Long id) {
        return Result.ok(Map.of("judgeId", id, "service", judgeService.getName()));
    }

    /**
     * 批量分配评审到竞赛
     */
    @PostMapping("/batch-assign")
    public Result<Void> batchAssign(
            @RequestParam Long contestId,
            @RequestBody List<Long> judgeIds) {
        judgeService.assignJudges(contestId);
        return Result.ok();
    }
}
