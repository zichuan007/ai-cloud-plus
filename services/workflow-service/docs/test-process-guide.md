# 测试流程使用指南

## 📦 流程模型清单

| 流程文件 | 流程Key | 测试目标 |
|---------|---------|----------|
| `test_or_counter_sign.bpmn20.xml` | `test_or_counter_sign` | 或签 + 会签全流程测试 |
| `test_user_role.bpmn20.xml` | `test_user_role` | 指定人员 + 指定角色测试 |
| `test_dept_leader_mixed.bpmn20.xml` | `test_dept_leader_mixed` | 部门主管 + 混合策略测试 |

---

## 🧪 测试场景覆盖

| 策略类型 | 审批方式 | 测试流程 | 节点 | 预期审批人 |
|---------|---------|---------|------|-----------|
| **GROUP** | OR_SIGN | test_or_counter_sign | 部门经理审批(或签) | 张三/李四/王五（任意一人） |
| **GROUP** | COUNTER_SIGN | test_or_counter_sign | 总监审批(会签) | admin（必须通过） |
| **USER** | OR_SIGN | test_user_role | 指定人员审批 | 张三(2)、李四(3)（任意一人） |
| **ROLE** | COUNTER_SIGN | test_user_role | 角色审批 | 所有部门经理角色用户（全部通过） |
| **DEPT_LEADER** | OR_SIGN | test_dept_leader_mixed | 部门主管审批 | 发起人的一级主管 |
| **GROUP** | OR_SIGN | test_dept_leader_mixed | 财务审批 | 韩十七/张财务（任意一人） |
| **USER** | OR_SIGN | test_dept_leader_mixed | 最终确认 | admin(1) |

---

## 🚀 测试步骤

### 步骤1：导入 BPMN 流程文件

使用 admin 身份调用导入接口（3 个文件分别导入）：

```bash
# 导入或签会签测试流程
curl -X POST http://localhost:8080/api/workflow/definitions/import \
  -H "Authorization: Bearer {admin_token}" \
  -F "file=@services/workflow-service/workflow-service/src/main/resources/processes/test_or_counter_sign.bpmn20.xml" \
  -F "processDefinitionKey=test_or_counter_sign" \
  -F "processDefinitionName=或签会签测试流程" \
  -F "tenantId=1"

# 导入指定人员角色测试流程
curl -X POST http://localhost:8080/api/workflow/definitions/import \
  -H "Authorization: Bearer {admin_token}" \
  -F "file=@services/workflow-service/workflow-service/src/main/resources/processes/test_user_role.bpmn20.xml" \
  -F "processDefinitionKey=test_user_role" \
  -F "processDefinitionName=指定人员角色测试流程" \
  -F "tenantId=1"

# 导入部门主管混合测试流程
curl -X POST http://localhost:8080/api/workflow/definitions/import \
  -H "Authorization: Bearer {admin_token}" \
  -F "file=@services/workflow-service/workflow-service/src/main/resources/processes/test_dept_leader_mixed.bpmn20.xml" \
  -F "processDefinitionKey=test_dept_leader_mixed" \
  -F "processDefinitionName=部门主管混合测试流程" \
  -F "tenantId=1"
```

### 步骤2：启动流程实例

#### 测试1：或签会签流程
```bash
# 赵六(5) 发起流程
curl -X POST http://localhost:8080/api/workflow/instances \
  -H "Authorization: Bearer {zhaoliu_token}" \
  -H "Content-Type: application/json" \
  -d '{
    "processDefinitionKey": "test_or_counter_sign",
    "businessKey": "TEST-OR-CS-001",
    "initiatorId": 5,
    "initiatorName": "赵六",
    "tenantId": 1
  }'
```

**预期行为**：
1. 流程启动后，流转到"部门经理审批(或签)"节点
2. 张三(2)、李四(3)、王五(4) 都能在待办中看到该任务
3. **任意一人**审批通过后，流转到"总监审批(会签)"节点
4. admin(1) 审批通过后，流程结束

