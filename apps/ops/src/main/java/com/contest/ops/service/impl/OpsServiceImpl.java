package com.contest.ops.service.impl;

import com.contest.ops.service.OpsService;
import org.springframework.stereotype.Service;

@Service
public class OpsServiceImpl implements OpsService {
    @Override public String getName() { return "ops"; }
}
