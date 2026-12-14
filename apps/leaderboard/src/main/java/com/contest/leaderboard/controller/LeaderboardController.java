package com.contest.leaderboard.controller;

import com.contest.common.Result;
import com.contest.leaderboard.service.LeaderboardItem;
import com.contest.leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("leaderboard pong");
    }

    /**
     * 排行榜（按竞赛 + 赛道 + 维度）
     */
    @GetMapping("/{contestId}")
    public Result<List<LeaderboardItem>> getLeaderboard(
            @PathVariable Long contestId,
            @RequestParam(required = false) Long trackId,
            @RequestParam(required = false) String dimension) {
        List<LeaderboardItem> list = leaderboardService.getLeaderboard(contestId, trackId, dimension);
        return Result.ok(list);
    }

    /**
     * 排行榜（按赛道）
     */
    @GetMapping("/{contestId}/track/{trackId}")
    public Result<List<LeaderboardItem>> getLeaderboardByTrack(
            @PathVariable Long contestId,
            @PathVariable Long trackId) {
        List<LeaderboardItem> list = leaderboardService.getLeaderboard(contestId, trackId, null);
        return Result.ok(list);
    }

    /**
     * 热门竞赛排行（占位）
     */
    @GetMapping("/hot")
    public Result<List<Map<String, Object>>> hotContests(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok(List.of());
    }
}
