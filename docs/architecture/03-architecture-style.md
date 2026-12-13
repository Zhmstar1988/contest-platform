# 03. 架构风格决策

## 决策表 (Architecture Decision Records)

| # | 决策 | 选项 | 理由 |
|---|------|------|------|
| ADR-001 | 微服务而非模块化单体 | Modular Monolith vs Microservices | 12 服务独立扩缩容 + 故障隔离 |
| ADR-002 | Spring Cloud Alibaba 而非原生 Spring Cloud | Native vs Alibaba | Nacos + Sentinel + Seata 集成度更高 |
| ADR-003 | MySQL ShardingSphere 而非 PostgreSQL Citus | ShardingSphere vs Citus | 与现有 MySQL 技术栈一致，透明分片 |
| ADR-004 | Seata AT 而非 TCC/Saga | AT vs TCC vs Saga | 自动回滚，开发成本最低，满足 90% 场景 |
| ADR-005 | RocketMQ 而非 Kafka | RocketMQ vs Kafka | 事务消息 + DLQ + 轨迹 + 中文社区活跃 |
| ADR-006 | ES Outbox CDC 而非 Canel | Outbox vs Canel | 单一语言栈，不依赖 binlog 解析 |
| ADR-007 | Redis Sorted Set 实时 + ClickHouse 最终 | SortedSet + MergeTree | 写入性能 + OLAP 灵活性 |
| ADR-008 | MinIO 分布式而非 S3 兼容 API | MinIO vs 自建对象存储 | 私有化部署 + S3 API 兼容 |
| ADR-009 | OAuth2 + JWT RS256 而非 Session | JWT vs Session | 无状态 + 网关校验 + 微服务友好 |
| ADR-010 | Istio Ambient Mesh 而非 Sidecar | Sidecar vs Ambient | 降低资源占用，简化运维 |
| ADR-011 | Helm + ArgoCD GitOps 而非 kubectl apply | GitOps vs Manual | 可追溯 + 漂移检测 + 一键回滚 |
| ADR-012 | CQRS 只在 search 域 | CQRS everywhere vs targeted | 避免过度设计，只在跨服务读场景引入 |

## 混合一致性策略

| 场景 | 一致性模型 | 技术 |
|------|-----------|------|
| Team 创建 + 成员邀请 | 强一致性 | Seata AT |
| Submission 创建 + SimHash 计算 | 强一致性 | Seata AT |
| 报名状态变更 → Redis 库存 | 最终一致性 | RocketMQ + Outbox |
| Submission 状态变更 → Leaderboard | 最终一致性 | RocketMQ |
| Project 数据变更 → ES 索引 | 最终一致性 | Outbox CDC |
| Judge 打分 → Leaderboard | 最终一致性 + Redis SETNX 幂等 | RocketMQ + Redis |

## 风险与缓解

| 风险 | 概率 | 影响 | 缓解 |
|------|------|------|------|
| Seata AT XID 跨服务失败 | 中 | 中 | fallback 到本地事务 + 补偿 |
| RocketMQ 消息丢失 | 低 | 中 | 生产者重试 + Broker 持久化 + Consumer 幂等 |
| Redis Sorted Set 内存爆炸 | 中 | 高 | 分赛道/分年级分片 + TopN 截断 |
| SimHash 误判 | 低 | 中 | Hamming ≤30 后人工审核队列 |
| ES 索引 Lag | 中 | 低 | Outbox 定时扫 + Lag 告警 |
