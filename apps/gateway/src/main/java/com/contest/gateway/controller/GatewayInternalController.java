package com.contest.gateway.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/gateway")
public class GatewayInternalController {

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }
}
