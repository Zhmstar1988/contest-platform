package com.contest.leaderboard.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("leaderboard pong"); }
}
