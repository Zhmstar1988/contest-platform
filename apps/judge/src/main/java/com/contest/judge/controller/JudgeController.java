package com.contest.judge.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/judge")
@RequiredArgsConstructor
public class JudgeController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("judge pong"); }
}
