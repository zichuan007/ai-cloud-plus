# 请假审批流程 - 完整接口调用指南

## 流程概览

```
员工提交请假申请 → 部门经理审批 → 总监审批 → 流程结束
```

**流程定义 KEY**: `leave_approval`

**审批节点**:
| 节点 ID | 节点名称 | 审批组 | 审批组成员 |
|---------|----------|--------|------------|
| `dept_manager_approval` | 部门经理审批 | 部门经理审批组 (ID=1) | 张三(ID=2)、李四(ID=3)、王五(ID=4) |
| `director_approval` | 总监审批 | 总监审批组 (ID=2) | 系统管理员(ID=1) |

---

## 前置准备

### 1. 执行 SQL 初始化脚本

在 `flowable` 数据库中执行以下脚本，创建审批组及关联数据：

```bash
# 数据库: flowable (localhost:3306, root/root)
mysql -u root -proot flowable < services/workflow-service/workflow-dao/src/main/resources/db/V1.0.3__init_approval_groups.sql
```

### 2. 确认 RBAC 用户数据已初始化

在 `rbac_system` 数据库中执行（如果尚未执行）：

```bash
# 数据库: rbac_system (localhost:3306, root/root)
mysql -u root -proot rbac_system < services/rbac-service/rbac-service/src/main/resources/db/init-rbac-data.sql
```

### 3. 启动服务

```bash
# 启动所有微服务（网关、RBAC、Workflow）
start-services.bat
```

---

## 接口调用步骤

### 步骤 1: 用户登录获取 Token

需要以不同用户身份登录来模拟完整的审批流程。

#### 1.1 以「赵六」(普通员工) 登录 - 用于发起流程

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "zhaoliu",
    "password": "admin123"
  }'
```

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "a1b2c3d4e5f6...",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "userId": 5,
    "username": "zhaoliu"
  }
}
```

> 📌 记录 `accessToken`，后续请求需要在 Header 中携带：`Authorization: Bearer {accessToken}`

#### 1.2 以「张三」(部门经理) 登录 - 用于第一级审批

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "zhangsan",
    "password": "admin123"
  }'
```

> 📌 张三的用户 ID = 2

#### 1.3 以「admin」(系统管理员/总监) 登录 - 用于第二级审批

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

> 📌 admin 的用户 ID = 1

---

### 步骤 2: 部署 BPMN 流程文件

使用 admin 身份调用导入接口：

```bash
curl -X POST http://localhost:8080/api/workflow/definitions/import \
  -H "Authorization: Bearer {admin_accessToken}" \
  -F "file=@services/workflow-service/workflow-service/src/main/resources/processes/leave_approval.bpmn20.xml" \
  -F "processDefinitionKey=leave_approval" \
  -F "processDefinitionName=请假审批流程" \
  -F "tenantId=1"
```

**响应示例**:
```json
{
  "code": 200,
  "data": "leave_approval:1:xxxxx"
}
```

> 📌 返回的是流程定义 ID，格式为 `{key}:{version}:{deploymentId}`

---

### 步骤 3: 启动流程实例（赵六发起请假申请）

使用赵六的 Token 发起流程：

```bash
curl -X POST http://localhost:8080/api/workflow/instances \
  -H "Authorization: Bearer {zhaoliu_accessToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "processDefinitionKey": "leave_approval",
    "businessKey": "LEAVE-20260413-001",
    "initiatorId": 5,
    "initiatorName": "赵六",
    "tenantId": 1,
    "priority": "NORMAL",
    "businessData": {
      "leaveType": "年假",
      "startDate": "2026-04-15",
      "endDate": "2026-04-17",
      "reason": "个人事务",
      "days": 3
    },
    "variables": {
      "deptManagerGroupId": "1",
      "directorGroupId": "2"
    }
  }'
```

**请求参数说明**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `processDefinitionKey` | String | ✅ | 流程定义 KEY，固定为 `leave_approval` |
| `businessKey` | String | ❌ | 业务单据号，建议唯一 |
| `initiatorId` | Long | ✅ | 发起人用户 ID（赵六 = 5） |
| `initiatorName` | String | ❌ | 发起人姓名 |
| `tenantId` | Long | ✅ | 租户 ID，默认为 1 |
| `priority` | String | ❌ | 优先级：LOW/NORMAL/HIGH/URGENT |
| `businessData` | Object | ❌ | 业务表单数据（透传） |
| `variables.deptManagerGroupId` | String | ✅ | 部门经理审批组 ID |
| `variables.directorGroupId` | String | ✅ | 总监审批组 ID |

**响应示例**:
```json
{
  "code": 200,
  "data": "12345"
}
```

> 📌 返回的是流程实例 ID，后续查询和审批需要使用

---

### 步骤 4: 查询待办任务（张三查看待审批任务）

使用张三的 Token 查询组待办任务：

```bash
curl -X GET "http://localhost:8080/api/workflow/tasks/group-todo?tenantId=1" \
  -H "Authorization: Bearer {zhangsan_accessToken}"
