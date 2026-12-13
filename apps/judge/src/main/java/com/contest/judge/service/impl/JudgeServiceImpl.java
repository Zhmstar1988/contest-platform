package com.contest.judge.service.impl;

import com.contest.judge.service.JudgeService;
import org.springframework.stereotype.Service;

@Service
public class JudgeServiceImpl implements JudgeService {
    @Override public String getName() { return "judge"; }
}
