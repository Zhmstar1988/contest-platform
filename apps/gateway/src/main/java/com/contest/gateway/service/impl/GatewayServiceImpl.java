package com.contest.gateway.service.impl;

import com.contest.gateway.service.GatewayService;
import org.springframework.stereotype.Service;

@Service
public class GatewayServiceImpl implements GatewayService {
    @Override public String getName() { return "gateway"; }
}
