package com.contest.contest.service;

import com.contest.contest.entity.ContestDO;
import com.contest.contest.service.dto.RegistrationDTO;
import com.contest.contest.service.dto.RegistrationError;
import java.util.List;

public interface ContestService {
    String getName();
    List<ContestDO> listContests(String category, String status, int page, int size);
    ContestDO detail(Long id);
    List<RegistrationError> validateRegistration(RegistrationDTO dto);
    ContestDO publish(Long id);
}
