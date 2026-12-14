package com.contest.leaderboard.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import com.contest.leaderboard.entity.LeaderboardSnapshotDO;
import com.contest.leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/leaderboard")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminLeaderboardController {

    private final LeaderboardService leaderboardService;

    /**
     * 切换开关（保留）
     */
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }

    /**
     * 手动触发每日快照
     */
    @GetMapping("/snapshot")
    public Result<String> snapshotDaily() {
        leaderboardService.snapshotDaily();
        return Result.ok("snapshot triggered");
    }

    /**
     * 历史快照查询
     */
    @GetMapping("/{contestId}/history")
    public Result<List<LeaderboardSnapshotDO>> getHistory(
            @PathVariable Long contestId,
            @RequestParam(required = false) String dateRange) {
        return Result.ok(List.of());
    }
}
