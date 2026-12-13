-- ClickHouse schema for contest-platform
-- MergeTree wide tables for OLAP analytics + leaderboard finalization

CREATE DATABASE IF NOT EXISTS contest_local ENGINE = Memory;

-- ============================================================
-- Final Leaderboard (from Redis Sorted Set finalized → CH MergeTree)
-- ============================================================
CREATE TABLE IF NOT EXISTS contest_local.final_leaderboard
(
    contest_id       UInt64,
    track            Nullable(String),
    grade            Nullable(String),
    rank_no          UInt32,
    team_id          UInt64,
    team_name        String,
    student_ids      Array(UInt64),
    score_total      Decimal(5,2),
    score_weighted   Decimal(5,2),
    score_final      Decimal(5,2),
    judge_count      UInt8,
    category         String,
    announcement_at  DateTime,
    snapshot_id      String,
    create_time      DateTime DEFAULT now()
)
ENGINE = MergeTree()
PARTITION BY (contest_id, toYYYYMM(announcement_at))
ORDER BY (contest_id, track, grade, rank_no)
TTL create_time + INTERVAL 3 YEAR
SETTINGS index_granularity = 8192;

-- ============================================================
-- Registration funnel analytics
-- ============================================================
CREATE TABLE IF NOT EXISTS contest_local.registration_analytics
(
    contest_id         UInt64,
    track              String,
    register_count     UInt32,
    submit_count       UInt32,
    judge_count        UInt32,
    final_count        UInt32,
    register_at        DateTime,
    finish_at          DateTime,
    grade_distribution String,   -- JSON {"freshman":10,"junior":5}
    college_distribution String,
    create_time        DateTime DEFAULT now()
)
ENGINE = ReplacingMergeTree(create_time)
PARTITION BY toYYYYMM(register_at)
ORDER BY (contest_id, track);

-- ============================================================
-- Daily API access logs
-- ============================================================
CREATE TABLE IF NOT EXISTS contest_local.api_access_log
(
    trace_id         String,
    user_id          Nullable(UInt64),
    role             Nullable(String),
    service          String,
    method           String,
    path             String,
    status_code      UInt16,
    response_time_ms UInt32,
    client_ip        String,
    user_agent       String,
    gray_tag         Nullable(String),
    log_date         Date MATERIALIZED toDate(log_time),
    log_time         DateTime DEFAULT now()
)
ENGINE = MergeTree()
PARTITION BY toYYYYMM(log_time)
ORDER BY (log_time, service, path);

-- ============================================================
-- Judge scoring quality
-- ============================================================
CREATE TABLE IF NOT EXISTS contest_local.judge_scoring
(
    contest_id    UInt64,
    judge_id      UInt64,
    dimension_id  String,
    avg_score     Decimal(5,2),
    score_stddev  Decimal(5,2),
    count         UInt32,
    period        Date,
    create_time   DateTime DEFAULT now()
)
ENGINE = AggregatingMergeTree()
PARTITION BY toYYYYMM(period)
ORDER BY (contest_id, judge_id, dimension_id, period)
SETTINGS index_granularity = 8192;
