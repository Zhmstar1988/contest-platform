package com.contest.search.controller;

import com.contest.common.Result;
import com.contest.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("search pong");
    }

    /**
     * 竞赛搜索（ES）
     */
    @GetMapping("/contest")
    public Result<List<Map<String, Object>>> searchContest(
            @RequestParam String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(List.of());
    }

    /**
     * 作品搜索（ES）
     */
    @GetMapping("/submission")
    public Result<List<Map<String, Object>>> searchSubmission(
            @RequestParam String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(List.of());
    }

    /**
     * 搜索建议（ES Suggester）
     */
    @GetMapping("/suggest")
    public Result<List<Map<String, Object>>> suggest(@RequestParam String q) {
        return Result.ok(List.of());
    }
}
