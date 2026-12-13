package com.contest.judge.service;

import com.contest.judge.service.dto.AssignResult;
import com.contest.judge.service.dto.ScoreSubmitDTO;

public interface JudgeService {
    String getName();
    AssignResult assignJudges(Long contestId);
    Object submitScore(ScoreSubmitDTO dto);
}
