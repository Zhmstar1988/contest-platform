# 11. 高并发架构

## 10 万 QPS 5 层优化

### L1 — 入口层: Gateway + Sentinel

- **灰度路由** — x-gray-tag header 分流 canary 集群
- **限流规则** — contest 报名高峰期: 10000 QPS/s / 集群
- **熔断规则** — submission 下游失败 5 次 → 熔断 30s
- **降级规则** — ES 不可用 → 返回 MySQL 缓存的竞赛列表
- **WAF** — Sentinel GatewayFilter 拦截 SQLi/XSS/RCE

### L2 — 服务层: Nacos + HPA + 异步

- **Nacos 集群** — 3 节点保证注册中心高可用
- **HPA + Istio PDB** — prod: min 6 / max 50 / 70% CPU
- **异步非阻塞** — Gateway 用 WebFlux，其他用 MVC + 线程池调优
- **批量处理** — RocketMQ consumer batch-size 32, Submission 入库 batch

### L3 — 缓存层: Redis Cluster + Caffeine

- **Caffeine L1** — 热用户 (10000 entries, 300s)
- **Redis Cluster L2** — 6 节点 16GB / 节点
- **Lua 原子操作** — 扣库存、成员邀请、打分 SETNX
- **Pipeline** — 排行榜更新批量 ZADD (500 条 / pipeline)
- **ZSet TopN** — ZREMRANGEBYRANK LEADERBOARD 保留 Top 1000

### L4 — 数据层: ShardingSphere + 主从

- **ShardingSphere 4库16表** — contestId hash 64 分片
- **主从读写分离** — 读从库，写主库
- **ClickHouse 最终榜单** — MergeTree + 聚合，10 万级榜单 < 100ms
- **Batch Insert** — Submission 写入 batch 100 / transaction
- **索引优化** — 覆盖索引 + 避免回表

### L5 — 前端层: CDN + SSE + 懒加载

- **CDN** — 静态资源 90d 缓存
- **SSE** — 排行榜实时推送，减少轮询
- **Search debounce** — 搜索输入 300ms debounce
- **分页** — 默认 20 / page，最大 100

## 场景 QPS 预估

| 场景 | QPS 预估 | 优化手段 |
|------|---------|---------|
| 竞赛列表浏览 | 10,000/s | Caffeine + Redis + 静态 CDN |
| 报名提交 | 5,000/s | Seata AT + Redis 库存原子扣减 |
| 排行榜查询 | 8,000/s | Redis ZSet ZRANK (O(log N)) |
| 搜索查询 | 2,000/s | ES + completion suggest |
| 评委打分 | 1,000/s | Redis SETNX + RocketMQ 异步 |
| 通知发送 | 3,000/s | RocketMQ + DLQ + batch |

## 压测指标

| 指标 | 目标 |
|------|------|
| 单服务最大 QPS | 20,000+ |
| P99 延迟 | < 500ms |
| P999 延迟 | < 1s |
| CPU (prod) | < 70% |
| Memory (prod) | < 80% |
| 错误率 | < 0.01% |
