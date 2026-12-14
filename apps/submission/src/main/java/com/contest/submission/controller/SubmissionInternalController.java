package com.contest.submission.controller;

import com.contest.common.Result;
import com.contest.submission.entity.SubmissionDO;
import com.contest.submission.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/submission")
@RequiredArgsConstructor
public class SubmissionInternalController {

    private final SubmissionService submissionService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    /**
     * Feign 内部调用：获取提交原始信息
     */
    @GetMapping("/{id}")
    public Result<SubmissionDO> getByIdRaw(@PathVariable Long id) {
        return Result.ok(new SubmissionDO());
    }

    /**
     * Feign 内部调用：校验提交
     */
    @PostMapping("/validate")
    public Result<Boolean> validate(@RequestParam Long submissionId) {
        return Result.ok(true);
    }
}
