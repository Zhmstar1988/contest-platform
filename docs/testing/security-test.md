# 安全测试

## 工具链

| 类别 | 工具 | 执行 |
|------|------|------|
| 镜像扫描 | Trivy | 每夜 + PR |
| 依赖扫描 | OWASP Dependency-Check | 每夜 |
| 密钥扫描 | Gitleaks | 每夜 + PR |
| SAST | CodeQL | 每夜 + PR |
| DAST | OWASP ZAP | 发布前 |
| 渗透 | 手工 Burp Suite | 每季度 |

## 关键漏洞清单

| CWE | 风险 | 服务 | 缓解 |
|-----|------|------|------|
| CWE-22 Path Traversal | 高 | project | MinIO key 白名单 |
| CWE-89 SQL Injection | 中 | 全部 | MyBatis-Plus 参数化 |
| CWE-79 XSS | 中 | notification | HTML sanitize |
| CWE-326 Weak JWT | 中 | gateway | RS256 + jti |
| CWE-798 Default Creds | 高 | 全部 | .env + 无硬编码 |
| CWE-426 Unsafe Deserialization | 高 | auth | Jackson disable DefaultTyping |

## 手工渗透 Checklist

- [ ] JWT 伪造 (algorithm none)
- [ ] SSRF → 内部服务
- [ ] 批量枚举竞赛 / 用户
- [ ] 评委角色越权打分
- [ ] 文件上传反序列化 payload
- [ ] Redis 未授权访问
- [ ] Nacos 未授权访问
- [ ] MySQL 弱口令
