package com.contest.submission.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("submission")
public class SubmissionDO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long contestId;
    private Long teamId;
    private Long projectId;
    private Integer version;
    private String simhash;
    private Integer simhashHamming;
    private Integer similarityFlagged;
    private Long similarToId;
    private BigDecimal scoreTotal;
    private BigDecimal scoreWeighted;
    private BigDecimal scoreFinal;
    private Integer judgeCount;
    private Integer judgeTotal;
    private String status;
    private Integer lockedForJudging;
    private String lockedBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