```

**响应示例**:
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": "67890",
        "name": "部门经理审批",
        "assignee": null,
        "createTime": "2026-04-13T10:30:00",
        "isGroupTask": true
      }
    ],
    "total": 1,
    "pageNum": 1,
    "pageSize": 10
  }
}
```

> 📌 `isGroupTask: true` 表示这是一个组任务，需要先签收 (Claim)
> 📌 记录 `taskId`（如 `67890`），用于后续签收和审批

---

### 步骤 5: 签收任务（张三签收部门经理审批任务）

```bash
curl -X POST http://localhost:8080/api/workflow/tasks/{taskId}/claim \
  -H "Authorization: Bearer {zhangsan_accessToken}"
```

**响应示例**:
```json
{
  "code": 200,
  "data": null
}
```

> 📌 将 `{taskId}` 替换为实际的任务 ID

---

### 步骤 6: 审批任务 - 部门经理审批通过（张三审批）

```bash
curl -X POST http://localhost:8080/api/workflow/tasks/{taskId}/approve-one-click \
  -H "Authorization: Bearer {zhangsan_accessToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "result": "pass",
    "approvalComment": "同意请假，请注意安全",
    "approvalAction": "APPROVE"
  }'
```

**请求参数说明**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `result` | String | ❌ | 审批结果：pass/reject |
| `approvalComment` | String | ❌ | 审批意见 |
| `approvalAction` | String | ❌ | 审批动作：APPROVE/REJECT |

**响应示例**:
```json
{
  "code": 200,
  "data": null
}
```

> 📌 审批通过后，流程会自动流转到下一个节点（总监审批）

---

### 步骤 7: 查询待办任务（admin 查看总监审批任务）

使用 admin 的 Token 查询待办：

```bash
curl -X GET "http://localhost:8080/api/workflow/tasks/group-todo?tenantId=1" \
  -H "Authorization: Bearer {admin_accessToken}"
```

**响应示例**:
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": "11111",
        "name": "总监审批",
        "assignee": null,
        "createTime": "2026-04-13T10:35:00",
        "isGroupTask": true
      }
    ],
    "total": 1
  }
}
```

---

### 步骤 8: 签收任务（admin 签收总监审批任务）

```bash
curl -X POST http://localhost:8080/api/workflow/tasks/{taskId}/claim \
  -H "Authorization: Bearer {admin_accessToken}"
```

---

### 步骤 9: 审批任务 - 总监审批通过（admin 审批）

```bash
curl -X POST http://localhost:8080/api/workflow/tasks/{taskId}/approve-one-click \
  -H "Authorization: Bearer {admin_accessToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "result": "pass",
    "approvalComment": "同意",
    "approvalAction": "APPROVE"
  }'
```

> 📌 审批通过后，流程到达结束节点，整个流程完成！

---

### 步骤 10: 查询流程实例状态（可选）

```bash
curl -X GET "http://localhost:8080/api/workflow/instances?tenantId=1" \
  -H "Authorization: Bearer {zhaoliu_accessToken}"
```

---

## 完整流程时序图

```
赵六(ID=5)          网关(8080)          张三(ID=2)          admin(ID=1)
   │                    │                   │                   │
   ├── 登录获取 Token ──►│                   │                   │
   │                    │                   │                   │
   ├── 启动流程实例 ────►│                   │                   │
   │  (leave_approval)  │                   │                   │
   │                    │── 创建任务 ────────►│                   │
   │                    │  (dept_manager)    │                   │
   │                    │                   │                   │
   │                    │◄── 登录获取 Token ─┤                   │
   │                    │                   │                   │
   │                    │◄── 查询组待办 ─────┤                   │
   │                    │── 返回任务列表 ────►│                   │
   │                    │                   │                   │
   │                    │◄── 签收任务 ───────┤                   │
   │                    │◄── 审批通过 ───────┤                   │
   │                    │                   │                   │
   │                    │── 创建任务 ───────────────────────────►│
   │                    │  (director)                            │
   │                    │                                       │
   │                    │◄────────────── 登录获取 Token ─────────┤
   │                    │                                       │
   │                    │◄────────────── 查询组待办 ─────────────┤
   │                    │── 返回任务列表 ────────────────────────►│
   │                    │                                       │
   │                    │◄────────────── 签收任务 ───────────────┤
   │                    │◄────────────── 审批通过 ───────────────┤
   │                    │                                       │
   │                    │── 流程结束 ────────────────────────────►│
   ▼                    ▼                   ▼                   ▼
```

---

## 快速测试脚本（一键执行）

将以下内容保存为 `test-leave-approval.sh`（Linux/Mac）或 `test-leave-approval.bat`（Windows）：

### Bash 版本 (Linux/Mac/Git Bash)

```bash
#!/bin/bash
BASE_URL="http://localhost:8080/api"

