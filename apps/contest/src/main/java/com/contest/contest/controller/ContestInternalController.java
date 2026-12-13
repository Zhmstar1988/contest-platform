package com.contest.contest.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/contest")
public class ContestInternalController {
    @GetMapping("/health")
    public Result<String> health() { return Result.ok("ok"); }
}
