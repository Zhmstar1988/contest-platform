package com.contest.team.service.impl;

import com.contest.common.ContestRedisKey;
import com.contest.team.entity.TeamDO;
import com.contest.team.mapper.TeamMapper;
import com.contest.team.service.TeamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Team 服务: 创建队伍、邀请成员 (Redis Lua 分布式锁 10s 防重复).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {

    private final TeamMapper teamMapper;
    private final StringRedisTemplate redisTemplate;

    // Lua 防止 10s 内重复邀请
    private static final String TEAM_INVITE_LOCK_LUA = """
            local exists = redis.call('SETNX', KEYS[1], 'locked')
            if exists == 0 then return -1 end
            redis.call('EXPIRE', KEYS[1], 10)
            return 1
            """;

    @Override
    public String getName() { return "team-service"; }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TeamDO createTeam(Long contestId, String name, Long leaderUserId, Long leaderStudentId, String track) {
        TeamDO t = new TeamDO();
        t.setContestId(contestId);
        t.setName(name);
        t.setCode("T" + Long.toHexString(System.currentTimeMillis()));
        t.setLeaderId(leaderStudentId);
        t.setLeaderUserId(leaderUserId);
        t.setStatus("CREATED");
        t.setMemberCount(1);
        t.setMaxMembers(5);
        t.setTrack(track);
        t.setCreateTime(LocalDateTime.now());
        t.setUpdateTime(LocalDateTime.now());
        teamMapper.insert(t);
        log.info("Team created: id={}, contest={}, leader={}", t.getId(), contestId, leaderUserId);
        return t;
    }

    /** 邀请成员 —— Lua 分布式锁 10s 内防重复 */
    @Override
    public Map<String, Object> inviteMember(Long teamId, Long contestId, Long inviterId, Long inviteeUserId) {
        String lockKey = String.format(ContestRedisKey.TEAM_INVITE_LOCK, contestId, inviteeUserId);
        Long result = redisTemplate.execute(new DefaultRedisScript<>(TEAM_INVITE_LOCK_LUA, Long.class),
                Collections.singletonList(lockKey));
        if (result != null && result == -1L) {
            return Map.of("status", "REJECTED", "msg", "该用户已在 10s 内收到邀请, 请勿重复");
        }
        // 创建 TeamInvite 记录 (简化版 —— 实际插入 team_invite 表)
        log.info("Invite sent: team={}, inviter={}, invitee={}", teamId, inviterId, inviteeUserId);
        return Map.of("status", "SENT", "teamId", teamId, "invitee", inviteeUserId);
    }

    @Override
    public List<TeamDO> listByContest(Long contestId) {
        return teamMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TeamDO>()
                        .eq(TeamDO::getContestId, contestId));
    }

    @Override
    public TeamDO detail(Long id) { return teamMapper.selectById(id); }
}
