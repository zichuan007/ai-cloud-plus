# Workflow V3.0 测试操作指南 (精确版)

本文档基于 **最新代码逻辑** 编写，所有接口路径、参数名、校验规则均已逐行核对。
请严格按照文档中的 JSON 结构进行测试。

**前置条件**：
- 当前操作用户：`admin` (userId = `1`)
- 接口前缀：`/api`
- 鉴权方式：Header `Authorization: 你的Token` (无需 Bearer 前缀)
- 所有审批组已初始化，且包含 `admin`

---

## 1. 发起流程 (POST `/api/workflow/instances`)

### ① 通用动态审批流程 V3 (`universal_approval_v3`)
> **场景**：标准的 3 级审批，测试最完整的 V3.0 链路。
> **审批方式**：或签 → 会签 → 或签

```json
{
  "processDefinitionKey": "universal_approval_v3",
  "businessKey": "REQ-V3-001",
  "initiatorId": 1,
  "initiatorName": "admin",
  "tenantId": 1,
  "variables": {
    "amount": 5000
  }
}
```

### ② 或签/会签测试流程 (`test_or_counter_sign`)
> **场景**：测试第一节点"或签"（一人过即可），第二节点"会签"（全员过）。

```json
{
  "processDefinitionKey": "test_or_counter_sign",
  "businessKey": "TEST-OR-001",
  "initiatorId": 1,
  "initiatorName": "admin",
  "tenantId": 1
}
```

### ③ 指定人员/角色测试流程 (`test_user_role`)
> **场景**：测试不同节点的不同会签模式（统一配置为 GROUP 策略）。

```json
{
  "processDefinitionKey": "test_user_role",
  "businessKey": "TEST-ROLE-001",
  "initiatorId": 1,
  "initiatorName": "admin",
  "tenantId": 1
}
```

### ④ 部门主管混合测试流程 (`test_dept_leader_mixed`)
> **场景**：测试 3 个不同节点的连续流转。

```json
{
  "processDefinitionKey": "test_dept_leader_mixed",
  "businessKey": "TEST-MIX-001",
  "initiatorId": 1,
  "initiatorName": "admin",
  "tenantId": 1
}
```

---

## 2. 查询待办任务 (GET `/api/workflow/tasks/pending`)

启动流程后，使用 `admin` (userId=1) 查询待办。
**注意**：`userId` 由网关/上下文自动获取，**不需要**在 Query 参数中传递。

**请求参数 (Query Params)：**
```http
GET /api/workflow/tasks/pending?tenantId=1&pageNum=1&pageSize=10
```

**预期响应关键字段：**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "taskId": "12345...",       // <--- 审批时必须用这个 ID
        "processInstanceId": "67890...",
        "nodeName": "一级审批",
        "businessKey": "REQ-V3-001"
      }
    ]
  }
}
```

---

## 3. 审批/完成任务 (POST `/api/workflow/tasks/{taskId}/approve`)

拿到 `taskId` 后，调用审批接口。

**请求路径：**
```http
POST /api/workflow/tasks/{taskId}/approve
```
*请将 `{taskId}` 替换为待办列表中获取的真实 ID。*

**请求参数 (Body JSON)：**
```json
{
  "tenantId": 1,
  "processDefinitionKey": "universal_approval_v3",
  "comment": "同意，情况属实"
}
```
*注：`processDefinitionKey` 必须与发起时的一致。*

---

## 4. 查询流程进度/详情 (GET `/api/workflow/instances/{id}`)

审批完成后，或者想查看流程走到哪一步了。

**请求路径：**
```http
GET /api/workflow/instances/{processInstanceId}
```
*注：`processInstanceId` 在启动成功的响应里，或者待办列表里都有。*

**预期响应：**
你可以看到当前状态（如 `RUNNING`）以及当前停留在哪个节点（如 `level2_approval`）。

---

## 5. 验证日志 (核心学习点)

当你点击"审批"或流程流转时，去后端控制台看日志，你应该能看到类似这样的输出，证明 V3.0 架构生效了：

```text
[节点变量注入] 开始处理: processKey=universal_approval_v3, nodeId=level2_approval
[GroupAssigneeResolver] 解析组 ID: 2
[GroupAssigneeResolver] 组 [2] 成员: [1, 2, 3]
[节点变量注入] 注入成功: nodeId=level2_approval, assignees=[1, 2, 3], signType=COUNTER_SIGN
```
