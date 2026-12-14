package com.contest.judge.controller;

import com.contest.common.Result;
import com.contest.judge.service.JudgeService;
import com.contest.judge.service.dto.ScoreSubmitDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/judge")
@RequiredArgsConstructor
public class JudgeController {

    private final JudgeService judgeService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("judge pong");
    }

    /**
     * 评审员待评审队列
     */
    @GetMapping("/my-queue")
    public Result<java.util.List<Map<String, Object>>> myQueue(@RequestParam Long judgeId) {
        return Result.ok(java.util.List.of(Map.of("judgeId", judgeId)));
    }

    /**
     * 提交评分（Seata AT 分布式事务）
     */
    @PostMapping("/score")
    public Result<Object> submitScore(@RequestBody ScoreSubmitDTO dto) {
        Object result = judgeService.submitScore(dto);
        return Result.ok(result);
    }

    /**
     * 评审员历史评分（分页）
     */
    @GetMapping("/my-scores")
    public Result<Map<String, Object>> myScores(
            @RequestParam Long judgeId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(Map.of("judgeId", judgeId, "page", page, "size", size));
    }
}
