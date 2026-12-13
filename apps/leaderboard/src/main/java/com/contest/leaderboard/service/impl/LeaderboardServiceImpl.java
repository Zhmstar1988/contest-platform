package com.contest.leaderboard.service.impl;

import com.contest.common.ContestRedisKey;
import com.contest.leaderboard.entity.LeaderboardSnapshotDO;
import com.contest.leaderboard.mapper.LeaderboardSnapshotMapper;
import com.contest.leaderboard.service.LeaderboardService;
import com.contest.leaderboard.service.dto.LeaderboardItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 实时排行榜:  Redis Sorted Set 为权威源, 每天凌晨 3 点快照写 MySQL (ClickHouse 部署时再切).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private final StringRedisTemplate redisTemplate;
    private final LeaderboardSnapshotMapper snapshotMapper;

    @Override
    public String getName() { return "leaderboard-service"; }

    @Override
    public List<LeaderboardItem> getLeaderboard(Long contestId, Long trackId, String dimension) {
        String key;
        if ("TRACK".equalsIgnoreCase(dimension)) {
            key = String.format(ContestRedisKey.LEADERBOARD_TRACK, contestId, trackId);
        } else {
            key = String.format(ContestRedisKey.LEADERBOARD_TOTAL, contestId);
        }
        Set<org.springframework.data.redis.core.ZSetOperations.TypedTuple<String>> tuples =
                redisTemplate.opsForZSet().reverseRangeWithScores(key, 0, -1);

        List<LeaderboardItem> result = new ArrayList<>();
        long rank = 1;
        if (tuples != null) {
            for (org.springframework.data.redis.core.ZSetOperations.TypedTuple<String> t : tuples) {
                LeaderboardItem item = new LeaderboardItem();
                item.setRank(rank++);
                item.setSubmissionId(Long.parseLong(t.getValue()));
                item.setScore(BigDecimal.valueOf(t.getScore()));
                result.add(item);
            }
        }
        return result;
    }

    /** 每天凌晨 3 点做快照 —— 生产可改 ClickHouse INSERT */
    @Override
    @Scheduled(cron = "0 0 3 * * ?")
    public void snapshotDaily() {
        log.info("snapshotDaily start at {}", LocalDateTime.now());
        // 遍历 contest → Redis ZSet items → INSERT INTO leaderboard_snapshot
        // 生产环境: 使用 ClickHouse JDBC 直接批量写入
        Set<String> keys = redisTemplate.keys(ContestRedisKey.LEADERBOARD_TOTAL + "*");
        if (keys != null) {
            for (String k : keys) {
                Set<org.springframework.data.redis.core.ZSetOperations.TypedTuple<String>> tuples =
                        redisTemplate.opsForZSet().reverseRangeWithScores(k, 0, -1);
                if (tuples != null) {
                    long rank = 1;
                    for (org.springframework.data.redis.core.ZSetOperations.TypedTuple<String> t : tuples) {
                        LeaderboardSnapshotDO s = new LeaderboardSnapshotDO();
                        s.setTrack("GLOBAL");
                        s.setRankNo((int) rank++);
                        s.setTeamId(Long.parseLong(t.getValue()));
                        s.setScoreWeighted(BigDecimal.valueOf(t.getScore()));
                        s.setSnapshotAt(LocalDateTime.now());
                        s.setCreateTime(LocalDateTime.now());
                        snapshotMapper.insert(s);
                    }
                }
            }
        }
        log.info("snapshotDaily done");
    }
}
