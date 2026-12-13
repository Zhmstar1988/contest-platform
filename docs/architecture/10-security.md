# 10. 安全架构

## 认证授权

`
Client → Gateway (JWT RS256 验签) → Service (RBAC 权限校验)
                              ↓
                         JWT 无效 → 401
                         Role 不符 → 403
`

### OAuth2 双 Token 机制

| Token | 有效期 | 用途 | 签名 |
|-------|--------|------|------|
| Access Token | 1h | 接口调用 | RS256 私钥 |
| Refresh Token | 7d | 刷新 Access Token | RS256 私钥 |

### 5 种角色 + RBAC

`
ADMIN      → 全部权限 (ops/console)
TEACHER    → 管理自己的竞赛, 发布/修改
STUDENT    → 报名, 创建队伍, 提交作品 (web-c)
CONTESTANT → 报名, 创建队伍, 提交作品 (别名, 兼容单体)
JUDGE      → 评审, 打分, 查看已分配竞赛
`

### 风控 8 规则

| # | 规则 | 阈值 | 动作 |
|---|------|------|------|
| 1 | 登录失败次数 | 5 次 | 账号锁定 30 min |
| 2 | 同一 IP 登录 | 10 次/min | 临时封禁 IP 1h |
| 3 | 接口 QPS | 500/s/user | Sentinel 降级 |
| 4 | 报名重复提交 | 同一 contest + user + team | 幂等拦截 |
| 5 | 提交文件大小 | 500MB | 拦截 |
| 6 | 提交文件类型 | 非白名单 (jar/exe/script) | 拦截 |
| 7 | 评委打分频率 | SETNX 幂等 | 重复拒绝 |
| 8 | 紧急停服开关 | Redis ops.emergency_stop | ops 服务广播 |

## OAuth2 第三方登录 (学信网 mock)

`
User → Gateway /auth/login/xuexin
     → auth service → OAuth2 授权码
     → 回调 → 获取用户信息 → 自动创建 Student 记录
     → 返回 JWT Access + Refresh Token
`

## 加密方案

| 场景 | 算法 | 说明 |
|------|------|------|
| JWT 签名 | RS256 | Nimbus JOSE-JWT 9.37.3 |
| 密码存储 | BCrypt | 10 rounds |
| 敏感字段 | AES-256-GCM | 手机号、身份证、邮箱 |
| Redis 密码 | requirepass | 集群节点 auth |
| MySQL 密码 | 环境变量 | 不入库 |
| mTLS | Istio PeerAuthentication STRICT | 服务间加密 |
| WAF | Sentinel GatewayFilter | CC/SQLi/XSS/RCE |

## 审计日志

- @AuditLog 注解标记业务方法
- AOP 切面记录操作人/时间/参数/结果
- 异步写入 udit_log 表 + Loki
- 关键操作双写 ClickHouse (审计报表)