echo "=== 1. 赵六登录 ==="
ZHAOLIU_TOKEN=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"zhaoliu","password":"admin123"}' \
  | jq -r '.data.accessToken')
echo "赵六 Token: ${ZHAOLIU_TOKEN:0:20}..."

echo "=== 2. 张三登录 ==="
ZHANGSAN_TOKEN=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"admin123"}' \
  | jq -r '.data.accessToken')
echo "张三 Token: ${ZHANGSAN_TOKEN:0:20}..."

echo "=== 3. admin 登录 ==="
ADMIN_TOKEN=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  | jq -r '.data.accessToken')
echo "admin Token: ${ADMIN_TOKEN:0:20}..."

echo "=== 4. 启动流程 ==="
INSTANCE_ID=$(curl -s -X POST "$BASE_URL/workflow/instances" \
  -H "Authorization: Bearer $ZHAOLIU_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "processDefinitionKey": "leave_approval",
    "businessKey": "LEAVE-TEST-001",
    "initiatorId": 5,
    "initiatorName": "赵六",
    "tenantId": 1,
    "variables": {
      "deptManagerGroupId": "1",
      "directorGroupId": "2"
    }
  }' | jq -r '.data')
echo "流程实例 ID: $INSTANCE_ID"

echo "=== 5. 张三查询待办 ==="
TASK_ID=$(curl -s -X GET "$BASE_URL/workflow/tasks/group-todo?tenantId=1" \
  -H "Authorization: Bearer $ZHANGSAN_TOKEN" \
  | jq -r '.data.records[0].id')
echo "待办任务 ID: $TASK_ID"

echo "=== 6. 张三签收任务 ==="
curl -s -X POST "$BASE_URL/workflow/tasks/$TASK_ID/claim" \
  -H "Authorization: Bearer $ZHANGSAN_TOKEN"
echo ""

echo "=== 7. 张三审批通过 ==="
curl -s -X POST "$BASE_URL/workflow/tasks/$TASK_ID/approve-one-click" \
  -H "Authorization: Bearer $ZHANGSAN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"result":"pass","approvalComment":"同意"}'
echo ""

sleep 1

echo "=== 8. admin 查询待办 ==="
TASK_ID2=$(curl -s -X GET "$BASE_URL/workflow/tasks/group-todo?tenantId=1" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  | jq -r '.data.records[0].id')
echo "待办任务 ID: $TASK_ID2"

echo "=== 9. admin 签收任务 ==="
curl -s -X POST "$BASE_URL/workflow/tasks/$TASK_ID2/claim" \
  -H "Authorization: Bearer $ADMIN_TOKEN"
echo ""

echo "=== 10. admin 审批通过 ==="
curl -s -X POST "$BASE_URL/workflow/tasks/$TASK_ID2/approve-one-click" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"result":"pass","approvalComment":"同意"}'
echo ""

echo "=== 流程完成！==="
```

---

## 常见问题

### Q1: 提示"流程定义不存在"
**原因**: BPMN 文件未部署
**解决**: 执行步骤 2 部署流程，或确保 BPMN 文件位于 `classpath:processes/` 目录

### Q2: 查询待办返回空列表
**原因**: 
1. 审批组 ID 未正确传递
2. 用户不在审批组成员中
**解决**: 检查启动流程时 `variables` 中的 `deptManagerGroupId` 和 `directorGroupId` 是否正确

### Q3: 提示"任务不存在或不属于当前用户"
**原因**: 组任务需要先签收 (Claim) 再审批
**解决**: 先调用 `/tasks/{taskId}/claim` 签收，再调用 `/approve-one-click` 审批

### Q4: 如何拒绝任务？
**解决**: 将 `result` 改为 `reject`，`approvalAction` 改为 `REJECT`

```bash
curl -X POST http://localhost:8080/api/workflow/tasks/{taskId}/approve-one-click \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "result": "reject",
    "approvalComment": "请假时间过长，请重新安排",
    "approvalAction": "REJECT"
  }'
```

---

## 数据库验证 SQL

```sql
-- 查看流程实例
SELECT * FROM act_ru_execution WHERE PROC_DEF_ID_ LIKE 'leave_approval%';

-- 查看当前任务
SELECT * FROM act_ru_task WHERE PROC_DEF_ID_ LIKE 'leave_approval%';

-- 查看历史任务
SELECT * FROM act_hi_taskinst WHERE PROC_DEF_ID_ LIKE 'leave_approval%' ORDER BY START_TIME_;

-- 查看审批组数据
SELECT g.group_name, m.member_name, m.priority 
FROM wf_approval_groups g 
LEFT JOIN wf_group_members m ON g.id = m.group_id 
WHERE g.delete_flag = 0;
```
