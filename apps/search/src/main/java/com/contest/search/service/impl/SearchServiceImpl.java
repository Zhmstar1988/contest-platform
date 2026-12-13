package com.contest.search.service.impl;

import com.contest.search.service.SearchService;
import org.springframework.stereotype.Service;

@Service
public class SearchServiceImpl implements SearchService {
    @Override public String getName() { return "search"; }
}
