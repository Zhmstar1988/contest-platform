package com.contest.submission.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/submission")
public class SubmissionInternalController {
    @GetMapping("/health")
    public Result<String> health() { return Result.ok("ok"); }
}
