package com.contest.submission.service.impl;

import com.contest.submission.service.SubmissionService;
import org.springframework.stereotype.Service;

@Service
public class SubmissionServiceImpl implements SubmissionService {
    @Override public String getName() { return "submission"; }
}
