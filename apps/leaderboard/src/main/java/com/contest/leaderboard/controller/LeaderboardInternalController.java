package com.contest.leaderboard.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/leaderboard")
public class LeaderboardInternalController {
    @GetMapping("/health")
    public Result<String> health() { return Result.ok("ok"); }
}
