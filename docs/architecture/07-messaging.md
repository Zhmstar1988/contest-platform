# 07. 消息架构 — RocketMQ 5.2.0

## Topic 列表 (25+)

| Topic | 生产者 | 消费者 | 触发时机 |
|-------|--------|--------|---------|
| CONTEST_PUBLISHED | contest | search, notification | 竞赛发布 |
| CONTEST_UPDATED | contest | search, leaderboard | 竞赛修改 |
| CONTEST_CANCELLED | contest | team, submission, notification | 竞赛取消 |
| CONTEST_REGISTRATION_OPENED | contest | notification | 报名开启 |
| CONTEST_REGISTRATION_CLOSED | contest | contest, leaderboard | 报名截止 |
| TEAM_CREATED | team | contest, notification | 队伍创建 |
| TEAM_MEMBER_INVITED | team | notification | 邀请发送 |
| TEAM_DISSOLVED | team | submission, notification | 队伍解散 |
| PROJECT_SUBMITTED | project | submission, search | 作品提交 |
| PROJECT_VERSIONED | project | search | 版本更新 |
| PROJECT_APPROVED | project | notification | 审核通过 |
| PROJECT_REJECTED | project | notification | 审核拒绝 |
| SUBMISSION_CREATED | submission | search, notification | 新提交 |
| SUBMISSION_SIMILARITY_FLAGGED | submission | ops, notification | 查重疑似 |
| SUBMISSION_LOCKED_FOR_JUDGING | submission | judge | 锁定评审 |
| JUDGE_ASSIGNED | ops | judge, notification | 评委分配 |
| JUDGE_SCORE_SUBMITTED | judge | leaderboard | 评分提交 |
| JUDGE_ALL_SCORES_IN | judge | leaderboard, notification | 所有评完 |
| LEADERBOARD_UPDATE_EVENT | leaderboard | search | 榜单更新 |
| LEADERBOARD_FINALIZED | leaderboard | notification | 最终榜单 |
| NOTIFICATION_SEND | notification | notification-self | 发送请求 |

## 消息顺序保证

- **同一 contestId 内** — shardingKey = contestId % brokerCount 保证有序
- **Leaderboard 更新** — 单 Track 内按 submission 顺序更新

## 死信队列 (DLQ)

`
正常消费 → 失败 → 重试 16 次 (level 0-15)
                    ↓
                  死信队列 %DLQ%
                    ↓
                ops 告警 + 人工处理
`

## 消费幂等

- Redis SETNX key = CONSUMER_IDEMPOTENT:{topic}:{msgId} TTL 24h
- Seata GlobalLock 兜底（跨服务去重）
- Outbox + 定时扫描补偿 (5 分钟一次)
