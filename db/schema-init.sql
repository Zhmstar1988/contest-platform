-- ============================================================
-- contest-platform Schema Init
-- 12 business databases + seata + nacos_config + contest_ops
-- MySQL 8.0.33 / utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS contest_auth          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_user          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_db_0          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_db_1          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_db_2          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_db_3          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_team          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_project       DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_submission    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_judge         DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_leaderboard   DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_search        DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_notification  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_ops           DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_seata         DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS nacos_config          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contest_init          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE contest_init;

-- ============================================================
-- USER tables (Student / Teacher / Judge)
-- ============================================================

CREATE TABLE IF NOT EXISTS sys_user (
    id            BIGINT       NOT NULL,
    username      VARCHAR(64)  NOT NULL,
    password      VARCHAR(128) NOT NULL COMMENT 'BCrypt hash',
    phone         VARCHAR(32),
    email         VARCHAR(128),
    avatar_url    VARCHAR(512),
    role          VARCHAR(32)  NOT NULL COMMENT 'admin/teacher/student/contestant/judge',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1 active 0 disabled 2 locked',
    login_fail_cnt INT         DEFAULT 0,
    locked_until  DATETIME,
    last_login_at DATETIME,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_phone (phone),
    KEY idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Users (all roles)';

CREATE TABLE IF NOT EXISTS student (
    id            BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL,
    student_no    VARCHAR(64)  NOT NULL,
    real_name     VARCHAR(64)  NOT NULL,
    gender        VARCHAR(16),
    school        VARCHAR(128),
    college       VARCHAR(128),
    major         VARCHAR(128),
    grade         VARCHAR(32)  COMMENT 'freshman/sophomore/junior/senior',
    class_name    VARCHAR(64),
    resume_url    VARCHAR(512),
    skill_tags    JSON,
    gpa           DECIMAL(3,2),
    total_score   INT          DEFAULT 0 COMMENT '累计获奖积分',
    heat_score    BIGINT       DEFAULT 0 COMMENT '热度分 用于Redis ZSet排名',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_school_grade (school, grade),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Students';

CREATE TABLE IF NOT EXISTS teacher (
    id            BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL,
    teacher_no    VARCHAR(64)  NOT NULL,
    real_name     VARCHAR(64)  NOT NULL,
    gender        VARCHAR(16),
    school        VARCHAR(128),
    college       VARCHAR(128),
    title         VARCHAR(64)  COMMENT '讲师/副教授/教授',
    research_area VARCHAR(512),
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_teacher_no (teacher_no),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Teachers';

CREATE TABLE IF NOT EXISTS judge (
    id            BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL,
    real_name     VARCHAR(64)  NOT NULL,
    organization  VARCHAR(128),
    title         VARCHAR(64),
    expert_area   VARCHAR(512),
    rating        DECIMAL(2,1) DEFAULT 5.0,
    total_judged  INT          DEFAULT 0,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_rating (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Judges';

CREATE TABLE IF NOT EXISTS oauth2_token (
    id            BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL,
    access_token  VARCHAR(512) NOT NULL,
    refresh_token VARCHAR(512),
    jti           VARCHAR(128) NOT NULL,
    scope         VARCHAR(256),
    client_id     VARCHAR(64),
    expired_at    DATETIME     NOT NULL,
    revoked       TINYINT      DEFAULT 0,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_jti (jti),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OAuth2 tokens';

-- ============================================================
-- CONTEST tables (sharded 4db4tbl by contestId)
-- ============================================================
CREATE TABLE IF NOT EXISTS contest (
    id               BIGINT       NOT NULL,
    name             VARCHAR(256) NOT NULL,
    code             VARCHAR(64)  NOT NULL,
    category         VARCHAR(64)  COMMENT 'innovation/programming/robotics/etc',
    track            VARCHAR(64)  COMMENT '赛道',
    level            VARCHAR(32)  COMMENT 'school/provincial/national/international',
    type             VARCHAR(32)  COMMENT 'individual/team',
    max_team_size    INT          DEFAULT 5,
    min_team_size    INT          DEFAULT 1,
    max_registrations INT         DEFAULT 10000,
    current_registrations INT    DEFAULT 0,
    registration_open_at  DATETIME,
    registration_deadline DATETIME,
    submission_deadline DATETIME,
    judging_deadline  DATETIME,
    announcement_at   DATETIME,
    status            VARCHAR(32)  NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/PUBLISHED/REGISTERING/REG_CLOSED/SUBMITTING/JUDGING/FINISHED/CANCELLED',
    description       MEDIUMTEXT,
    rules             MEDIUMTEXT,
    cover_image_url   VARCHAR(512),
    organizer         VARCHAR(256),
    contact_phone     VARCHAR(32),
    contact_email     VARCHAR(128),
    award_description MEDIUMTEXT,
    eligibility_json  JSON         COMMENT '学科限制/年级限制/往届获奖限制',
    hot_score         BIGINT       DEFAULT 0 COMMENT '热度分',
    version           INT          DEFAULT 0,
    create_by         BIGINT,
    create_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted           TINYINT      DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_code (code),
    KEY idx_status (status),
    KEY idx_deadline (registration_deadline)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Contests';

CREATE TABLE IF NOT EXISTS contest_track (
    id            BIGINT       NOT NULL,
    contest_id    BIGINT       NOT NULL,
    track_code    VARCHAR(64)  NOT NULL,
    track_name    VARCHAR(128) NOT NULL,
    description   VARCHAR(512),
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_contest (contest_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Contest tracks';

-- ============================================================
-- TEAM tables (sharded 4db2tbl by contestId)
-- ============================================================
CREATE TABLE IF NOT EXISTS team (
    id            BIGINT       NOT NULL,
    contest_id    BIGINT       NOT NULL,
    name          VARCHAR(128) NOT NULL,
    code          VARCHAR(64)  NOT NULL COMMENT '自动生成 用于展示',
    leader_id     BIGINT       NOT NULL,
    leader_user_id BIGINT      NOT NULL,
    status        VARCHAR(32)  NOT NULL DEFAULT 'CREATED' COMMENT 'CREATED/FULL/DISSOLVED',
    member_count  INT          DEFAULT 1,
    max_members   INT          DEFAULT 5,
    track         VARCHAR(64),
    slogan        VARCHAR(256),
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_contest (contest_id),
    KEY idx_leader (leader_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Teams';

CREATE TABLE IF NOT EXISTS team_member (
    id            BIGINT       NOT NULL,
    team_id       BIGINT       NOT NULL,
    contest_id    BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL,
    role          VARCHAR(32)  NOT NULL DEFAULT 'MEMBER' COMMENT 'LEADER/MEMBER',
    join_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_team (team_id),
    KEY idx_user (user_id, contest_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Team members';

CREATE TABLE IF NOT EXISTS team_invite (
    id            BIGINT       NOT NULL,
    team_id       BIGINT       NOT NULL,
    contest_id    BIGINT       NOT NULL,
    inviter_id    BIGINT       NOT NULL,
    invitee_id    BIGINT       NOT NULL,
    status        VARCHAR(32)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/ACCEPTED/DECLINED/EXPIRED/CANCELLED',
    expire_at     DATETIME     NOT NULL,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_team (team_id),
    KEY idx_invitee (invitee_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Team invites';

-- ============================================================
-- PROJECT / SUBMISSION (sharded 4db16tbl by contestId)
-- ============================================================
CREATE TABLE IF NOT EXISTS project (
    id            BIGINT       NOT NULL,
    contest_id    BIGINT       NOT NULL,
    team_id       BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL COMMENT 'submitter',
    track         VARCHAR(64),
    title         VARCHAR(256) NOT NULL,
    summary       VARCHAR(1024),
    description   MEDIUMTEXT,
    cover_url     VARCHAR(512),
    minio_bucket  VARCHAR(128),
    minio_object  VARCHAR(512),
    file_size     BIGINT,
    mime_type     VARCHAR(128),
    version       INT          DEFAULT 1,
    status        VARCHAR(32)  NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/SUBMITTED/APPROVED/REJECTED',
    current_submission_id BIGINT,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_contest_team (contest_id, team_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Projects (works)';

CREATE TABLE IF NOT EXISTS submission (
    id            BIGINT       NOT NULL,
    contest_id    BIGINT       NOT NULL,
    team_id       BIGINT       NOT NULL,
    project_id    BIGINT       NOT NULL,
    version       INT          NOT NULL DEFAULT 1,
    simhash       VARCHAR(16)  COMMENT '16 hex of 64-bit SimHash',
    simhash_hamming INT       COMMENT 'if similarity flagged - hamming distance with nearest match',
    similarity_flagged TINYINT  DEFAULT 0,
    similar_to_id BIGINT       COMMENT 'nearest similar submission id',
    score_total   DECIMAL(5,2),
    score_weighted DECIMAL(5,2),
    score_final   DECIMAL(5,2),
    judge_count   INT          DEFAULT 0,
    judge_total   INT          DEFAULT 0,
    status        VARCHAR(32)  NOT NULL DEFAULT 'SUBMITTED' COMMENT 'SUBMITTED/SIMILARITY_REVIEW/JUDGING/SCORED/FINALIZED/DISQUALIFIED',
    locked_for_judging TINYINT DEFAULT 0,
    locked_by     VARCHAR(64),
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_contest_team (contest_id, team_id),
    KEY idx_project (project_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Submissions';

CREATE TABLE IF NOT EXISTS outbox_event (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    aggregate_type VARCHAR(64) NOT NULL,
    aggregate_id  BIGINT       NOT NULL,
    event_type    VARCHAR(128) NOT NULL,
    payload       JSON         NOT NULL,
    status        VARCHAR(32)  NOT NULL DEFAULT 'PENDING',
    published_at  DATETIME,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Outbox CDC events';

-- ============================================================
-- JUDGE tables
-- ============================================================
CREATE TABLE IF NOT EXISTS judge_assignment (
    id            BIGINT       NOT NULL,
    contest_id    BIGINT       NOT NULL,
    judge_id      BIGINT       NOT NULL,
    judge_user_id BIGINT       NOT NULL,
    track         VARCHAR(64),
    assigned_role VARCHAR(32)  DEFAULT 'JUDGE' COMMENT 'CHAIR/JUDGE',
    conflict_detected TINYINT DEFAULT 0,
    status        VARCHAR(32)  NOT NULL DEFAULT 'ASSIGNED' COMMENT 'ASSIGNED/ACCEPTED/DECLINED',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_contest (contest_id),
    KEY idx_judge (judge_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Judge assignments';

CREATE TABLE IF NOT EXISTS judge_score (
    id            BIGINT       NOT NULL,
    contest_id    BIGINT       NOT NULL,
    submission_id BIGINT       NOT NULL,
    judge_id      BIGINT       NOT NULL,
    dimension_id  VARCHAR(64)  NOT NULL COMMENT '创意度/技术实现/完成度 等维度key',
    dimension_name VARCHAR(64) NOT NULL,
    weight        DECIMAL(5,4) NOT NULL,
    score         DECIMAL(5,2) NOT NULL,
    comment       TEXT,
    version       INT          DEFAULT 1,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_unique_score (submission_id, judge_id, dimension_id),
    KEY idx_submission (submission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Judge scores per dimension';

CREATE TABLE IF NOT EXISTS judge_score_dimension (
    id            BIGINT       NOT NULL,
    contest_id    BIGINT       NOT NULL,
    dimension_key VARCHAR(64)  NOT NULL,
    dimension_name VARCHAR(64) NOT NULL,
    weight        DECIMAL(5,4) NOT NULL,
    description   VARCHAR(512),
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_contest (contest_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Judge scoring dimensions per contest';

-- ============================================================
-- LEADERBOARD tables
-- ============================================================
CREATE TABLE IF NOT EXISTS leaderboard_snapshot (
    id            BIGINT       NOT NULL,
    contest_id    BIGINT       NOT NULL,
    track         VARCHAR(64),
    rank_no       INT          NOT NULL,
    team_id       BIGINT       NOT NULL,
    team_name     VARCHAR(128),
    score_total   DECIMAL(5,2),
    score_weighted DECIMAL(5,2),
    grade         VARCHAR(32)  COMMENT '分年级榜单',
    snapshot_at   DATETIME     NOT NULL,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_contest (contest_id, track, rank_no),
    KEY idx_team (team_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Leaderboard snapshots';

-- ============================================================
-- NOTIFICATION tables
-- ============================================================
CREATE TABLE IF NOT EXISTS notification (
    id            BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL,
    channel       VARCHAR(32)  NOT NULL COMMENT 'EMAIL/SMS/WEBSOCKET/IN_APP',
    type          VARCHAR(64)  NOT NULL COMMENT 'CONTEST_REGISTERED/SUBMISSION_RECEIVED/JUDGE_ASSIGNED/RANK_PUBLISHED',
    title         VARCHAR(256),
    content       TEXT,
    biz_type      VARCHAR(64),
    biz_id        BIGINT,
    status        VARCHAR(32)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SENT/FAILED',
    sent_at       DATETIME,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted       TINYINT      DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_user_type (user_id, type),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Notifications';

CREATE TABLE IF NOT EXISTS notification_preference (
    id            BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL,
    type          VARCHAR(64)  NOT NULL,
    email_enabled TINYINT      DEFAULT 1,
    sms_enabled   TINYINT      DEFAULT 0,
    ws_enabled    TINYINT      DEFAULT 1,
    inapp_enabled TINYINT      DEFAULT 1,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_type (user_id, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Notification preferences';

-- ============================================================
-- OPS / AUDIT tables
-- ============================================================
CREATE TABLE IF NOT EXISTS audit_log (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    user_id       BIGINT,
    username      VARCHAR(64),
    module        VARCHAR(64),
    action        VARCHAR(64),
    target_type   VARCHAR(64),
    target_id     VARCHAR(64),
    request_body  JSON,
    response_code INT,
    ip            VARCHAR(64),
    trace_id      VARCHAR(128),
    duration_ms   INT,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_module (user_id, module),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Audit log';

CREATE TABLE IF NOT EXISTS ops_config (
    id            BIGINT       NOT NULL,
    key_name      VARCHAR(128) NOT NULL,
    value_text    TEXT,
    env           VARCHAR(32)  NOT NULL DEFAULT 'dev',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_key_env (key_name, env)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Ops runtime config';

-- ============================================================
-- SEATA undo_log (SEATA AT 模式需要)
-- ============================================================
CREATE TABLE IF NOT EXISTS contest_seata.undo_log (
    branch_id    BIGINT       NOT NULL,
    xid          VARCHAR(128) NOT NULL,
    context      VARCHAR(128) NOT NULL,
    rollback_info LONGBLOB     NOT NULL,
    log_status   INT          NOT NULL,
    log_created  DATETIME     NOT NULL,
    log_modified DATETIME     NOT NULL,
    PRIMARY KEY (branch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Seata undo log';
