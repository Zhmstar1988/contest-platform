package com.contest.team.service.impl;

import com.contest.team.service.TeamService;
import org.springframework.stereotype.Service;

@Service
public class TeamServiceImpl implements TeamService {
    @Override public String getName() { return "team"; }
}
