# 01. 系统概览 — 单体到 12 微服务平台

## 原始单体

| 项目 | 说明 |
|------|------|
| 名称 | springboot035 学科竞赛管理 |
| 框架 | Spring Boot 2.2.2 + MyBatis-Plus 2.3 |
| 包名 | com.* |
| 数据库 | 单一 MySQL 库 9 张业务表 |
| 功能 | 学生/教师/赛项信息/赛项报名/奖项统计/新闻 |

### 原始问题
- 所有逻辑耦合在一个 JAR 里（~10MB）
- 所有请求路由到同一个 Tomcat 线程池
- 无法独立扩展（报名高峰 vs 评委打分完全不同量级）
- 单点数据库（报名/提交/打分/排行榜写冲突严重）
- 无分布式锁 / 无分布式事务 / 无服务治理

## 新平台：contest-platform

`
┌─────────────────────────────────────────────────────────────────────┐
│                         客户端层                                      │
│  ┌──────────────┐  ┌──────────────┐  ┌────────────────────────────┐ │
│  │  web-c (Vue3) │  │ console (Vue3)│  │  移动端 / OpenAPI 消费方  │ │
│  └──────┬───────┘  └──────┬───────┘  └──────────────┬─────────────┘ │
│         └─────────────────┼─────────────────────────┘               │
│                           ▼                                          │
│  ┌──────────────────────────────────────────────────────────────┐    │
│  │                   Gateway (8080)                              │    │
│  │   JWT RS256 + Sentinel + 灰度 + Rate Limit + WAF             │    │
│  └────┬───┬───┬───┬───┬───┬───┬───┬───┬───┬───┬───┬────────────┘    │
│       │   │   │   │   │   │   │   │   │   │   │   │                 │
│       ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼                 │
│  ┌───────────────────────────────────────────────────────────────┐  │
│  │  auth user contest team project submission judge leaderboard   │  │
│  │  (8081) (8082) (8083) (8084) (8085) (8086)      (8087) (8088)  │  │
│  │                                                                │  │
│  │  search notification ops                                       │  │
│  │  (8089) (8090) (8091)                                          │  │
│  └───────────────────┬──────────────────┬────────────────────────┘  │
│                      ▼                  ▼                            │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │   Nacos   Sentinel   Seata   RocketMQ   Redis7   MySQL8      │   │
│  │   ES8     MinIO      ClickHouse   Prometheus   Grafana        │   │
│  └──────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────┘
`

### 技术栈对比

| 维度 | 原始单体 | contest-platform |
|------|---------|------------------|
| Spring | 2.2.2 | **3.2.5** |
| Cloud | 无 | **Spring Cloud 2023.0.1 + Alibaba 2023.0.1.0** |
| DB | 单库单表 | **MySQL 8 + ShardingSphere 4库4表/16表 + ClickHouse** |
| Cache | 无 | **Redis7 Cluster 6 + Redisson + Caffeine** |
| 消息 | 无 | **RocketMQ 5.2.0 (25+ Topic + DLQ)** |
| 分布式事务 | 无 | **Seata 2.0 AT** |
| 服务治理 | 无 | **Nacos + Sentinel 1.8.6** |
| 对象存储 | 本地文件夹 | **MinIO 4 节点分布式** |
| 搜索 | 无 | **ES 8.13 + IK 中文分词 + completion suggest** |
| 安全 | Shiro 1.3.2 | **OAuth2 + JWT RS256 + RBAC + 风控** |
| 可观测 | 无 | **OpenTelemetry 1.35 + Prometheus + Grafana + Loki + SkyWalking** |
| 部署 | java -jar | **Docker Compose → Helm → K8s + Istio + ArgoCD** |
| CI/CD | 手动 | **Jenkins + GitHub Actions (4 workflows)** |

## 12 微服务职责

| # | 服务 | 端口 | Bounded Context | 核心能力 |
|---|------|------|-----------------|---------|
| 1 | gateway | 8080 | 统一入口 | JWT/RS256 + Sentinel + 灰度 + WAF |
| 2 | auth | 8081 | 身份认证 | OAuth2 双 Token + RBAC(5角色) + 风控 5次锁30min |
| 3 | user | 8082 | 用户域 | 学生/教师/评委注册 + Caffeine 热用户缓存 |
| 4 | contest | 8083 | 竞赛发布 | 发布/报名/截止/取消 + ShardingSphere 4库4表 |
| 5 | team | 8084 | 组队域 | 创建/邀请/解散 + Redis 原子锁防重复邀请 |
| 6 | project | 8085 | 作品域 | 提交/版本/MinIO + Seata AT + Outbox CDC → ES |
| 7 | submission | 8086 | 提交域 | Seata AT 主协调 + SimHash 64-bit 查重 |
| 8 | judge | 8087 | 评审域 | 多维评分+权重 + Redis SETNX 幂等打分 |
| 9 | leaderboard | 8088 | 排行榜域 | Redis Sorted Set + ClickHouse + 分赛道/分年级 |
| 10 | search | 8089 | 搜索域 | ES8 + IK 双分词 + completion suggest + 聚合 |
| 11 | notification | 8090 | 通知域 | SMS/Email/WebSocket/站内信 + DLQ + 订阅 |
| 12 | ops | 8091 | 运维域 | 健康探针 + Sentinel 热编辑 + 紧急停服 |

## 为什么 12 个服务？

1. **独立扩缩容** — 报名高峰只有 contest/team 忙，排行榜只在截止后忙
2. **故障隔离** — Submission 提交 Bug 不会影响 User 登录
3. **数据隔离** — 每个服务独立 MySQL schema
4. **团队自治** — 不同团队可以独立发布
5. **技术异构** — gateway 用 WebFlux，其他用 MVC；project 用 MinIO，leaderboard 用 ClickHouse
6. **边界清晰** — DDD 限界上下文

## 参考架构风格

- 微服务 + API Gateway + 事件驱动 (RocketMQ)
- CQRS (contest search 读模型 via Outbox CDC)
- Saga + Seata AT 混合一致性
- 数据库分片 (ShardingSphere contestId hash)
- Sorted Set 实时 + ClickHouse 最终 (leaderboard)
- Multi-tenancy via contestId / X-Gray-Tag header
- Zero-trust: Istio mTLS + AuthorizationPolicy