#### 测试2：指定人员角色流程
```bash
# 赵六(5) 发起流程
curl -X POST http://localhost:8080/api/workflow/instances \
  -H "Authorization: Bearer {zhaoliu_token}" \
  -H "Content-Type: application/json" \
  -d '{
    "processDefinitionKey": "test_user_role",
    "businessKey": "TEST-USER-ROLE-001",
    "initiatorId": 5,
    "initiatorName": "赵六",
    "tenantId": 1
  }'
```

**预期行为**：
1. 流转到"指定人员审批"节点，张三(2)、李四(3) 能看到任务（或签）
2. 任意一人通过后，流转到"角色审批"节点
3. 所有拥有"部门经理"角色(roleId=3)的用户都能看到任务，**必须全部通过**

#### 测试3：部门主管混合流程
```bash
# 赵六(5) 发起流程
curl -X POST http://localhost:8080/api/workflow/instances \
  -H "Authorization: Bearer {zhaoliu_token}" \
  -H "Content-Type: application/json" \
  -d '{
    "processDefinitionKey": "test_dept_leader_mixed",
    "businessKey": "TEST-LEADER-MIXED-001",
    "initiatorId": 5,
    "initiatorName": "赵六",
    "tenantId": 1
  }'
```

**预期行为**：
1. 流转到"部门主管审批"节点，系统自动查找赵六的一级主管
2. 主管审批通过后，流转到"财务审批"节点，韩十七(33)、张财务(34) 能看到任务（或签）
3. 财务审批通过后，流转到"最终确认"节点，admin(1) 审批
4. admin 审批通过后，流程结束

### 步骤3：查询待办任务

```bash
# 张三登录查询待办
curl -X GET "http://localhost:8080/api/workflow/tasks/group-todo?tenantId=1" \
  -H "Authorization: Bearer {zhangsan_token}"

# admin 登录查询待办
curl -X GET "http://localhost:8080/api/workflow/tasks/group-todo?tenantId=1" \
  -H "Authorization: Bearer {admin_token}"
```

### 步骤4：审批任务

```bash
# 签收任务
curl -X POST http://localhost:8080/api/workflow/tasks/{taskId}/claim \
  -H "Authorization: Bearer {token}"

# 审批通过
curl -X POST http://localhost:8080/api/workflow/tasks/{taskId}/approve-one-click \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "result": "pass",
    "approvalComment": "同意",
    "approvalAction": "APPROVE"
  }'
```

---

## 🔍 验证 SQL

```sql
-- 查看当前运行中的任务
SELECT PROC_DEF_ID_, NAME_, ASSIGNEE_ FROM act_ru_task;

-- 查看历史任务
SELECT PROC_DEF_ID_, NAME_, ASSIGNEE_, START_TIME_, END_TIME_ 
FROM act_hi_taskinst 
ORDER BY START_TIME_ DESC;

-- 查看流程变量（验证 assigneeList 是否正确注入）
SELECT NAME_, TEXT_ FROM act_ru_variable WHERE NAME_ = 'assigneeList';

-- 查看节点配置
SELECT process_def_key, node_name, assignee_type, assignee_config, sign_type 
FROM wf_node_assignee_config 
WHERE delete_flag = 0;
```

---

## 📊 RBAC 用户参考

| 用户ID | 用户名 | 昵称 | 角色 | 部门 |
|--------|--------|------|------|------|
| 1 | admin | 系统管理员 | 超级管理员(1) | - |
| 2 | zhangsan | 张三 | 部门经理(3) | 技术研发部 |
| 3 | lisi | 李四 | 部门经理(3) | 产品运营部 |
| 4 | wangwu | 王五 | 部门经理(3) | 市场营销部 |
| 5 | zhaoliu | 赵六 | 普通员工(4) | 技术研发部 |
| 33 | hanshiqi | 韩十七 | 部门经理(3) | 财务部 |
| 34 | fin01 | 张财务 | 普通员工(4) | 财务部 |

## 📊 审批组参考

| 组ID | 组名 | 成员 |
|------|------|------|
| 1 | 部门经理审批组 | 张三(2)、李四(3)、王五(4) |
| 2 | 总监审批组 | admin(1) |
| 3 | 财务审批组 | 韩十七(33)、张财务(34) |
