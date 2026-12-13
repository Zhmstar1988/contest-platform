package com.contest.project.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/project")
@RequiredArgsConstructor
public class ProjectController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("project pong"); }
}
