package com.contest.contest.controller;

import com.contest.common.Result;
import com.contest.contest.entity.ContestDO;
import com.contest.contest.service.ContestService;
import com.contest.contest.service.dto.RegistrationDTO;
import com.contest.contest.service.dto.RegistrationError;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/internal/contest")
@RequiredArgsConstructor
public class ContestInternalController {

    private final ContestService contestService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    /**
     * Feign 内部调用：获取竞赛原始信息
     */
    @GetMapping("/{id}")
    public Result<ContestDO> getByIdRaw(@PathVariable Long id) {
        ContestDO contest = contestService.detail(id);
        return Result.ok(contest);
    }

    /**
     * Feign 内部调用：校验报名资格
     */
    @PostMapping("/validate-registration")
    public Result<List<RegistrationError>> validateRegistration(@RequestBody RegistrationDTO dto) {
        List<RegistrationError> errors = contestService.validateRegistration(dto);
        return Result.ok(errors);
    }
}
