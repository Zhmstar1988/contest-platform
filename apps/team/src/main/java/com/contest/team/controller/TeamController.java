package com.contest.team.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/team")
@RequiredArgsConstructor
public class TeamController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("team pong"); }
}
