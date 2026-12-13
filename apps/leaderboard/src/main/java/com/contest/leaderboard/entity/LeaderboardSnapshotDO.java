package com.contest.leaderboard.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("leaderboard_snapshot")
public class LeaderboardSnapshotDO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long contestId;
    private String track;
    private Integer rankNo;
    private Long teamId;
    private String teamName;
    private BigDecimal scoreTotal;
    private BigDecimal scoreWeighted;
    private String grade;
    private LocalDateTime snapshotAt;
    private LocalDateTime createTime;
}
