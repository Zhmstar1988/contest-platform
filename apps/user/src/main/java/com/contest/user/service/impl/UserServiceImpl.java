package com.contest.user.service.impl;

import com.contest.user.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Override public String getName() { return "user"; }
}
