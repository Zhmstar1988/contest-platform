package com.contest.ops.controller;

import com.contest.common.Result;
import com.contest.ops.service.OpsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/ops")
@RequiredArgsConstructor
public class OpsInternalController {

    private final OpsService opsService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }
}
