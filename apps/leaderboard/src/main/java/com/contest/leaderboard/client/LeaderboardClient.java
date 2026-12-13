package com.contest.leaderboard.client;

import com.contest.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "leaderboard", path = "/internal/leaderboard")
public interface LeaderboardClient {
    @GetMapping("/health")
    Result<String> health();
}
