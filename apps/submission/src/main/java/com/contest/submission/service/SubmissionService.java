package com.contest.submission.service;

import com.contest.submission.service.dto.CreateSubmissionDTO;
import com.contest.submission.service.dto.CreateSubmissionResult;

public interface SubmissionService {
    String getName();
    CreateSubmissionResult createSubmission(CreateSubmissionDTO dto);
    Integer checkSimilarity(String hexA, String hexB);
}
