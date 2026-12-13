package com.contest.team.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/team")
@RequireRole("admin")
public class AdminTeamController {
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }
}
