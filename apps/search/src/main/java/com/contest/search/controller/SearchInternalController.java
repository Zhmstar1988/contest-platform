package com.contest.search.controller;

import com.contest.common.Result;
import com.contest.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/search")
@RequiredArgsConstructor
public class SearchInternalController {

    private final SearchService searchService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    /**
     * Feign 内部调用：索引文档
     */
    @PostMapping("/index")
    public Result<Void> indexDocument(@RequestBody java.util.Map<String, Object> body) {
        return Result.ok();
    }

    /**
     * Feign 内部调用：删除文档
     */
    @PostMapping("/delete")
    public Result<Void> deleteDocument(
            @RequestParam String type,
            @RequestParam String id) {
        return Result.ok();
    }
}
