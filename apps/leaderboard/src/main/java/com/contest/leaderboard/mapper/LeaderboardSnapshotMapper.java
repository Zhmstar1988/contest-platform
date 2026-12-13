package com.contest.leaderboard.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.contest.leaderboard.entity.LeaderboardSnapshotDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LeaderboardSnapshotMapper extends BaseMapper<LeaderboardSnapshotDO> {
}
