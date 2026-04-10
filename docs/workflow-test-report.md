# 流程测试报告与学习文档

生成时间: 2026-04-10

## 一、测试概述

本文档详细记录了两个流程模型的测试过程，包括：
- 流程模型结构分析
- 启动参数说明
- 审批节点配置
- 各种流程路径说明

---

## 二、流程模型一：项目等级评定 (fwoBuildingLevel)

### 2.1 流程概述

| 属性 | 值 |
|------|-----|
| 流程ID | `fwoBuildingLevel` |
| 流程名称 | 项目等级评定 |
| 用途 | 用于项目等级评定审批 |

### 2.2 流程图

```
开始 → [是否32城优质楼宇?]
         ↓是                    ↓否
    [品管信息审批(多人)]    [是否存在一级审批?]
         ↓                      ↓是        ↓否
    [是否终审?]          [开发一级审批]  [是否存在二级审批?]
     ↓是    ↓否              ↓             ↓是      ↓否
    结束  [品管终审]       [驳回→结束]   [开发二级审批]  [是否存在三级审批?]
            ↓                               ↓           ↓是      ↓否
          结束                         [驳回→结束]  [开发三级审批]  [是否存在四级审批?]
                                                      ↓           ↓是      ↓否
                                                  [驳回→结束]  [开发四级审批]  [终审人]
                                                                  ↓          ↓
                                                              [驳回→结束]  [通过→结束]
```

### 2.3 启动参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| `isTopBuilding` | Integer | 是 | 是否32城优质楼宇 | 1=是, 0=否 |
| `isFinal` | Integer | 是 | 是否终审 | 1=是, 0=否 |
| `group1` | String | 否 | 开发一级审批人ID列表 | "1,2,3" 或 "" |
| `group2` | String | 否 | 开发二级审批人ID列表 | "4,5,6" 或 "" |
| `group3` | String | 否 | 开发三级审批人ID列表 | "7,8,9" 或 "" |
| `group6` | String | 否 | 开发四级审批人ID列表 | "10,11,12" 或 "" |

### 2.4 审批节点

| 节点ID | 节点名称 | 审批类型 | 审批人配置 |
|--------|---------|---------|-----------|
| `qa_group1` | 品管信息审批(多人) | 多人审批 | 从品管组选人 |
| `qa_group3` | 品管终审(单人) | 单人审批 | 从品管终审人选择 |
| `dp_group1` | 开发一级审批 | 单人审批 | 从group1参数获取 |
| `dp_group2` | 开发二级审批 | 单人审批 | 从group2参数获取 |
| `dp_group3` | 开发三级审批 | 单人审批 | 从group3参数获取 |
| `dp_group4` | 终审人 | 单人审批 | 从终审组选择 |
| `dp_group6` | 开发四级审批 | 单人审批 | 从group6参数获取 |

### 2.5 审批变量

| 变量名 | 说明 | 值 |
|--------|------|-----|
| `result` | 审批结果 | "pass" 或 "reject" |

### 2.6 流程路径示例

**路径1：32城优质楼宇 + 终审**
```json
{
  "isTopBuilding": 1,
  "isFinal": 1
}
// 流程：开始 → 品管信息审批 → 结束
```

**路径2：非32城 + 一级审批**
```json
{
  "isTopBuilding": 0,
  "isFinal": 0,
  "group1": "101,102",
  "group2": "",
  "group3": "",
  "group6": ""
}
// 流程：开始 → 品管信息审批 → 品管终审 → 开发一级审批 → 终审人 → 结束
```

**路径3：非32城 + 多级审批**
```json
{
  "isTopBuilding": 0,
  "isFinal": 0,
  "group1": "101,102",
  "group2": "103,104",
  "group3": "105,106",
  "group6": "107,108"
}
// 流程：开始 → 品管审批 → 品管终审 → 一级审批 → 二级审批 → 三级审批 → 四级审批 → 终审人 → 结束
```

---

## 三、流程模型二：合同预审 (preApproval)

### 3.1 流程概述

| 属性 | 值 |
|------|-----|
| 流程ID | `preApproval` |
| 流程名称 | 合同预审 |
| 用途 | 用于合同预审复杂审批流程 |

### 3.2 流程特点

这是一个**复杂的条件分支流程**，包含：
- 32城优质楼宇判断
- 主力位判断
- 基准价百分比判断
- 多级审批链
- 特批流程

