package com.contest.contest.service.impl;

import com.contest.contest.service.ContestService;
import org.springframework.stereotype.Service;

@Service
public class ContestServiceImpl implements ContestService {
    @Override public String getName() { return "contest"; }
}
