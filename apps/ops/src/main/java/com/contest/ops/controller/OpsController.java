package com.contest.ops.controller;

import com.contest.common.Result;
import com.contest.ops.service.OpsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ops")
@RequiredArgsConstructor
public class OpsController {

    private final OpsService opsService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("ops pong");
    }
}