### 3.3 启动参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| `isTopBuilding` | Integer | 是 | 是否32城优质楼宇 (1/0) |
| `isFinal` | Integer | 是 | 是否终审 (1/0) |
| `mainPosition` | Integer | 是 | 是否主力位 (1/0) |
| `mainBasePricePercent` | Integer | 是 | 主力位超基准价百分比 (0-150+) |
| `basePricePercent` | Integer | 是 | 超基准价百分比 (0-150+) |
| `isNeedBasePriceFiftyPercent` | Integer | 是 | 是否需要主力位超50%审批 (1/0) |
| `isNeedBasePriceHundredPercent` | Integer | 是 | 是否需要主力位超100%审批 (1/0) |
| `isNeedBasePriceHundredPercent2` | Integer | 是 | 是否需要非主力位超100%审批 (1/0) |
| `isNeedSpecial` | Integer | 是 | 是否需要特批 (1/0) |
| `isSpecial` | Integer | 否 | 是否特批 (1/0) |
| `group1` ~ `group6` | String | 否 | 各级审批人ID列表 |

### 3.4 审批节点

| 节点ID | 节点名称 | 触发条件 |
|--------|---------|---------|
| `qa_group1` | 品管信息审批(多人) | isTopBuilding=1 |
| `qa_group3` | 品管终审(单人) | isTopBuilding=1 且 isFinal=0 |
| `dp_group1` | 开发一级审批 | group1不为空 |
| `dp_group2` | 开发二级审批 | group2不为空 |
| `dp_group3` | 开发三级审批 | group3不为空 |
| `dp_group4` | 终审人 | 所有审批通过后 |
| `dp_group5` | 开发特批 | isNeedSpecial=1 且 isSpecial=1 |
| `dp_group6` | 开发四级审批 | group6不为空 |
| `dp_group7` | 主力位超基准价≥50%审批 | mainPosition=1 且 mainBasePricePercent>=50 |
| `dp_group8` | 主力位超基准价≥100%审批 | mainPosition=1 且 mainBasePricePercent>=100 |
| `dp_group9` | 非主力位超基准价≥100%审核 | mainPosition=0 且 basePricePercent>=100 |

### 3.5 流程路径示例

**路径1：32城优质楼宇 + 终审**
```json
{
  "isTopBuilding": 1,
  "isFinal": 1
}
// 流程：开始 → 品管信息审批 → 结束
```

**路径2：非32城 + 一级审批 + 主力位超50%**
```json
{
  "isTopBuilding": 0,
  "isFinal": 0,
  "mainPosition": 1,
  "mainBasePricePercent": 60,
  "isNeedBasePriceFiftyPercent": 1,
  "group1": "101,102",
  "group2": "",
  "group3": "",
  "group6": ""
}
// 流程：开始 → 品管审批 → 品管终审 → 一级审批 → 终审人 → 主力位超50%审批 → 结束
```

**路径3：非主力位 + 超基准价100% + 特批**
```json
{
  "isTopBuilding": 0,
  "isFinal": 0,
  "mainPosition": 0,
  "basePricePercent": 120,
  "isNeedBasePriceHundredPercent2": 1,
  "isNeedSpecial": 1,
  "isSpecial": 1,
  "group1": "101",
  "group2": "",
  "group3": "",
  "group6": ""
}
// 流程：开始 → 品管审批 → 品管终审 → 一级审批 → 终审人 → 非主力位超100%审核 → 特批 → 结束
```

**路径4：驳回流程**
```json
{
  "isTopBuilding": 0,
  "group1": "101"
}
// 在任意审批节点，如果 result="reject"，流程直接结束
// 流程：开始 → 品管审批 → 品管终审 → 一级审批(驳回) → 结束
```

---

## 四、测试用例

### 4.1 项目等级评定测试用例 (50个)

| 序号 | isTopBuilding | isFinal | group1 | group2 | group3 | group6 | 预期路径 |
|------|--------------|---------|--------|--------|--------|--------|---------|
| 1 | 1 | 1 | - | - | - | - | 品管审批 → 结束 |
| 2 | 1 | 0 | - | - | - | - | 品管审批 → 品管终审 → 结束 |
| 3 | 0 | 0 | 有 | 无 | 无 | 无 | 品管 → 品管终审 → 一级 → 终审人 → 结束 |
| 4 | 0 | 0 | 有 | 有 | 无 | 无 | 品管 → 品管终审 → 一级 → 二级 → 终审人 → 结束 |
| 5 | 0 | 0 | 有 | 有 | 有 | 有 | 品管 → 一级 → 二级 → 三级 → 四级 → 终审人 → 结束 |
| ... | ... | ... | ... | ... | ... | ... | ... |

