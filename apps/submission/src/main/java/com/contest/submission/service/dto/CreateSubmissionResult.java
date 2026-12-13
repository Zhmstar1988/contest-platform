package com.contest.submission.service.dto;

import lombok.Data;

@Data
public class CreateSubmissionResult {
    private Long submissionId;
    private String simhash;
    private boolean similarityFlagged;
    private Integer simhashHamming;
    private Long similarToId;
    private String status;
}
