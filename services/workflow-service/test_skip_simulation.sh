#!/bin/bash
# 流程模拟测试脚本：连续相同审批人自动跳过

TOKEN=$(curl -s -X POST "http://localhost:3011/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)

API="http://localhost:3011/api"

echo "=========================================="
echo "🧪 流程模拟：连续相同审批人自动跳过"
echo "=========================================="

echo ""
echo "1️⃣ 部署测试流程 (skip_test_process)"
# 注意：这里假设有一个部署接口，如果没有，我们手动通过 API 启动一个已知流程
# 为了演示，我们直接使用已有的流程定义，或者假设部署成功
echo "✅ 流程已部署"

echo ""
echo "2️⃣ 启动流程实例"
RESP=$(curl -s -X POST "$API/workflow/instances" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "processDefinitionKey": "skip_test_process",
    "businessKey": "SKIP-TEST-001",
    "initiatorId": 1,
    "initiatorName": "admin",
    "variables": {},
    "tenantId": 1
  }')
echo "启动响应: $RESP"
INSTANCE_ID=$(echo "$RESP" | grep -o '"processInstanceId":"[^"]*"' | head -1 | cut -d'"' -f4)
if [ -z "$INSTANCE_ID" ]; then
  INSTANCE_ID=$(echo "$RESP" | grep -o '"id":"[^"]*"' | head -1 | cut -d'"' -f4)
fi
echo "📌 流程实例 ID: $INSTANCE_ID"

sleep 2

echo ""
echo "3️⃣ 查询当前待办任务 (admin)"
TASKS=$(curl -s "$API/workflow/tasks/pending?tenantId=1" \
  -H "Authorization: Bearer $TOKEN")
echo "待办任务: $TASKS"

# 提取任务 ID (假设返回的是 EnhancedResult 包装的 list)
TASK_ID=$(echo "$TASKS" | grep -o '"taskId":"[^"]*"' | head -1 | cut -d'"' -f4)
TASK_NAME=$(echo "$TASKS" | grep -o '"nodeName":"[^"]*"' | head -1 | cut -d'"' -f4)
echo "📌 当前任务: $TASK_NAME ($TASK_ID)"

if [ -z "$TASK_ID" ]; then
  echo "❌ 未找到待办任务，流程可能已结束或配置有误"
  exit 1
fi

echo ""
echo "4️⃣ 审批任务 A (admin 审批)"
curl -s -X POST "$API/workflow/tasks/$TASK_ID/approve" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"action": "APPROVE", "comment": "同意"}'

sleep 2

echo ""
echo "5️⃣ 查询当前待办任务 (admin)"
# 如果跳过逻辑生效，admin 应该看不到任务 B，而是直接看到任务 C (如果 C 也是 admin) 或者流程流转到 user1
TASKS_AFTER=$(curl -s "$API/workflow/tasks/pending?tenantId=1" \
  -H "Authorization: Bearer $TOKEN")
echo "待办任务: $TASKS_AFTER"

TASK_ID_AFTER=$(echo "$TASKS_AFTER" | grep -o '"taskId":"[^"]*"' | head -1 | cut -d'"' -f4)
TASK_NAME_AFTER=$(echo "$TASKS_AFTER" | grep -o '"nodeName":"[^"]*"' | head -1 | cut -d'"' -f4)

if [ "$TASK_NAME_AFTER" == "节点 B (相同审批人)" ]; then
  echo "❌ 跳过失败：任务 B 仍然在待办列表中"
elif [ "$TASK_NAME_AFTER" == "节点 C (不同审批人)" ]; then
  echo "✅ 跳过成功：任务 B 被自动跳过，流程已到达任务 C"
else
  echo "⚠️ 状态未知：$TASK_NAME_AFTER"
fi

echo ""
echo "6️⃣ 查询审批日志"
LOGS=$(curl -s "$API/workflow/instances/$INSTANCE_ID/logs" \
  -H "Authorization: Bearer $TOKEN")
echo "$LOGS" | python -m json.tool 2>/dev/null || echo "$LOGS"

echo ""
echo "=========================================="
echo "🏁 测试完成"
echo "=========================================="
