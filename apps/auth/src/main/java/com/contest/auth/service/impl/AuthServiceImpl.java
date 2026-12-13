package com.contest.auth.service.impl;

import com.contest.auth.service.AuthService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    @Override public String getName() { return "auth"; }
}
