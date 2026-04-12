#!/bin/bash
# 微信公众号后台管理系统 - 流程引擎全链路测试脚本 (修复版)
# 修复内容：添加缺失的 tenantId 参数

set -e

TOKEN=$(curl -s -X POST "http://localhost:3011/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)

API="http://localhost:3011/api/workflow"

echo "=========================================="
echo "1. 创建审批组 (已修复 tenantId)"
echo "=========================================="

# 创建品管审批组
echo "[INFO] 创建 QA 审批组..."
QA_RES=$(curl -s -X POST "$API/approval-groups" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json; charset=utf-8" \
  -d '{
    "groupCode": "QA_GROUP_1",
    "groupName": "QA Info Approval Group",
    "groupType": "STATIC",
    "assignmentStrategy": "ALL",
    "status": 1,
    "tenantId": 1,
    "members": [{"memberType": "USER", "memberId": 1, "status": 1}]
  }')
echo "[RESP] $QA_RES"
QA_ID=$(echo "$QA_RES" | grep -o '"data":[0-9]*' | cut -d':' -f2)
echo "[INFO] QA Group ID: $QA_ID"

# 创建开发审批组
echo "[INFO] 创建 Dev 审批组..."
DEV_RES=$(curl -s -X POST "$API/approval-groups" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json; charset=utf-8" \
  -d '{
    "groupCode": "DEV_GROUP_1",
    "groupName": "Dev Level 1 Approval Group",
    "groupType": "STATIC",
    "assignmentStrategy": "ALL",
    "status": 1,
    "tenantId": 1,
    "members": [{"memberType": "USER", "memberId": 1, "status": 1}]
  }')
echo "[RESP] $DEV_RES"
DEV_ID=$(echo "$DEV_RES" | grep -o '"data":[0-9]*' | cut -d':' -f2)
echo "[INFO] Dev Group ID: $DEV_ID"

echo ""
echo "=========================================="
echo "2. 启动流程实例 (fwoBuildingLevel)"
echo "=========================================="

echo "[INFO] 启动流程..."
START_RES=$(curl -s -X POST "$API/instances" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json; charset=utf-8" \
  -d '{
    "processDefinitionKey": "fwoBuildingLevel",
    "businessKey": "TEST-ENG-002",
    "initiatorId": 1,
    "initiatorName": "admin",
    "priority": "HIGH",
    "variables": {
      "isTopBuilding": 1,
      "isFinal": 0,
      "group1": "QA_GROUP_1",
      "group2": "DEV_GROUP_1"
    },
    "tenantId": 1
  }')
echo "[RESP] $START_RES"
INST_ID=$(echo "$START_RES" | grep -o '"data":"[^"]*"' | cut -d'"' -f4)
echo "[INFO] Process Instance ID: $INST_ID"

if [ -z "$INST_ID" ]; then
  echo "[ERROR] 流程启动失败，请检查上方响应。"
  exit 1
fi

echo ""
echo "=========================================="
echo "3. 查询当前待办任务"
echo "=========================================="

echo "[INFO] 查询待办..."
TASKS_RES=$(curl -s "$API/tasks/pending" \
  -H "Authorization: Bearer $TOKEN")
echo "[RESP] $TASKS_RES"

TASK_ID=$(echo "$TASKS_RES" | grep -o '"taskId":"[^"]*"' | head -1 | cut -d'"' -f4)
TASK_NAME=$(echo "$TASKS_RES" | grep -o '"name":"[^"]*"' | head -1 | cut -d'"' -f4)

if [ -z "$TASK_ID" ]; then
  echo "[WARN] 未找到待办任务。"
  exit 1
fi

echo "[INFO] 找到任务 ID: $TASK_ID, 名称: $TASK_NAME"

echo ""
echo "=========================================="
echo "4. 审批任务 (Approve)"
echo "=========================================="

echo "[INFO] 审批任务 $TASK_ID..."
APPROVE_RES=$(curl -s -X POST "$API/tasks/$TASK_ID/approve" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json; charset=utf-8" \
  -d '{
    "taskId": "'"$TASK_ID"'",
    "initiatorId": 1,
    "approverId": 1,
    "tenantId": 1,
    "comment": "Approved by admin (Test)",
    "variables": {
      "result": "pass"
    }
  }')
echo "[RESP] $APPROVE_RES"

echo ""
echo "=========================================="
echo "5. 验证任务流转"
echo "=========================================="

echo "[INFO] 再次查询待办..."
TASKS_RES2=$(curl -s "$API/tasks/pending" \
  -H "Authorization: Bearer $TOKEN")
echo "[RESP] $TASKS_RES2"

NEW_TASK_ID=$(echo "$TASKS_RES2" | grep -o '"taskId":"[^"]*"' | head -1 | cut -d'"' -f4)
NEW_TASK_NAME=$(echo "$TASKS_RES2" | grep -o '"name":"[^"]*"' | head -1 | cut -d'"' -f4)

if [ "$NEW_TASK_ID" != "$TASK_ID" ]; then
  echo "[SUCCESS] 任务已流转！新任务: $NEW_TASK_NAME ($NEW_TASK_ID)"
else
  echo "[WARN] 任务未流转，仍在当前节点。"
fi

echo ""
echo "=========================================="
echo "测试完成"
echo "=========================================="
