package com.contest.submission.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import com.contest.submission.entity.SubmissionDO;
import com.contest.submission.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/submission")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminSubmissionController {

    private final SubmissionService submissionService;

    /**
     * 切换开关（保留）
     */
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }

    /**
     * 全部提交列表（分页）
     */
    @GetMapping("/list")
    public Result<List<SubmissionDO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(List.of());
    }

    /**
     * 相似度报告
     */
    @GetMapping("/{id}/similarity-report")
    public Result<Map<String, Object>> similarityReport(@PathVariable Long id) {
        return Result.ok(Map.of("submissionId", id, "service", submissionService.getName()));
    }

    /**
     * 标记相似度异常
     */
    @PostMapping("/{id}/flag")
    public Result<Void> flagSimilarity(@PathVariable Long id) {
        return Result.ok();
    }

    /**
     * 清除相似度标记
     */
    @PostMapping("/{id}/clear-flag")
    public Result<Void> clearFlag(@PathVariable Long id) {
        return Result.ok();
    }
}
