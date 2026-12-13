package com.contest.leaderboard.service.impl;

import com.contest.leaderboard.service.LeaderboardService;
import org.springframework.stereotype.Service;

@Service
public class LeaderboardServiceImpl implements LeaderboardService {
    @Override public String getName() { return "leaderboard"; }
}
