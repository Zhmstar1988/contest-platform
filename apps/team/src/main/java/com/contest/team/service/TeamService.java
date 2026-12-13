package com.contest.team.service;

import com.contest.team.entity.TeamDO;
import java.util.List;
import java.util.Map;

public interface TeamService {
    String getName();
    TeamDO createTeam(Long contestId, String name, Long leaderUserId, Long leaderStudentId, String track);
    Map<String, Object> inviteMember(Long teamId, Long contestId, Long inviterId, Long inviteeUserId);
    List<TeamDO> listByContest(Long contestId);
    TeamDO detail(Long id);
}
