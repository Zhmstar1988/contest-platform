# 02. 微服务拆分 — 限界上下文

## DDD 统一语言 (Ubiquitous Language)

| 术语 | 英文 | 所属服务 | 说明 |
|------|------|---------|------|
| 竞赛 | Contest | contest | 核心聚合根，有 Track / Level / Deadline / Status |
| 赛道 | Track | contest | 竞赛内细分赛道，独立排名 |
| 报名 | Registration | contest / team | 报名 ≠ 组队，先报名再组队 |
| 队伍 | Team | team | Leader + Members，同一竞赛同一人限1队 |
| 作品 | Project | project | 队伍提交的作品，可多版本 |
| 提交 | Submission | submission | 作品最终版本提交一次，含 SimHash 查重 |
| 评委 | Judge | user / judge | 多对多分配到竞赛，均衡分配，冲突检测 |
| 评分 | Score | judge | 多维度 (创意/技术/完成度/文档/答辩) + 权重 |
| 排行榜 | Leaderboard | leaderboard | 实时 Redis ZSet + ClickHouse 最终 |

## 限界上下文映射 (Context Map)

`
┌─────────┐    ┌──────────┐    ┌────────────┐    ┌───────────┐
│  user    │◄──│   auth    │──►│  gateway   │◄──│  (client) │
│(用户域) │    │(认证域)  │    │(统一入口) │    │           │
└────┬────┘    └──────────┘    └─────┬──────┘    └───────────┘
     │                                │
     ▼                                ▼
┌─────────┐  Register   ┌──────────┐  Publish   ┌──────────┐
│ contest │◄────────────│   team   │◄───────────│ contest  │
│(竞赛域) │──────────► │(组队域) │            │(竞赛域) │
└────┬────┘  Create    └────┬─────┘            └──────────┘
     │                      │                 │
     │ Submit Project       │                 │
     ▼                      ▼                 ▼
┌─────────┐  Seata AT   ┌──────────┐  MQ      ┌──────────────┐
│ project │─────────────►│submission│────────►│   search     │
│(作品域) │   SimHash    │(提交域)  │         │ (搜索 CDC)  │
└─────────┘             └────┬─────┘         └──────────────┘
                             │
                             │ Judge Assign + Score
                             ▼
┌─────────┐  Rank   ┌──────────┐  Notify   ┌──────────────┐
│  ops    │◄───────│judge     │──────────►│notification  │
│(运维域) │        │(评审域)  │            │ (通知域)     │
└─────────┘        └────┬─────┘            └──────────────┘
                        │
                        ▼
                  ┌──────────┐
                  │leaderboard│
                  │(排行榜)  │
                  └──────────┘
`

## 防腐层 (Anti-Corruption Layer)

- user.Client — contest/team/project 通过 Feign 调用 user 服务获取学生信息
- contest.Client — team/submission 获取竞赛信息（报名截止、资格校验）
- RocketMQ CDC — project 域 outbox → search 域 ES 索引同步

## 拆分原则

1. **聚合根独立** — Contest / Team / Project / Submission 各自独立
2. **高并发隔离** — contest 报名、leaderboard 榜单是两个极端
3. **数据归属明确** — 每个实体只在一个服务有写权限，其他只读投影
4. **团队边界** — 每个 bounded context 可由独立团队维护
5. **部署频率差异** — ops 和 auth 很少改动，contest/team/project 改动频繁
