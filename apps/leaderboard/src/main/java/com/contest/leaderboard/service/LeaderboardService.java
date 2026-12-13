package com.contest.leaderboard.service;

import java.util.List;

public interface LeaderboardService {
    String getName();
    List<LeaderboardItem> getLeaderboard(Long contestId, Long trackId, String dimension);
    void snapshotDaily();
}
