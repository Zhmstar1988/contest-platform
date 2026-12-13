# 06. 缓存架构

## Redis 7 Cluster 6 节点拓扑

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  redis-7001  │◄──►│  redis-7002  │◄──►│  redis-7003  │
│  (master)    │     │  (master)    │     │  (master)    │
└──────┬───────┘     └──────┬───────┘     └──────┬───────┘
       │ replica              │ replica              │ replica
       ▼                      ▼                      ▼
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  redis-7004  │     │  redis-7005  │     │  redis-7006  │
└──────────────┘     └──────────────┘     └──────────────┘
```

## 全部 Redis Key 定义

| Key Pattern | 类型 | TTL | 用途 |
|-------------|------|-----|------|
| `CONTEST_HOT_TOP` | ZSet | 永久 | 所有竞赛热度排行榜 |
| `CONTEST_INFO:{id}` | Hash | 30 min | 竞赛详情热缓存 |
| `CONTEST_STOCK:{id}` | String | 永久 | 剩余报名名额（原子扣减） |
| `SUBMISSION_SIMHASH:{hex}` | String | 永久 | SimHash 64-bit 值 |
| `LEADERBOARD:{cid}` | ZSet | 永久 | 实时排行榜总分 |
| `LEADERBOARD:{cid}:{track}` | ZSet | 永久 | 分赛道实时排行 |
| `LEADERBOARD_GRADE:{cid}:{grade}` | ZSet | 永久 | 分年级实时排行 |
| `TEAM_INVITE_LOCK:{cid}:{uid}` | String | 10 s | 成员邀请排他锁 |
| `JUDGE_ASSIGN_LOCK:{cid}` | String | 30 s | 评委分配防冲突 |
| `SCORE_SUBMIT:{sid}:{jid}:{dim}` | String | 永久 | 打分幂等 SETNX |
| `ORDER_IDEMPOTENT:{uid}:{cid}:{tid}` | String | 30 min | 报名接口幂等 |
| `TOKEN_BLACKLIST:{jti}` | String | Token 剩余 | JWT 黑名单 |
| `USER_HOT:{uid}` | Hash | 5 min | 热用户缓存 (Caffeine L1 + Redis L2) |
| `NOTIFICATION_PREF:{uid}` | Hash | 永久 | 通知偏好订阅 |
| `OPS_EMERGENCY_STOP` | String | 永久 | 紧急停服开关 |
| `OPS_CONTEST_GRAY:{cid}` | String | 永久 | 竞赛灰度开关 |

## Lua 原子脚本

### team_lock.lua — 成员邀请排他

```lua
-- KEY[1]: TEAM_INVITE_LOCK:{cid}:{uid}
-- ARGV[1]: lock owner (userId)
-- ARGV[2]: lease seconds
if redis.call('EXISTS', KEYS[1]) == 1 then
    return 0  -- already locked
end
redis.call('SET', KEYS[1], ARGV[1], 'EX', ARGV[2])
return 1
```

### judge_assign.lua — 评委分配防冲突

```lua
-- KEY[1]: JUDGE_ASSIGN_LOCK:{cid}
-- KEY[2]: JUDGE_CONFLICT:{cid}:{judgeId}
if redis.call('EXISTS', KEYS[1]) == 1 then
    return -1
end
redis.call('SETNX', KEYS[2], '1')
if redis.call('GET', KEYS[2]) == '1' then
    redis.call('SET', KEYS[1], '1', 'EX', 30)
    return 1  -- assigned
end
return 0  -- conflict
```

### score_submit.lua — 打分 SETNX 幂等

```lua
-- KEY[1]: SCORE_SUBMIT:{sid}:{jid}:{dim}
-- ARGV[1]: score value
if redis.call('SETNX', KEYS[1], ARGV[1]) == 1 then
    redis.call('EXPIRE', KEYS[1], 86400)
    return 1  -- new score
end
return 0  -- duplicate
```

## 缓存策略

| 场景 | 策略 | 实现 |
|------|------|------|
| 竞赛详情 | Cache-Aside | 读取 → 缓存 → miss → DB → 写入缓存 |
| 剩余名额 | Write-Through + Lua 原子 | 报名时 Lua 扣减，失败回滚 DB |
| 排行榜 | Write-Through | 每次评分更新 → Redis ZADD score |
| 热用户 | Caffeine (L1) + Redis (L2) | 双级缓存，Caffeine 10000 entries, 300s |

## 缓存异常处理

| 问题 | 检测 | 恢复 |
|------|------|------|
| 缓存穿透 | Bloom Filter (contest id set) | 命中 Bloom 才查 Redis/DB |
| 缓存击穿 | 互斥锁 + 逻辑过期 | 更新时 Redis SET + 30 min 后自动刷新 |
| 缓存雪崩 | 分散 TTL + 熔断 | Sentinel 降级到 DB 查询接口 |
| Redis Cluster 故障 | 健康检查 + 自动切换 | 从节点升主 + 客户端自动重连 |
