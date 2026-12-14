package com.contest.team.controller;

import com.contest.common.Result;
import com.contest.common.annotation.RequireRole;
import com.contest.team.entity.TeamDO;
import com.contest.team.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/team")
@RequireRole("admin")
@RequiredArgsConstructor
public class AdminTeamController {

    private final TeamService teamService;

    /**
     * 切换开关（保留）
     */
    @PostMapping("/toggle")
    public Result<String> toggle(@RequestParam boolean enabled) {
        return Result.ok("set to " + enabled);
    }

    /**
     * 队伍列表（Admin 视角，按竞赛 ID 或全量查询）
     */
    @GetMapping("/list")
    public Result<List<TeamDO>> list(
            @RequestParam(required = false) Long contestId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (contestId != null) {
            return Result.ok(teamService.listByContest(contestId));
        }
        return Result.ok(List.of());
    }

    /**
     * Admin 强制解散队伍
     */
    @PostMapping("/{id}/disband")
    public Result<Void> disbandByAdmin(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        return Result.ok();
    }
}
