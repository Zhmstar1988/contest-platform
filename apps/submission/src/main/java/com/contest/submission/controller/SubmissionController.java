package com.contest.submission.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/submission")
@RequiredArgsConstructor
public class SubmissionController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("submission pong"); }
}
