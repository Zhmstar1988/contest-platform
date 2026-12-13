# 08. 分布式事务 — Seata AT

## 使用 Seata AT 的场景

### 场景 1: Team 创建 + 成员邀请

`
Seata AT Global Transaction
├── team.create (contest_team.team 表 INSERT)
├── contest.decreaseQuota (contest_db_*.contest 表 UPDATE)
├── teamMember.add (contest_team.team_member 表 INSERT)
└── (local) Redis 成员缓存 +1
全部成功 → commit，有失败 → 自动 undo
`

### 场景 2: Submission 创建 (最复杂)

`
Seata AT Global Transaction
├── submission.create
│   ├── version = project.version + 1 (UPDATE project)
│   ├── simhash = compute(project.content)
│   └── INSERT submission
├── (本地) Outbox: SUBMISSION_CREATED
├── Redis ZADD LEADERBOARD:{cid}:{score} = teamId
├── (本地) Redis SETNX SCORE_SUBMIT (future judge)
└── RocketMQ SUBMISSION_CREATED (send)

任一步失败 → 全部回滚
MQ send 失败 → 本地消息表 Outbox 补偿
`

## 其他一致性模式

| 场景 | 模式 | 实现 |
|------|------|------|
| Contest 发布 → Nacos Config + 通知 | Saga | contest 事务 → MQ → ops 事务 |
| Redis ZSet 榜单更新 | CQRS + 最终一致 | Seata commit 后 RocketMQ 推送 |
| ES 索引同步 | CDC Outbox | Outbox 表 → search 服务消费 |
| 紧急停服 | 本地事务 + Ops Signal | Redis 标记 + Feign 广播 |

## 四问题处理

| 问题 | 处理 |
|------|------|
| **空回滚** | Seata 自动判断 undo_log 是否存在 |
| **幂等** | Redis SETNX + 业务 ID 唯一约束 |
| **挂起** | Seata AT 2.0 默认处理 |
| **资源回滚顺序** | 按 undo_log 注册顺序反向 |

## Seata Server 部署

`yaml
# docker-compose + Nacos 注册 + MySQL undo_log
seata-server:2.0.0
- registry: nacos
- config: nacos
- store: db (contest_seata.undo_log)
`

## 事务失效场景

- 方法不是 public
- 同类调用 (proxy 被绕过)
- try-catch 吃掉了异常
- 多数据源切换后未恢复
- 远程方法必须用 @GlobalTransactional，本地 @Transactional 不生效
