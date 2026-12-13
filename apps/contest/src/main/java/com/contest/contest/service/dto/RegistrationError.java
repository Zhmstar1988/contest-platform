package com.contest.contest.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationError {
    public static final RegistrationError GRADE_OUT_OF_RANGE = new RegistrationError("GRADE_OUT_OF_RANGE", "年级超出限制");
    public static final RegistrationError DISCIPLINE_NOT_ALLOWED = new RegistrationError("DISCIPLINE_NOT_ALLOWED", "学科不在允许范围");
    public static final RegistrationError PREVIOUS_WINNER_BLOCKED = new RegistrationError("PREVIOUS_WINNER_BLOCKED", "往届获奖者被限制");
    public static final RegistrationError ONLY_ONE_TEAM_PER_USER = new RegistrationError("ONLY_ONE_TEAM_PER_USER", "每人限一支队伍");
    public static final RegistrationError TEAM_FULL = new RegistrationError("TEAM_FULL", "队伍人数已满");
    public static final RegistrationError CONTEST_CLOSED = new RegistrationError("CONTEST_CLOSED", "报名已关闭");

    private String code;
    private String message;
}
