package com.contest.submission.service.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateSubmissionDTO {
    private Long contestId;
    private Long teamId;
    private Long projectId;
    private String track;
    private BigDecimal version;
    private List<Long> memberIds;
}
