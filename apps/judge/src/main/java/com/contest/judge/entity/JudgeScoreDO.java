package com.contest.judge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("judge_score")
public class JudgeScoreDO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long contestId;
    private Long submissionId;
    private Long judgeId;
    private String dimensionId;
    private String dimensionName;
    private BigDecimal weight;
    private BigDecimal score;
    private String comment;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
