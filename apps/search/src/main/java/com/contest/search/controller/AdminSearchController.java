package com.contest.search.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import com.contest.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/search")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminSearchController {

    private final SearchService searchService;

    /**
     * 切换开关（保留）
     */
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }

    /**
     * 重建全部索引
     */
    @PostMapping("/reindex")
    public Result<Void> reindexAll(@RequestParam(required = false) String type) {
        return Result.ok();
    }

    /**
     * 索引统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> indexStats() {
        return Result.ok(Map.of("service", searchService.getName()));
    }
}
