package com.contest.contest.controller;

import com.contest.common.Result;
import com.contest.contest.entity.ContestDO;
import com.contest.contest.service.ContestService;
import com.contest.contest.service.dto.RegistrationDTO;
import com.contest.contest.service.dto.RegistrationError;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/contest")
@RequiredArgsConstructor
public class ContestController {

    private final ContestService contestService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("contest pong");
    }

    /**
     * 竞赛列表（分页 + 筛选）
     */
    @GetMapping("/list")
    public Result<List<ContestDO>> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String discipline,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<ContestDO> list = contestService.listContests(category, status, page, size);
        return Result.ok(list);
    }

    /**
     * 竞赛详情
     */
    @GetMapping("/{id}")
    public Result<ContestDO> getById(@PathVariable Long id) {
        ContestDO contest = contestService.detail(id);
        return Result.ok(contest);
    }

    /**
     * 热门竞赛
     */
    @GetMapping("/hot")
    public Result<List<ContestDO>> hot(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok(contestService.listContests(null, "PUBLISHED", 1, limit));
    }

    /**
     * 竞赛报名（返回校验结果）
     */
    @PostMapping("/{id}/register")
    public Result<Map<String, Object>> register(
            @PathVariable Long id,
            @RequestBody RegistrationDTO dto) {
        dto.setContestId(id);
        List<RegistrationError> errors = contestService.validateRegistration(dto);
        if (errors.isEmpty()) {
            return Result.ok(Map.of("success", true));
        }
        return Result.fail(400, "报名校验失败");
    }
}
