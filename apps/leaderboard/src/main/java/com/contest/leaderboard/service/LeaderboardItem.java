package com.contest.leaderboard.service;

import java.math.BigDecimal;

public class LeaderboardItem {
    private Long rank;
    private Long submissionId;
    private BigDecimal score;

    public LeaderboardItem() {}
    public LeaderboardItem(Long sid, BigDecimal s) { this.submissionId = sid; this.score = s; }

    public Long getRank() { return rank; }
    public void setRank(Long rank) { this.rank = rank; }
    public Long getSubmissionId() { return submissionId; }
    public void setSubmissionId(Long submissionId) { this.submissionId = submissionId; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
}