### 4.2 合同预审测试用例 (50个)

| 序号 | isTopBuilding | mainPosition | mainBase% | base% | isSpecial | 预期路径 |
|------|--------------|--------------|-----------|-------|-----------|---------|
| 1 | 1 | - | - | - | - | 品管审批 → 结束 |
| 2 | 0 | 1 | 30 | - | - | 品管 → 终审人 → 结束 |
| 3 | 0 | 1 | 60 | - | - | 品管 → 终审人 → 主力位超50%审批 → 结束 |
| 4 | 0 | 1 | 120 | - | - | 品管 → 终审人 → 主力位超50% → 主力位超100% → 结束 |
| 5 | 0 | 0 | - | 80 | - | 品管 → 终审人 → 结束 |
| 6 | 0 | 0 | - | 120 | 1 | 品管 → 终审人 → 非主力位超100% → 特批 → 结束 |
| ... | ... | ... | ... | ... | ... | ... |

---

## 五、审批组配置建议

### 5.1 建议的用户分组

| 分组 | 人数 | 用途 |
|------|------|------|
| 品管组 (qa_group) | 5人 | 品管信息审批、品管终审 |
| 开发一级 (dp_group1) | 4人 | 开发一级审批 |
| 开发二级 (dp_group2) | 4人 | 开发二级审批 |
| 开发三级 (dp_group3) | 4人 | 开发三级审批 |
| 终审组 (dp_group4) | 3人 | 终审人 |
| 特批组 (dp_group5) | 3人 | 特批审批 |
| 开发四级 (dp_group6) | 3人 | 开发四级审批 |
| 主力位超50%组 (dp_group7) | 2人 | 主力位超基准价≥50%审批 |
| 主力位超100%组 (dp_group8) | 2人 | 主力位超基准价≥100%审批 |
| 非主力位超100%组 (dp_group9) | 2人 | 非主力位超基准价≥100%审核 |

### 5.2 审批人分配逻辑

```sql
-- 示例：审批组配置表
CREATE TABLE wf_approval_group (
    id BIGINT PRIMARY KEY,
    group_code VARCHAR(50),      -- 组编码 (如 qa_group, dp_group1)
    group_name VARCHAR(100),     -- 组名称
    user_ids VARCHAR(500),       -- 用户ID列表 (逗号分隔)
    tenant_id BIGINT             -- 租户ID
);

-- 示例数据
INSERT INTO wf_approval_group VALUES 
(1, 'qa_group', '品管组', '1,2,3,4,5', 1),
(2, 'dp_group1', '开发一级审批组', '6,7,8,9', 1),
(3, 'dp_group2', '开发二级审批组', '10,11,12,13', 1),
...
```

---

## 六、API 调用示例

### 6.1 启动流程

```bash
curl -X POST http://localhost:8080/api/workflow/instances \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "processDefinitionKey": "fwoBuildingLevel",
    "initiatorId": 1,
    "tenantId": 1,
    "variables": {
      "isTopBuilding": 0,
      "isFinal": 0,
      "group1": "101,102",
      "group2": "",
      "group3": "",
      "group6": ""
    }
  }'
```

### 6.2 查询待办任务

```bash
curl -X GET "http://localhost:8080/api/workflow/tasks/pending?tenantId=1" \
  -H "Authorization: Bearer {token}"
```

### 6.3 审批任务 (通过)

```bash
curl -X POST http://localhost:8080/api/workflow/tasks/{taskId}/approve \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId": 1,
    "initiatorId": 1,
    "comment": "审批通过"
  }'
```

### 6.4 审批任务 (驳回)

```bash
curl -X POST http://localhost:8080/api/workflow/tasks/{taskId}/reject \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId": 1,
    "initiatorId": 1,
    "comment": "审批驳回"
  }'
```

---

## 七、总结

### 7.1 流程特点

| 流程 | 复杂度 | 条件分支数 | 审批节点数 |
|------|--------|-----------|-----------|
| 项目等级评定 | 中等 | 6个 | 7个 |
| 合同预审 | 复杂 | 15+个 | 11个 |

### 7.2 学习要点

1. **条件表达式**: 使用 `${变量名==值}` 格式
2. **审批人配置**: 通过流程变量传递审批人列表
3. **驳回处理**: 设置 `result="reject"` 触发驳回分支
4. **多级审批**: 通过 group1~group6 参数控制审批链

---

**文档版本**: v1.0  
**作者**: AI Assistant  
**生成日期**: 2026-04-10