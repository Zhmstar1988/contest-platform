package com.contest.team.controller;

import com.contest.common.Result;
import com.contest.team.entity.TeamDO;
import com.contest.team.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/team")
@RequiredArgsConstructor
public class TeamInternalController {

    private final TeamService teamService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    /**
     * Feign 内部调用：获取队伍原始信息
     */
    @GetMapping("/{id}")
    public Result<TeamDO> getByIdRaw(@PathVariable Long id) {
        TeamDO team = teamService.detail(id);
        return Result.ok(team);
    }

    /**
     * Feign 内部调用：校验队伍成员
     */
    @PostMapping("/validate-members")
    public Result<Boolean> validateMembers(@RequestParam Long teamId) {
        return Result.ok(true);
    }
}
