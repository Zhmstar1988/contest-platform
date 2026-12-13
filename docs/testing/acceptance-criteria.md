# 验收标准

## 功能验收

| # | 场景 | 验收 |
|---|------|------|
| 1 | 学生注册 → 登录 | 跳转 web-c 首页 |
| 2 | 浏览竞赛列表 | 分页 + 搜索 + 热度排序 |
| 3 | 报名竞赛 | 资格校验 + 扣库存 + Seata 事务 |
| 4 | 创建队伍 + 邀请成员 | Redis 锁防重复 + 同一人限 1 队 |
| 5 | 提交作品 | MinIO 存储 + Seata AT + SimHash 查重 |
| 6 | 评委分配 | 均衡 + 冲突检测 |
| 7 | 评委打分 | Redis SETNX 幂等 + 多维度加权 |
| 8 | 实时排行榜 | Redis Sorted Set ZRANK 正确 |
| 9 | 最终榜单 | ClickHouse 归档 + 导出 |
| 10 | 全文搜索 | ES IK 分词 + completion suggest |
| 11 | 通知推送 | Email/SMS/WebSocket 全渠道 |
| 12 | 紧急停服 | Redis ops key 生效 + Sentinel 降级 |

## 非功能验收

| # | 指标 | 目标 |
|---|------|------|
| 1 | QPS | contest 列表 10000/s, 报名 5000/s |
| 2 | P99 | < 500ms |
| 3 | SLA | 99.95% |
| 4 | 部署 | Helm upgrade 成功 + rollout 0 失败 |
| 5 | 镜像 | Trivy HIGH 以下无漏洞 |
| 6 | 安全 | OWASP Top 10 无高危 |
| 7 | 可观测 | Prometheus scrape 全服务 + Trace 完整 |
| 8 | 混沌 | MySQL / Redis / RocketMQ 故障自动恢复 |
