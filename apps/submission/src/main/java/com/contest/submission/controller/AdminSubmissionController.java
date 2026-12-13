package com.contest.submission.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/submission")
@RequireRole("admin")
public class AdminSubmissionController {
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }
}
