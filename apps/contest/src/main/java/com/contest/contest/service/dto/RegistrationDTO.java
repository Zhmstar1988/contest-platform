package com.contest.contest.service.dto;

import lombok.Data;
import java.util.List;

@Data
public class RegistrationDTO {
    private Long contestId;
    private Long teamId;
    private Long leaderId;
    private String grade;           // freshman/sophomore/junior/senior
    private String discipline;      // 学科代码
    private String school;
    private List<Long> memberUserIds;
}
