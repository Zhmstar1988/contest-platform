package com.contest.gateway.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/gateway")
@RequiredArgsConstructor
public class GatewayController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("gateway pong"); }
}
