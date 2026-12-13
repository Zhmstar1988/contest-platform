package com.contest.auth.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/auth")
public class AuthInternalController {
    @GetMapping("/health")
    public Result<String> health() { return Result.ok("ok"); }
}
