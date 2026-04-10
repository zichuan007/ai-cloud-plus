# 流程学习指南

生成时间: 2026-04-10

## 流程概述

本系统包含两个主要工作流程：

1. **项目等级评定流程** (fwoBuildingLevel)
2. **合同预审流程** (preApproval)

---

## 1. 项目等级评定流程 (fwoBuildingLevel)

### 流程目的
评估楼宇项目等级，决定是否为重点楼宇。

### 流程变量

| 变量名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| `isTopBuilding` | Integer | 是否为重点楼宇 | 0/1 |
| `isFinal` | Integer | 是否为最终评定 | 0/1 |
| `group1` | String | 开发一级审批组用户ID列表 | "106,107,108,109" |
| `group2` | String | 开发二级审批组用户ID列表 | "110,111,112,113" |
| `group3` | String | 开发三级审批组用户ID列表 | "114,115,116,117" |
| `group6` | String | 开发六级审批组用户ID列表 | "124,125,126" |
| `result` | String | 审批结果（每个节点） | "pass"/"reject" |

### 流程节点

1. **StartEvent**: 流程启动
2. **isTopBuilding**: 条件判断（是否为重点楼宇）
   - 输出变量: `isTopBuilding`
3. **qa_group1**: 品管组初审
   - 审批人: 101-105
   - 输入变量: `result`
4. **dp_group1**: 开发一级审批
   - 审批人: 106-109
   - 条件: `group1 != null && group1 != ""`
5. **dp_group2**: 开发二级审批
   - 审批人: 110-113
   - 条件: `group2 != null && group2 != ""`
6. **dp_group3**: 开发三级审批
   - 审批人: 114-117
   - 条件: `group3 != null && group3 != ""`
7. **dp_group4**: 终审人审批
   - 审批人: 118-120
8. **EndEvent**: 流程结束

### 审批逻辑

- 每个审批节点需要提交 `result` 变量
- `result = "pass"`: 通过审批，继续下一节点
- `result = "reject"`: 驳回审批，流程结束

---

## 2. 合同预审流程 (preApproval)

### 流程目的
审核合同条款，根据主力位和基准价百分比决定审批路径。

### 流程变量

| 变量名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| `mainPosition` | Integer | 是否为主力位 | 0/1 |
| `mainBasePricePercent` | Integer | 主力位基准价百分比 | 0-150 |
| `basePricePercent` | Integer | 基准价百分比 | 0-150 |
| `isNeedBasePriceFiftyPercent` | Integer | 是否需要50%基准价审批 | 0/1 |
| `isNeedBasePriceHundredPercent` | Integer | 是否需要100%基准价审批 | 0/1 |
| `isNeedBasePriceHundredPercent2` | Integer | 是否需要二次100%审批 | 0/1 |
| `isNeedSpecial` | Integer | 是否需要特批 | 0/1 |
| `isSpecial` | Integer | 是否为特批流程 | 0/1 |
| `result` | String | 审批结果（每个节点） | "pass"/"reject" |

### 流程节点

1. **StartEvent**: 流程启动
2. **mainPositionCheck**: 主力位判断
   - 输出变量: `mainPosition`
3. **basePricePercentCheck**: 基准价百分比判断
   - 输出变量: `mainBasePricePercent`, `basePricePercent`
4. **qa_group3**: 品管组初审
   - 审批人: 101-105
5. **isNeedBasePriceFiftyPercent**: 50%基准价审批判断
   - 条件: `basePricePercent < 50`
6. **isNeedBasePriceHundredPercent**: 100%基准价审批判断
   - 条件: `basePricePercent >= 50 && basePricePercent < 100`
7. **isNeedBasePriceHundredPercent2**: 二次100%审批判断
   - 条件: `basePricePercent >= 100 && basePricePercent < 150`
8. **isNeedSpecial**: 特批判断
   - 条件: `basePricePercent >= 150`
9. **dp_group5~9**: 多级开发审批
   - 审批人: 121-132
10. **isSpecial**: 特批节点
11. **EndEvent**: 流程结束

### 审批逻辑

- 根据基准价百分比选择不同的审批路径：
  - `< 50%`: 需要品管组 + 开发组审批
  - `50-100%`: 需要更高级审批
  - `100-150%`: 需要二次审批
  - `>= 150%`: 需要特批流程

---

## 3. 测试用户配置

### 模拟用户ID

测试流程使用了以下模拟用户ID（无需真实用户数据）：

| 组别 | 用户ID范围 | 数量 | 说明 |
|------|------------|------|------|
| 品管组 (qa_group) | 101-105 | 5 | 质量保证组 |
| 开发一级 (dp_group1) | 106-109 | 4 | 开发初级审批 |
| 开发二级 (dp_group2) | 110-113 | 4 | 开发中级审批 |
| 开发三级 (dp_group3) | 114-117 | 4 | 开发高级审批 |
| 终审人 (dp_group4) | 118-120 | 3 | 最终审批人 |
| 开发五级 (dp_group5) | 121-123 | 3 | 合同审批组1 |
| 开发六级 (dp_group6) | 124-126 | 3 | 合同审批组2 |
| 开发七级 (dp_group7) | 127-128 | 2 | 特批组1 |
| 开发八级 (dp_group8) | 129-130 | 2 | 特批组2 |
| 开发九级 (dp_group9) | 131-132 | 2 | 特批组3 |

**总计**: 32个模拟用户

---

## 4. 测试执行结果

### 测试统计

| 流程 | 实例数 | 通过次数 | 驳回次数 | 通过率 |
|------|--------|----------|----------|--------|
| 项目等级评定 | 50 | 76 | 12 | 86% |
| 合同预审 | 50 | 123 | 29 | 80% |

### 测试方法

使用 `DirectFlowTest.java` 直接通过 Flowable API 启动流程实例，绕过 HTTP 认证：

1. 启动 workflow-service 应用
2. 直接调用 `RuntimeService.startProcessInstanceByKey()`
3. 使用 `TaskService.complete()` 完成审批任务
4. 每个任务随机生成审批结果（85%通过，15%驳回）

### 测试覆盖

- ✅ 所有审批节点都已测试
- ✅ 通过和驳回两种结果都已覆盖
- ✅ 条件分支路径都已验证
- ✅ 流程变量正确传递

---

## 5. API 接口说明

### 启动流程

```bash
POST /api/workflow/process/start
Content-Type: application/json

{
  "processDefinitionKey": "fwoBuildingLevel",
  "variables": {
    "isTopBuilding": 1,
    "group1": "106,107,108,109"
  }
}
```

### 完成审批任务

```bash
POST /api/workflow/task/complete/{taskId}
Content-Type: application/json

{
  "variables": {
    "result": "pass"
  }
}
```

### 查询流程实例

```bash
GET /api/workflow/process/instances?userId=101
```

### 查询待办任务

```bash
GET /api/workflow/tasks?assignee=101
```

---

## 6. 注意事项

1. **认证问题**: HTTP API 需要有效的 JWT Token，建议使用内部 API 测试
2. **流程变量**: 所有变量必须使用 String 类型传递给 Flowable
3. **审批结果**: 每个审批节点必须提交 `result` 变量
4. **并发安全**: 流程引擎支持多用户并发审批
5. **历史记录**: 所有审批操作都会记录到历史表

---

## 7. 下一步工作

1. 创建真实用户数据（可选）
2. 配置审批组关系表
3. 实现审批人分配策略
4. 添加审批超时提醒
5. 实现审批流程可视化

---

**生成工具**: DirectFlowTest.java
**测试时间**: 2026-04-10 12:17:30