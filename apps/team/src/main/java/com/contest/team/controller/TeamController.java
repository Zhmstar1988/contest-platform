package com.contest.team.controller;

import com.contest.common.Result;
import com.contest.team.entity.TeamDO;
import com.contest.team.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/team")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("team pong");
    }

    /**
     * 创建队伍
     */
    @PostMapping
    public Result<TeamDO> createTeam(@RequestBody Map<String, Object> body) {
        Long contestId = Long.valueOf(body.get("contestId").toString());
        String name = (String) body.get("name");
        Long leaderUserId = body.get("leaderUserId") != null ? Long.valueOf(body.get("leaderUserId").toString()) : null;
        Long leaderStudentId = body.get("leaderStudentId") != null ? Long.valueOf(body.get("leaderStudentId").toString()) : null;
        String track = (String) body.get("track");
        TeamDO team = teamService.createTeam(contestId, name, leaderUserId, leaderStudentId, track);
        return Result.ok(team);
    }

    /**
     * 邀请成员加入队伍（涉及 Redis Lua 分布式锁 team_lock）
     */
    @PostMapping("/{id}/invite")
    public Result<Map<String, Object>> inviteMember(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Long contestId = body.get("contestId") != null ? Long.valueOf(body.get("contestId").toString()) : null;
        Long inviterId = body.get("inviterId") != null ? Long.valueOf(body.get("inviterId").toString()) : null;
        Long inviteeUserId = body.get("inviteeUserId") != null ? Long.valueOf(body.get("inviteeUserId").toString()) : null;
        Map<String, Object> result = teamService.inviteMember(id, contestId, inviterId, inviteeUserId);
        return Result.ok(result);
    }

    /**
     * 通过邀请 Token 加入队伍
     */
    @PostMapping("/{id}/join")
    public Result<Map<String, Object>> joinTeam(
            @PathVariable Long id,
            @RequestParam String token) {
        return Result.ok(Map.of("teamId", id, "token", token));
    }

    /**
     * 解散队伍
     */
    @PostMapping("/{id}/dissolve")
    public Result<Void> dissolve(@PathVariable Long id) {
        return Result.ok();
    }

    /**
     * 队伍详情
     */
    @GetMapping("/{id}")
    public Result<TeamDO> getById(@PathVariable Long id) {
        TeamDO team = teamService.detail(id);
        return Result.ok(team);
    }

    /**
     * 按竞赛 ID 列出队伍
     */
    @GetMapping("/by-contest")
    public Result<List<TeamDO>> listByContest(@RequestParam Long contestId) {
        List<TeamDO> list = teamService.listByContest(contestId);
        return Result.ok(list);
    }
}
