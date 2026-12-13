package com.contest.contest.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("contest")
public class ContestDO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String name;
    private String code;
    private String category;
    private String track;
    private String level;
    private String type;
    private Integer maxTeamSize;
    private Integer minTeamSize;
    private Integer maxRegistrations;
    private Integer currentRegistrations;
    private LocalDateTime registrationOpenAt;
    private LocalDateTime registrationDeadline;
    private LocalDateTime submissionDeadline;
    private LocalDateTime judgingDeadline;
    private LocalDateTime announcementAt;
    private String status;
    private String description;
    private String rules;
    private String coverImageUrl;
    private String organizer;
    private String eligibilityJson;
    private Long hotScore;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
