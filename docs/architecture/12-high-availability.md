# 12. 高可用架构

## SLA 承诺

| 层级 | SLA | RPO | RTO |
|------|-----|-----|-----|
| 网关层 (Gateway) | 99.99% | - | < 1 min |
| 应用层 (12 services) | 99.95% | - | < 5 min |
| 数据层 (MySQL) | 99.99% | < 1s | < 5 min |
| 缓存层 (Redis) | 99.9% | < 5s | < 1 min |
| 搜索层 (ES) | 99.9% | < 1s | < 30 min |
| 消息层 (RocketMQ) | 99.95% | < 1s | < 3 min |
| 对象存储 (MinIO) | 99.9% | < 1h | < 30 min |
| 分析层 (ClickHouse) | 99% | < 1h | < 10 min |
| 整体 | 99.95% | - | < 5 min |

## 健康检查矩阵

| 服务 | Liveness | Readiness | Startup |
|------|----------|-----------|---------|
| Gateway | /actuator/health/liveness | /actuator/health/readiness | 30s |
| 全部应用 | /actuator/health/liveness | /actuator/health/readiness | 60s |
| 全部探针 | 每 10s / 5s | 3 次失败重启/摘除 | - |
| DB | MySQL /actuator/health/db | - | - |
| Redis | Redis ping | - | - |
| ES | /_cluster/health | - | - |
| RocketMQ | namesrv + broker 健康检查 | - | - |

## PodDisruptionBudget

`yaml
# 每个服务 minAvailable: 1
# 保证即使滚动更新/节点维护也至少 1 个 Pod 可用
apiVersion: policy/v1
kind: PodDisruptionBudget
spec:
  minAvailable: 1
  selector:
    matchLabels:
      app: contest-contest
`

## 滚动发布策略

`yaml
spec:
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxUnavailable: 0          # 保证不断服
      maxSurge: 25%              # 先启新 Pod 再摘旧 Pod
`

## preStop 优雅关闭

`yaml
spec:
  terminationGracePeriodSeconds: 60
  preStop:
    exec:
      command: ["/bin/sh", "-c", "sleep 15"]  # 让 K8s 先摘除 Service
`

## 熔断矩阵

| 调用方 → 被调用方 | 熔断 | 降级 | 隔离 |
|-------------------|------|------|------|
| Gateway → 全部 | Sentinel 全局 | 返回 503 + 重试 | 每路由独立线程池 |
| contest → team | Sentinel | 返回 队伍创建失败 | 并发控制 |
| submission → project | Seata 自动回滚 | - | 全局锁 |
| judge → submission | Sentinel | - | - |
| leaderboard → judge | Sentinel | 缓存上一次榜单 | - |
| 全部 → MySQL | Sentinel | 降级返回缓存 | HikariCP 连接池 |
| 全部 → Redis | Redisson | - | - |

## 灾难恢复

| 级别 | 场景 | 恢复方式 | 目标 |
|------|------|---------|------|
| L1 Pod 挂 | K8s 自动重启 | - | 1 分钟 |
| L2 Node 挂 | K8s 调度新 Node | ArgoCD 自动对齐 | 5 分钟 |
| L3 AZ 挂 | K8s 跨 AZ 调度 + 多副本 | 自动 | 15 分钟 |
| L4 Region 挂 | ArgoCD 切换第二 Region | 手动 + 自动化 | 30 分钟 |
| L5 MySQL 主库挂 | 主从切换 + GTID | sentinel 自动 / DBA | 5 分钟 |
| L6 Redis Cluster 半挂 | 自动故障转移 | sentinel 自动 | 1 分钟 |
| L7 RocketMQ Broker 挂 | namesrv 摘除 broker | 自动 | 3 分钟 |
| L8 紧急停服 | Redis ops.emergency_stop = true | ops 服务广播 + 熔断 | 10 秒 |
