#!/bin/bash
# 微信公众号后台管理系统 - 双流程全场景覆盖测试脚本
# 覆盖：项目等级评定 (fwoBuildingLevel) & 合同预审 (preApproval)

set -e

TOKEN=$(curl -s -X POST "http://localhost:3011/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)

API="http://localhost:3011/api/workflow"

echo "=========================================="
echo "1. 初始化审批组 (QA, Dev1, Dev2, Dev3, FinalQA, Special)"
echo "=========================================="

create_group() {
  local code=$1
  local name=$2
  local res
  res=$(curl -s -X POST "$API/approval-groups" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json; charset=utf-8" \
    -d "{
      \"groupCode\": \"$code\",
      \"groupName\": \"$name\",
      \"groupType\": \"STATIC\",
      \"assignmentStrategy\": \"ALL\",
      \"status\": 1,
      \"tenantId\": 1,
      \"members\": [{\"memberType\": \"USER\", \"memberId\": 1, \"status\": 1}]
    }")
  local id=$(echo "$res" | grep -o '"data":[0-9]*' | cut -d':' -f2)
  echo "[INFO] $name ($code) -> ID: $id"
}

create_group "QA_GROUP_1" "QA Info Approval"
create_group "DEV_GROUP_1" "Dev Level 1 Approval"
create_group "DEV_GROUP_2" "Dev Level 2 Approval"
create_group "DEV_GROUP_3" "Dev Level 3 Approval"
create_group "QA_GROUP_3" "Final QA Approval"
create_group "DEV_GROUP_5" "Special Approval"

echo ""
echo "=========================================="
echo "2. 场景 A: 项目等级评定 (isTopBuilding=1, isFinal=0)"
echo "路径: QA -> Dev1 -> Dev2 -> Dev3 -> FinalQA"
echo "=========================================="

run_scenario() {
  local name=$1
  local key=$2
  local vars=$3
  local expected_path=$4
  
  echo "--------------------------------------------------"
  echo "[SCENARIO] $name"
  echo "--------------------------------------------------"
  
  # Start
  local start_res=$(curl -s -X POST "$API/instances" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json; charset=utf-8" \
    -d "{
      \"processDefinitionKey\": \"$key\",
      \"businessKey\": \"TEST-$name\",
      \"initiatorId\": 1,
      \"initiatorName\": \"admin\",
      \"priority\": \"HIGH\",
      \"variables\": $vars,
      \"tenantId\": 1
    }")
  local inst_id=$(echo "$start_res" | grep -o '"data":"[^"]*"' | cut -d'"' -f4)
  echo "[START] Instance ID: $inst_id"
  
  # Loop approval
  local loop=0
  local max_loops=15
  local prev_task_id=""
  local path_log=""
  
  while [ $loop -lt $max_loops ]; do
    sleep 1
    local tasks_res=$(curl -s "$API/tasks/pending" -H "Authorization: Bearer $TOKEN")
    # Find task for this instance
    local task_id=$(echo "$tasks_res" | grep -o "\"processInstanceId\":\"$inst_id\".*\"taskId\":\"[^\"]*\"" | head -1 | grep -o '"taskId":"[^"]*"' | cut -d'"' -f4)
    local task_name=$(echo "$tasks_res" | grep -o "\"processInstanceId\":\"$inst_id\".*\"currentTaskStatus\":\"[^\"]*\"" | head -1 | grep -o '"currentTaskStatus":"[^"]*"' | cut -d'"' -f4)
    
    if [ -z "$task_id" ]; then
      echo "[END] Process finished."
      break
    fi
    
    if [ "$task_id" == "$prev_task_id" ]; then
       echo "[WARN] Task ID not changing, might be loop or error."
       break
    fi
    prev_task_id="$task_id"
    
    path_log="$path_log -> $task_name"
    echo "  [TASK] $task_name ($task_id)"
    
    # Approve
    local approve_res=$(curl -s -X POST "$API/tasks/$task_id/approve" \
      -H "Authorization: Bearer $TOKEN" \
      -H "Content-Type: application/json; charset=utf-8" \
      -d "{
        \"taskId\": \"$task_id\",
        \"initiatorId\": 1,
        \"approverId\": 1,
        \"tenantId\": 1,
        \"comment\": \"Approved\",
        \"variables\": {\"result\": \"pass\", \"isFinal\": 0}
      }")
      
    if echo "$approve_res" | grep -q '"code":200'; then
      echo "  [OK] Approved."
    else
      echo "  [FAIL] Approval failed: $approve_res"
      break
    fi
    loop=$((loop+1))
  done
  
  echo "[PATH] $path_log"
  echo ""
}

# Run Scenarios
run_scenario "A-Full-Path" "fwoBuildingLevel" '{"isTopBuilding": 1, "isFinal": 0, "group1": "1", "group2": "", "group3": "", "group6": "", "qa_final_group": "1"}' "QA -> Dev1 -> (Skip Dev2/3) -> FinalQA"

run_scenario "B-Direct-Final" "fwoBuildingLevel" '{"isTopBuilding": 0, "isFinal": 1, "qa_final_group": "1"}' "Direct -> FinalQA"

run_scenario "C-Contract-Special" "preApproval" '{"mainPosition": true, "mainBasePricePercent": 60, "group1": "1", "group2": "", "special_group": "1", "qa_final_group": "1"}' "QA -> Dev1 -> Special -> ..."

echo "=========================================="
echo "测试完成"
echo "=========================================="
