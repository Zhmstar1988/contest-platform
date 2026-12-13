package com.contest.judge.service.dto;

import lombok.Data;
import java.util.List;

@Data
public class ScoreSubmitDTO {
    private Long judgeId;
    private Long judgeUserId;
    private Long submissionId;
    private Long contestId;
    private String dimensionId;
    private String dimensionName;
    private java.math.BigDecimal weight;
    private java.math.BigDecimal score;
    private String comment;
}
