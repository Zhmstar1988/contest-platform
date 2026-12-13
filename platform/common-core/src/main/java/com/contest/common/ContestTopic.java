package com.contest.common;

public final class ContestTopic {
    private ContestTopic() {}

    // Contest lifecycle
    public static final String CONTEST_PUBLISHED = "CONTEST_PUBLISHED";
    public static final String CONTEST_UPDATED = "CONTEST_UPDATED";
    public static final String CONTEST_CANCELLED = "CONTEST_CANCELLED";
    public static final String CONTEST_REGISTRATION_OPENED = "CONTEST_REGISTRATION_OPENED";
    public static final String CONTEST_REGISTRATION_CLOSED = "CONTEST_REGISTRATION_CLOSED";

    // Team
    public static final String TEAM_CREATED = "TEAM_CREATED";
    public static final String TEAM_MEMBER_INVITED = "TEAM_MEMBER_INVITED";
    public static final String TEAM_DISSOLVED = "TEAM_DISSOLVED";
    public static final String TEAM_MEMBER_JOINED = "TEAM_MEMBER_JOINED";

    // Project / Submission
    public static final String PROJECT_SUBMITTED = "PROJECT_SUBMITTED";
    public static final String PROJECT_VERSIONED = "PROJECT_VERSIONED";
    public static final String PROJECT_APPROVED = "PROJECT_APPROVED";
    public static final String PROJECT_REJECTED = "PROJECT_REJECTED";

    public static final String SUBMISSION_CREATED = "SUBMISSION_CREATED";
    public static final String SUBMISSION_SIMILARITY_FLAGGED = "SUBMISSION_SIMILARITY_FLAGGED";
    public static final String SUBMISSION_LOCKED_FOR_JUDGING = "SUBMISSION_LOCKED_FOR_JUDGING";

    // Judge
    public static final String JUDGE_ASSIGNED = "JUDGE_ASSIGNED";
    public static final String JUDGE_SCORE_SUBMITTED = "JUDGE_SCORE_SUBMITTED";
    public static final String JUDGE_ALL_SCORES_IN = "JUDGE_ALL_SCORES_IN";

    // Leaderboard
    public static final String LEADERBOARD_UPDATE_EVENT = "LEADERBOARD_UPDATE_EVENT";
    public static final String LEADERBOARD_FINALIZED = "LEADERBOARD_FINALIZED";

    // Notification
    public static final String NOTIFICATION_SEND = "NOTIFICATION_SEND";
}
