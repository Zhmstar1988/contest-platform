package com.contest.ops.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/ops")
@RequiredArgsConstructor
public class OpsController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("ops pong"); }
}
