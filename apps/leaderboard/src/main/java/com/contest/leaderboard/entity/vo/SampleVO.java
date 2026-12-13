package com.contest.leaderboard.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SampleVO {
    private Long id;
    private String name;
    private Integer status;
    private LocalDateTime createTime;
}
