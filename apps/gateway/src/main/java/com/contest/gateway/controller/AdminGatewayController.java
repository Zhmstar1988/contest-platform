package com.contest.gateway.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/gateway")
@RequireRole("admin")
public class AdminGatewayController {
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }
}
