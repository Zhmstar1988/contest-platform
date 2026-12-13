package com.contest.auth.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("auth pong"); }
}
