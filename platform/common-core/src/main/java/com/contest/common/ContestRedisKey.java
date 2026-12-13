package com.contest.common;

public final class ContestRedisKey {
    private ContestRedisKey() {}

    public static String CONTEST_HOT_TOP = "CONTEST_HOT_TOP";               // ZSet
    public static String CONTEST_INFO = "CONTEST_INFO:%d";                  // Hash
    public static String CONTEST_STOCK = "CONTEST_STOCK:%d";                // String (remaining slots)

    public static String SUBMISSION_SIMHASH = "SUBMISSION_SIMHASH:%s";      // String 64-bit int hex
    public static String SUBMISSION_IDEMPOTENT = "ORDER_IDEMPOTENT:%d:%d:%d";

    public static String LEADERBOARD_TOTAL = "LEADERBOARD:%d";              // ZSet contestId
    public static String LEADERBOARD_TRACK = "LEADERBOARD:%d:%s";           // ZSet contestId:trackId
    public static String LEADERBOARD_GRADE = "LEADERBOARD_GRADE:%d:%s";     // ZSet contestId:grade

    public static String TEAM_INVITE_LOCK = "TEAM_INVITE_LOCK:%d:%d";       // contestId:userId
    public static String JUDGE_ASSIGN_LOCK = "JUDGE_ASSIGN_LOCK:%d";        // contestId
    public static String SCORE_SUBMIT = "SCORE_SUBMIT:%d:%d:%d";            // submissionId:judgeId:dimensionId

    public static String USER_HOT = "USER_HOT:%d";                          // Hash hot user cache
    public static String TOKEN_BLACKLIST = "TOKEN_BLACKLIST:%s";            // String jti

    public static String NOTIFICATION_PREF = "NOTIFICATION_PREF:%d";        // Hash userId

    public static String EMERGENCY_STOP = "OPS_EMERGENCY_STOP";             // String bool
    public static String CONTEST_GRAY = "OPS_CONTEST_GRAY:%d";              // String json
}
