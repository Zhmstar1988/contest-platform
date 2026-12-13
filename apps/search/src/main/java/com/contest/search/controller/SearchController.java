package com.contest.search.controller;

import com.contest.common.Result;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {
    @GetMapping("/ping")
    public Result<String> ping() { return Result.ok("search pong"); }
}
