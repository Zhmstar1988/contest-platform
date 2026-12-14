package com.contest.contest.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import com.contest.contest.entity.ContestDO;
import com.contest.contest.service.ContestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/contest")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminContestController {

    private final ContestService contestService;

    /**
     * 切换开关（保留）
     */
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }

    /**
     * 全部竞赛列表（分页，含草稿/已发布/已取消）
     */
    @GetMapping("/list")
    public Result<List<ContestDO>> listAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(contestService.listContests(null, null, page, size));
    }

    /**
     * 发布竞赛
     */
    @PostMapping("/{id}/publish")
    public Result<ContestDO> publish(@PathVariable Long id) {
        ContestDO contest = contestService.publish(id);
        return Result.ok(contest);
    }

    /**
     * 竞赛详情（Admin 视角）
     */
    @GetMapping("/{id}")
    public Result<ContestDO> detail(@PathVariable Long id) {
        return Result.ok(contestService.detail(id));
    }

    /**
     * 报名统计
     */
    @GetMapping("/{id}/registration-stat")
    public Result<Map<String, Object>> registrationStat(@PathVariable Long id) {
        ContestDO contest = contestService.detail(id);
        return Result.ok(Map.of(
                "contestId", id,
                "currentRegistrations", contest != null ? contest.getCurrentRegistrations() : 0,
                "maxRegistrations", contest != null ? contest.getMaxRegistrations() : 0,
                "status", contest != null ? contest.getStatus() : "UNKNOWN"
        ));
    }
}
