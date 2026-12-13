package com.contest.judge.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/judge")
@RequireRole("admin")
public class AdminJudgeController {
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }
}
