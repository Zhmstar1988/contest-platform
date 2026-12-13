package com.contest.contest.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/contest")
@RequiredArgsConstructor
public class ContestController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("contest pong"); }
}
