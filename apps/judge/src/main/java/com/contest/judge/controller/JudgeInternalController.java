package com.contest.judge.controller;

import com.contest.common.Result;
import com.contest.judge.service.JudgeService;
import com.contest.judge.service.dto.AssignResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/judge")
@RequiredArgsConstructor
public class JudgeInternalController {

    private final JudgeService judgeService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    /**
     * Feign 内部调用：分配评审（Seata AT）
     */
    @PostMapping("/assign")
    public Result<AssignResult> assignJudges(@RequestParam Long contestId) {
        AssignResult result = judgeService.assignJudges(contestId);
        return Result.ok(result);
    }

    /**
     * Feign 内部调用：检查某评审是否已对某提交打分
     */
    @GetMapping("/check-scored")
    public Result<Boolean> isScored(
            @RequestParam Long judgeId,
            @RequestParam Long submissionId) {
        return Result.ok(false);
    }
}
