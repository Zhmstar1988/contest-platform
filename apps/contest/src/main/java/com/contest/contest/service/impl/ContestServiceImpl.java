package com.contest.contest.service.impl;

import com.contest.contest.entity.ContestDO;
import com.contest.contest.mapper.ContestMapper;
import com.contest.contest.service.ContestService;
import com.contest.contest.service.dto.RegistrationDTO;
import com.contest.contest.service.dto.RegistrationError;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContestServiceImpl implements ContestService {

    private final ContestMapper contestMapper;

    @Override public String getName() { return "contest"; }

    @Override
    public List<ContestDO> listContests(String category, String status, int page, int size) {
        return contestMapper.selectList(null);
    }

    @Override
    public ContestDO detail(Long id) {
        return contestMapper.selectById(id);
    }

    @Override
    public List<RegistrationError> validateRegistration(RegistrationDTO dto) {
        return new ArrayList<>();
    }

    @Override
    @GlobalTransactional(name = "contest.publish", timeoutMills = 120000)
    public ContestDO publish(Long id) {
        ContestDO c = contestMapper.selectById(id);
        if (c != null) {
            c.setStatus("PUBLISHED");
            contestMapper.updateById(c);
        }
        return c;
    }
}
