# 工作流完整测试链路文档

> 测试前请确保已执行 `sql/init-test-users.sql` 创建测试用户数据

## 前置条件

```bash
# 1. 后端服务已启动 (端口 8081)
# 2. MySQL 和 Redis 已启动
# 3. 已部署至少一个流程定义
```

---

## 第一步：登录获取 Token

### 接口信息
| 项目 | 内容 |
| :--- | :--- |
| URL | `POST /auth/login` |
| Content-Type | `application/json` |

### 请求参数
```json
{
  "username": "zhangsan",
  "password": "admin123",
  "captcha": "xxxx",
  "captchaKey": "captcha-123456"
}
```

### 返回示例
```json
{
  "code": 200,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "a1b2c3d4e5f6g7h8i9j0...",
    "tokenType": "Bearer",
    "expiresIn": 7200
  }
}
```

### 使用的账号
| 账号 | 角色 | 说明 |
| :--- | :--- | :--- |
| `zhangsan` (张三) | 部门经理 | 发起人，用于启动流程 |

---

## 第二步：查询已部署的流程定义

### 接口信息
| 项目 | 内容 |
| :--- | :--- |
| URL | `GET /workflow/definitions` |
| Headers | `Authorization: Bearer {token}` |

### 请求参数
无（查询所有已部署的流程定义）

### 返回示例
```json
{
  "code": 200,
  "data": [
    {
      "id": "leave:2:75001",
      "key": "leave",
      "name": "请假流程",
      "version": 2,
      "category": "http://bpmn.io/schema/bpmn"
    },
    {
      "id": "expense:1:87501",
      "key": "expense",
      "name": "报销流程",
      "version": 1,
      "category": "http://bpmn.io/schema/bpmn"
    }
  ]
}
```

> **记录下流程的 key**，用于后续启动流程

---

## 第三步：启动流程实例

### 接口信息
| 项目 | 内容 |
| :--- | :--- |
| URL | `POST /workflow/instances` |
| Headers | `Authorization: Bearer {token}` |
| Content-Type | `application/json` |

### 请求参数
```json
{
  "processDefinitionKey": "leave",
  "businessKey": "LEAVE-20260415-001",
  "variables": {
    "leaveType": "年假",
    "days": 3,
    "reason": "家中有事需要处理",
    "startDate": "2024-04-20",
    "endDate": "2024-04-22"
  }
}
```

> - `processDefinitionKey` 替换为实际查询到的流程 key
> - `businessKey` 为业务唯一标识，可自定义
> - `variables` 为流程表单数据，根据流程定义中的表单字段调整

### 返回示例
```json
{
  "code": 200,
  "data": "87502"
}
```

> 返回的是 **流程实例 ID**（如 `87502`），记录下来用于后续查询

---

## 第四步：查询待办任务

### 接口信息
| 项目 |内容 |
| :--- |:--- |
| URL | `GET /workflow/tasks/pending` |
| Headers | `Authorization: Bearer {token}` |

### 请求参数
```
?processDefinitionKey=leave
```

### 返回示例
```json
{
  "code": 200,
  "data": [
    {
      "id": "87505",
      "name": "部门经理审批",
      "processInstanceId": "87502",
      "processDefinitionId": "leave:2:75001",
      "taskDefinitionKey": "managerApproval",
      "assignee": "zhangsan"
    }
  ]
}
```

> **记录下 taskId**（如 `87505`），用于审批

---

## 第五步：审批任务（第一级审批）

### 接口信息
| 项目 | 内容 |
| :--- | :--- |
| URL | `POST /workflow/tasks/{taskId}/approve` |
| Headers | `Authorization: Bearer {token}` |
| Content-Type | `application/json` |

### 请求参数
```json
{
  "taskId": "87505",
  "processDefinitionKey": "leave",
  "comment": "同意请假，部门经理审批通过",
  "tenantId": 1
}
```

### 返回示例
```json
{
  "code": 200,
  "data": null
}
```

### 切换账号审批（第二级）

审批完成后，需要用**下一个审批人**的账号登录，继续审批：

```bash
# 1. 退出当前登录
# 2. 使用下一个审批人账号登录（如 lisi - HR审批）
```

```json
{
  "username": "lisi",
  "password": "admin123"
}
```

查询待办，继续审批：
```bash
GET /workflow/tasks/pending
```

### 请求参数
```json
{
  "taskId": "87507",
  "processDefinitionKey": "leave",
  "comment": "HR审批通过",
  "tenantId": 1
}
```

---

## 第六步：查看流程实例状态

### 接口信息
| 项目 | 内容 |
| :--- | :--- |
| URL | `GET /workflow/instances/{processInstanceId}` |
| Headers | `Authorization: Bearer {token}` |

### 请求参数
```
processInstanceId = 87502
```

### 返回示例
```json
{
  "code": 200,
  "data": {
    "id": "87502",
    "processDefinitionId": "leave:2:75001",
    "processDefinitionKey": "leave",
    "name": "请假流程",
    "status": "COMPLETED",
    "startTime": "2024-04-15 10:30:00",
    "endTime": "2024-04-15 14:20:00"
  }
}
```

---

## 第七步：获取流程图

### 接口信息
| 项目 | 内容 |
| :--- | :--- |
| URL | `GET /workflow/definitions/{processDefinitionId}/diagram` |
| Headers | `Authorization: Bearer {token}` |
| Response-Type | `image/png` |

### 请求参数
```
processDefinitionId = leave:2:75001
```

### 返回
返回 PNG 图片，可直接在浏览器查看或保存

---

## 完整链路汇总

| 步骤 | 接口 | 使用账号 | 说明 |
| :--- | :--- | :--- | :--- |
| 1 | `POST /auth/login` | `zhangsan` | 登录获取 token |
| 2 | `GET /workflow/definitions` | `zhangsan` | 查询已部署的流程 |
| 3 | `POST /workflow/instances` | `zhangsan` | 启动流程实例 |
| 4 | `GET /workflow/tasks/pending` | `zhangsan` | 查询待办任务 |
| 5 | `POST /workflow/tasks/{taskId}/approve` | `zhangsan` | 第一级审批（部门经理）|
| 6 | `POST /auth/login` | `lisi` | 切换账号 |
| 7 | `GET /workflow/tasks/pending` | `lisi` | 查询待办任务 |
| 8 | `POST /workflow/tasks/{taskId}/approve` | `lisi` | 第二级审批（HR）|
| 9 | `GET /workflow/instances/{id}` | 任意 | 查看流程状态 |
| 10 | `GET /workflow/definitions/{id}/diagram` | 任意 | 获取流程图 |

---

## 常见问题

### 1. 启动流程提示 "流程定义不存在"
- 检查 `processDefinitionKey` 是否正确
- 确认流程已部署：`GET /workflow/definitions`

### 2. 审批时提示 "任务不存在"
- 确认 taskId 是否正确
- 检查当前用户是否是任务的候选人/处理人

### 3. 审批后流程未继续
- 检查流程图中是否配置了正确的顺序流
- 检查节点审批人是否正确配置