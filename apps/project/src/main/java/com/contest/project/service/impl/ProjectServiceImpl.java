package com.contest.project.service.impl;

import com.contest.project.service.ProjectService;
import org.springframework.stereotype.Service;

@Service
public class ProjectServiceImpl implements ProjectService {
    @Override public String getName() { return "project"; }
}
