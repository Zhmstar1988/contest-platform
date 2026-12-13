package com.contest.search.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/search")
public class SearchInternalController {
    @GetMapping("/health")
    public Result<String> health() { return Result.ok("ok"); }
}
