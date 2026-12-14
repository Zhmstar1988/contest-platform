package com.contest.leaderboard.controller;

import com.contest.common.Result;
import com.contest.leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/leaderboard")
@RequiredArgsConstructor
public class LeaderboardInternalController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    /**
     * Feign 内部调用：更新分数
     */
    @PostMapping("/update")
    public Result<Void> updateScore(@RequestBody java.util.Map<String, Object> body) {
        return Result.ok();
    }

    /**
     * Feign 内部调用：查询某提交在排行榜中的名次
     */
    @GetMapping("/rank")
    public Result<Integer> getRank(
            @RequestParam Long contestId,
            @RequestParam Long submissionId) {
        return Result.ok(null);
    }
}
