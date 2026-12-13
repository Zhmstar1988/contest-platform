package com.contest.judge.service.dto;

import lombok.Data;

@Data
public class AssignResult {
    private Long contestId;
    private int totalSubmissions;
    private int totalJudges;
    private int totalAssignmentsCreated;
    private int judgesPerSubmission;
    private String status; // SUCCESS / PARTIAL / FAILED
}
