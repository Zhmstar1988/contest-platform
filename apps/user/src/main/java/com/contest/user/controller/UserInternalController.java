package com.contest.user.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/user")
public class UserInternalController {
    @GetMapping("/health")
    public Result<String> health() { return Result.ok("ok"); }
}
