# 09. 项目框架总览

## 目录结构

`
contest-platform/
├── pom.xml                          # 根 POM + 12 子模块
├── .gitignore
├── platform/
│   ├── common-core/                 # Result, ErrorCode, BizException, Snowflake
│   │                                # SimHash, Redis Key 常量, ContestContext
│   │                                # @Idempotent, @AuditLog, @RequireRole
│   └── common-starter/              # ContestAutoConfiguration + GlobalFilter
│                                    # GlobalExceptionHandler + Feign/Sentinel/Seata 自动配置
├── apps/
│   ├── gateway/ (8080)  auth/ (8081)  user/ (8082)
│   ├── contest/ (8083)  team/ (8084)  project/ (8085)
│   ├── submission/ (8086)  judge/ (8087)  leaderboard/ (8088)
│   ├── search/ (8089)  notification/ (8090)  ops/ (8091)
│   └── 每个 app 含:
│       ├── pom.xml
│       ├── src/main/java/com/contest/{svc}/
│       │   ├── {Svc}Application.java
│       │   ├── {Svc}Config.java
│       │   ├── controller/ ({Svc}Controller + {Svc}InternalController + Admin{Svc}Controller)
│       │   ├── service/{Svc}Service.java + impl
│       │   ├── dao/ ({Svc}Mapper.java + XML)
│       │   ├── entity/do + dto + vo (BaseDO + SampleDO 等)
│       │   ├── events/ (RocketMQ Consumer)
│       │   └── client/ (Feign Client)
│       └── src/main/resources/
│           ├── application.yml
│           ├── mapper/ ({Svc}Mapper.xml)
│           ├── db/migration/V1__init_{svc}.sql
│           └── lua/ (Redis Lua 脚本)
├── infra/
│   ├── docker/docker-compose.yml    # 60 services
│   ├── docker/.env.example          # 15 env vars
│   ├── nacos/shared-configs/        # 8 yml
│   ├── prometheus/                  # prometheus.yml + 2 rules + alertmanager
│   └── redis-cluster/redis.conf
├── deploy/
│   ├── helm/contest-platform/       # Chart + values + values-dev/staging/prod
│   ├── helm/contest-platform/templates/  # 7 templates
│   ├── argocd/contest-platform.yaml
│   ├── k8s/base + overlays/{dev,staging,prod}
│   └── istio/                       # operator + traffic + networking + security
├── ci/
│   ├── Jenkinsfile                  # Declarative Pipeline
│   └── .github/workflows/           # ci.yml + cd.yml + security.yml + loadtest.yml
├── db/
│   ├── schema-init.sql              # 完整建表脚本
│   ├── change/V1__init_all.sql      # Flyway entry
│   ├── elasticsearch/*.json         # ES mappings
│   └── clickhouse/init.sql          # ClickHouse tables
├── scripts/                         # 4 shell scripts
├── docs/                            # 23 docs
│   ├── architecture/ (12 chapters)
│   ├── deployment/ (1)
│   ├── testing/ (9)
│   └── api/openapi.yaml
└── frontends/
    ├── web-c/                       # Vue3 + Element Plus
    └── console/                     # Vue3 + Ant Design Vue
`

## 技术选型总览

| # | 分类 | 组件 | 版本 |
|---|------|------|------|
| 1 | 语言 | Java | 17 |
| 2 | 基础框架 | Spring Boot | 3.2.5 |
| 3 | 微服务 | Spring Cloud | 2023.0.1 |
| 4 | 微服务扩展 | Spring Cloud Alibaba | 2023.0.1.0 |
| 5 | ORM | MyBatis-Plus | 3.5.5 |
| 6 | 分库分表 | ShardingSphere | 5.5.1 |
| 7 | 数据库 | MySQL | 8.0.33 |
| 8 | 实时分析 | ClickHouse | 23.8 |
| 9 | 迁移 | Flyway | 10.10.0 |
| 10 | 消息 | RocketMQ | 5.2.0 |
| 11 | 分布式事务 | Seata | 2.0.0 |
| 12 | 注册中心 | Nacos | 2.3.2 |
| 13 | 熔断限流 | Sentinel | 1.8.6 |
| 14 | 缓存 | Redis | 7.2 |
| 15 | 客户端 | Redisson | 3.27.2 |
| 16 | 本地点 | Caffeine | 3.1.8 |
| 17 | 搜索 | Elasticsearch | 8.13 |
| 18 | 对象存储 | MinIO | 8.5.9 |
| 19 | JWT | Nimbus JOSE-JWT | 9.37.3 |
| 20 | 链路追踪 | OpenTelemetry | 1.35.0 |
| 21 | 监控 | Prometheus + Grafana | latest |
| 22 | 日志 | Loki + SkyWalking | latest |
| 23 | K8s | Helm + ArgoCD | latest |
| 24 | Service Mesh | Istio | 1.21 |
