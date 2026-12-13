package com.contest.project.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/project")
public class ProjectInternalController {
    @GetMapping("/health")
    public Result<String> health() { return Result.ok("ok"); }
}
