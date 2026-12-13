package com.contest.judge.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/judge")
public class JudgeInternalController {
    @GetMapping("/health")
    public Result<String> health() { return Result.ok("ok"); }
}
