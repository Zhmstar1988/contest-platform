package com.contest.common;

import lombok.Getter;

@Getter
public enum ErrorCode {
    SUCCESS(200, "success"),
    BAD_REQUEST(400, "bad request"),
    UNAUTHORIZED(401, "unauthorized"),
    FORBIDDEN(403, "forbidden"),
    NOT_FOUND(404, "not found"),
    CONFLICT(409, "conflict"),
    TOO_MANY_REQUESTS(429, "too many requests"),
    INTERNAL_ERROR(500, "internal error"),
    SERVICE_UNAVAILABLE(503, "service unavailable"),

    // Auth 10xx
    TOKEN_EXPIRED(1001, "token expired"),
    TOKEN_INVALID(1002, "token invalid"),
    USER_LOCKED(1003, "user locked"),
    LOGIN_FAILED(1004, "login failed"),
    CAPTCHA_ERROR(1005, "captcha error"),

    // User 20xx
    USER_NOT_FOUND(2001, "user not found"),
    USER_EXISTS(2002, "user already exists"),
    STUDENT_NOT_FOUND(2003, "student not found"),
    TEACHER_NOT_FOUND(2004, "teacher not found"),

    // Contest 30xx
    CONTEST_NOT_FOUND(3001, "contest not found"),
    CONTEST_NOT_PUBLISHED(3002, "contest not published"),
    CONTEST_REG_CLOSED(3003, "registration closed"),
    CONTEST_DEADLINE_PASSED(3004, "deadline passed"),
    CONTEST_FULL(3005, "contest full"),
    ELIGIBILITY_CHECK_FAILED(3006, "eligibility check failed"),

    // Team 40xx
    TEAM_NOT_FOUND(4001, "team not found"),
    TEAM_FULL(4002, "team full"),
    TEAM_NOT_LEADER(4003, "not team leader"),
    ALREADY_IN_TEAM(4004, "already in a team"),
    DUPLICATE_INVITE(4005, "duplicate invite"),

    // Submission 50xx
    SUBMISSION_NOT_FOUND(5001, "submission not found"),
    SIMILARITY_DETECTED(5002, "similarity detected"),
    VERSION_CONFLICT(5003, "version conflict"),

    // Judge 60xx
    JUDGE_NOT_ASSIGNED(6001, "judge not assigned"),
    DUPLICATE_SCORE(6002, "duplicate score submission"),
    SCORE_OUT_OF_RANGE(6003, "score out of range"),

    // Leaderboard 70xx
    LEADERBOARD_NOT_FOUND(7001, "leaderboard not found"),

    // Search 80xx
    SEARCH_ERROR(8001, "search error"),

    // Notification 90xx
    NOTIFICATION_SEND_FAILED(9001, "send failed"),

    // Ops 95xx
    EMERGENCY_STOP(9501, "emergency stop triggered");

    private final int code;
    private final String msg;
    ErrorCode(int c, String m) { code = c; msg = m; }
}
