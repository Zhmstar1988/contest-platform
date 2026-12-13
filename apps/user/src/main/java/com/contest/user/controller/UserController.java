package com.contest.user.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("user pong"); }
}
