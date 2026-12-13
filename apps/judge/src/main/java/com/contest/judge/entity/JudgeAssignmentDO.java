package com.contest.judge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("judge_assignment")
public class JudgeAssignmentDO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long contestId;
    private Long judgeId;
    private Long judgeUserId;
    private Long submissionId;
    private String track;
    private String assignedRole;
    private Integer conflictDetected;
    private String status; // ASSIGNED / ACCEPTED / SCORED
    private LocalDateTime createTime;
}
