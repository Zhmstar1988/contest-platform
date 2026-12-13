package com.contest.notification.service.impl;

import com.contest.notification.service.NotificationService;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {
    @Override public String getName() { return "notification"; }
}
