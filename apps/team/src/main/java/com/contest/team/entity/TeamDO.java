package com.contest.team.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("team")
public class TeamDO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long contestId;
    private String name;
    private String code;
    private Long leaderId;
    private Long leaderUserId;
    private String status;
    private Integer memberCount;
    private Integer maxMembers;
    private String track;
    private String slogan;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
