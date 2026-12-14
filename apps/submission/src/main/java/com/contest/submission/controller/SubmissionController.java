package com.contest.submission.controller;

import com.contest.common.Result;
import com.contest.submission.entity.SubmissionDO;
import com.contest.submission.service.SubmissionService;
import com.contest.submission.service.dto.CreateSubmissionDTO;
import com.contest.submission.service.dto.CreateSubmissionResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/submission")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("submission pong");
    }

    /**
     * 提交作品（Seata AT 分布式事务）
     */
    @PostMapping
    public Result<CreateSubmissionResult> createSubmission(@RequestBody CreateSubmissionDTO dto) {
        CreateSubmissionResult result = submissionService.createSubmission(dto);
        return Result.ok(result);
    }

    /**
     * 提交详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        return Result.ok(Map.of("id", id, "service", submissionService.getName()));
    }

    /**
     * 相似度校验
     */
    @PostMapping("/similarity")
    public Result<Integer> checkSimilarity(
            @RequestParam String hashA,
            @RequestParam String hashB) {
        Integer distance = submissionService.checkSimilarity(hashA, hashB);
        return Result.ok(distance);
    }

    /**
     * 当前用户的提交（分页）
     */
    @GetMapping("/my")
    public Result<Map<String, Object>> getMy(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(Map.of("userId", userId, "page", page, "size", size));
    }

    /**
     * 重新提交（新版本）
     */
    @PostMapping("/{id}/resubmit")
    public Result<CreateSubmissionResult> resubmit(
            @PathVariable Long id,
            @RequestBody CreateSubmissionDTO dto) {
        CreateSubmissionResult result = submissionService.createSubmission(dto);
        return Result.ok(result);
    }
}
