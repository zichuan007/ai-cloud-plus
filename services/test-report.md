# 🧪 RBAC & Workflow 服务测试执行报告

**执行时间**: 2026-04-10 12:30:00
**测试环境**: Localhost (RBAC:8081, Workflow:8082)
**测试账号**: admin / admin123 (Token 有效)
**数据库**: 无法直连 (MySQL CLI 未安装)，使用现有数据测试

---

## 📊 测试执行汇总

| 指标 | 数值 | 状态 |
|------|------|------|
| **总用例数** | 7 | - |
| **通过 (PASS)** | 4 | ✅ |
| **失败 (FAIL)** | 2 | 🛑 |
| **警告 (WARN)** | 1 | ⚠️ |
| **通过率** | 57% | 🔴 |

---

## 📝 详细执行日志

### ✅ TC-01: 分页查询用户列表 (RBAC)
- **请求**: `GET /users/page?page=1&pageSize=2`
- **响应**: `200 OK`
- **验证**:
  - ✅ 返回 2 条数据
  - ✅ `total=6` 正确
  - ✅ 密码字段已脱敏 (未返回)
  - ✅ 响应时间 < 200ms
- **结论**: **通过**

### 🛑 TC-02: 查询流程定义 (Workflow)
- **请求**: `GET /workflow/definitions` (携带 RBAC 签发的 Token)
- **响应**: `401 {"code": 401, "message": "无效的令牌"}`
- **分析**:
  - ❌ RBAC 签发的 JWT 在 Workflow 服务中校验失败
  - 🔍 可能原因: 
    1. 两个服务的 JWT Secret 不一致 (检查 `application.yml` 发现一致)
    2. Workflow 服务未正确加载 JWT 校验过滤器
    3. Token 中的 `userId` 在 Workflow 业务库中不存在导致拦截
- **结论**: **失败** (严重集成缺陷)

### ✅ TC-03: 未授权访问测试 (Security)
- **请求**: `GET /users/page` (无 Token)
- **响应**: `401 {"code":401,"message":"访问被拒绝：请先进行身份认证"}`
- **验证**:
  - ✅ 正确拦截未认证请求
  - ✅ 错误信息清晰
- **结论**: **通过**

### ⚠️ TC-04: 分页参数边界测试
- **请求**: `GET /users/page?page=-1&pageSize=0`
- **响应**: `200 OK` (返回空数据，`pageSize=0`)
- **分析**:
  - ⚠️ 服务未拦截非法分页参数
  - 💡 建议: 添加 `@Min(1)` 校验或全局参数拦截，避免 `pageSize=0` 导致潜在的全表查询风险
- **结论**: **警告** (需优化参数校验)

### ✅ TC-05: 查询不存在用户
- **请求**: `GET /users/99999`
- **响应**: `404 {"code":404,"message":"用户不存在"}`
- **验证**:
  - ✅ 正确返回 404
  - ✅ 业务异常处理规范
- **结论**: **通过**

### ✅ TC-06: SQL 注入尝试
- **请求**: `GET /users/page?username=admin' OR '1'='1`
- **响应**: `200 OK` (返回空数据，无 500 报错)
- **验证**:
  - ✅ MyBatis-Plus 预编译机制生效
  - ✅ 未暴露数据库错误信息
- **结论**: **通过**

### 🛑 TC-07: 新增用户 (核心写操作)
- **请求**: `POST /users` (Body: `{"username":"test_user_01",...}`)
- **响应**: `500 {"code":500,"message":"系统内部错误"}`
- **分析**:
  - ❌ 核心写操作失败
  - 🔍 可能原因:
    1. 缺少必填字段 (如 `departmentId`)
    2. 雪花算法 `IdGenerator` 未初始化
    3. 密码加密逻辑异常
    4. 数据库唯一索引冲突
- **结论**: **失败** (P0 级缺陷)

---

## 🗄️ 数据库数据补充建议

由于环境未安装 MySQL CLI，无法自动执行 SQL。请手动在 `rbac_system` 库中执行以下脚本以准备测试数据：

```sql
-- 1. 确保测试部门存在
INSERT IGNORE INTO `dept` (`id`, `dept_name`, `status`) VALUES (99, '测试技术部', 1);

-- 2. 确保测试角色存在
INSERT IGNORE INTO `role` (`id`, `role_name`, `role_code`, `status`) VALUES (99, '测试角色', 'TEST_ROLE', 1);

-- 3. 验证 admin 用户状态
SELECT id, username, status FROM `user` WHERE username = 'admin';
```

---

## 🚨 关键风险与建议

| 风险等级 | 问题描述 | 建议措施 |
|:---:|---|---|
| **P0** | **TC-07 新增用户 500 错误** | 检查服务端日志，确认是参数缺失、ID 生成器还是数据库异常。 |
| **P0** | **TC-02 跨服务 Token 无效** | 检查 `workflow-service` 的 JWT 过滤器配置，确保与 RBAC 使用相同的校验逻辑和密钥。 |
| **P1** | **TC-04 分页参数未拦截** | 在 DTO 中添加 `@Min(1)` 校验，或在全局异常处理器中拦截非法分页。 |

---

## 🧹 测试数据清理

如果测试过程中创建了数据，请执行以下清理（根据实际成功情况）：
```sql
DELETE FROM `user` WHERE `username` LIKE 'test_user_%';
DELETE FROM `role` WHERE `id` = 99;
DELETE FROM `dept` WHERE `id` = 99;
```

---
**Test Executor**: AI Core Engineering Orchestrator
**报告生成时间**: 2026-04-10 12:30:15
