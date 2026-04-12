#!/bin/bash

# =====================================================
# 微信公众号后台管理系统 - 流程引擎全链路测试脚本
# 功能: 覆盖正常流转、驳回、异常处理、批量压测
# 作者: AI Assistant
# 日期: 2026-04-11
# =====================================================

# 配置
BASE_URL="http://localhost:3011/api"
AUTH_URL="$BASE_URL/auth/login"
WORKFLOW_URL="$BASE_URL/workflow"
USERNAME="admin"
PASSWORD="admin123"

# 颜色输出
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

log_info() { echo -e "${GREEN}[INFO]${NC} $1"; }
log_warn() { echo -e "${YELLOW}[WARN]${NC} $1"; }
log_error() { echo -e "${RED}[ERROR]${NC} $1"; }
log_step() { echo -e "${BLUE}[STEP]${NC} $1"; }

# 全局变量
TOKEN=""

# 1. 登录获取 Token
login() {
    log_step "1. 正在登录获取 Token..."
    RES=$(curl -s -X POST "$AUTH_URL" \
        -H "Content-Type: application/json" \
        -d "{\"username\":\"$USERNAME\",\"password\":\"$PASSWORD\"}")
    
    TOKEN=$(echo "$RES" | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)
    
    if [ -z "$TOKEN" ]; then
        log_error "登录失败！请检查用户名密码或服务状态。"
        exit 1
    fi
    log_info "登录成功。Token: ${TOKEN:0:20}..."
}

# 2. 启动流程实例
start_process() {
    local process_key=$1
    local business_key=$2
    local variables=$3
    
    log_step "启动流程: $process_key (业务 Key: $business_key)"
    
    PAYLOAD="{
        \"processDefinitionKey\": \"$process_key\",
        \"businessKey\": \"$business_key\",
        \"initiatorId\": 1,
        \"initiatorName\": \"admin\",
        \"priority\": \"HIGH\",
        \"variables\": $variables,
        \"tenantId\": 1
    }"
    
    RES=$(curl -s -X POST "$WORKFLOW_URL/instances" \
        -H "Authorization: Bearer $TOKEN" \
        -H "Content-Type: application/json" \
        -d "$PAYLOAD")
    
    if echo "$RES" | grep -q '"code":200'; then
        INST_ID=$(echo "$RES" | grep -o '"data":"[^"]*"' | cut -d'"' -f4)
        log_info "✅ 启动成功! 实例 ID: $INST_ID"
        echo "$INST_ID"
    else
        log_error "❌ 启动失败: $RES"
        echo "FAIL"
    fi
}

# 3. 查询当前用户的待办任务
get_my_tasks() {
    log_step "查询待办任务..."
    RES=$(curl -s "$WORKFLOW_URL/tasks/pending" \
        -H "Authorization: Bearer $TOKEN")
    
    # 简单解析任务 ID 和名称
    TASK_IDS=($(echo "$RES" | grep -o '"id":"[^"]*"' | cut -d'"' -f4))
    TASK_NAMES=($(echo "$RES" | grep -o '"name":"[^"]*"' | cut -d'"' -f4))
    
    if [ ${#TASK_IDS[@]} -eq 0 ]; then
        log_warn "当前无待办任务。"
        return 1
    fi
    
    log_info "找到 ${#TASK_IDS[@]} 个待办任务:"
    for i in "${!TASK_IDS[@]}"; do
        log_info "  - 任务 ID: ${TASK_IDS[$i]}, 名称: ${TASK_NAMES[$i]}"
    done
    return 0
}

# 4. 审批任务
approve_task() {
    local task_id=$1
    local comment=${2:-"审批通过"}
    
    log_step "审批任务: $task_id"
    RES=$(curl -s -X POST "$WORKFLOW_URL/tasks/$task_id/approve" \
        -H "Authorization: Bearer $TOKEN" \
        -H "Content-Type: application/json" \
        -d "{\"comment\": \"$comment\"}")
    
    if echo "$RES" | grep -q '"code":200'; then
        log_info "✅ 审批成功!"
    else
        log_error "❌ 审批失败: $RES"
    fi
}

# 5. 驳回任务
reject_task() {
    local task_id=$1
    local comment=${2:-"审批驳回"}
    
    log_step "驳回任务: $task_id"
    RES=$(curl -s -X POST "$WORKFLOW_URL/tasks/$task_id/reject" \
        -H "Authorization: Bearer $TOKEN" \
        -H "Content-Type: application/json" \
        -d "{\"comment\": \"$comment\"}")
    
    if echo "$RES" | grep -q '"code":200'; then
        log_info "✅ 驳回成功!"
    else
        log_error "❌ 驳回失败: $RES"
    fi
}

# =====================================================
# 测试场景执行
# =====================================================

run_scenario_1_normal_flow() {
    log_warn "=========================================="
    log_warn "场景 1: 正常流转测试 (项目等级评定)"
    log_warn "=========================================="
    
    # 启动一个 isTopBuilding=1 的流程
    INST_ID=$(start_process "fwoBuildingLevel" "TEST-NORMAL-001" '{"isTopBuilding": 1}')
    [ "$INST_ID" == "FAIL" ] && return
    
    # 循环审批直到流程结束
    local max_loops=10
    local loop=0
    while [ $loop -lt $max_loops ]; do
        sleep 1
        if get_my_tasks; then
            # 获取第一个任务 ID
            FIRST_TASK=$(curl -s "$WORKFLOW_URL/tasks/pending" -H "Authorization: Bearer $TOKEN" | grep -o '"id":"[^"]*"' | head -1 | cut -d'"' -f4)
            if [ -n "$FIRST_TASK" ]; then
                approve_task "$FIRST_TASK" "自动审批 - 场景 1"
                loop=$((loop+1))
            else
                break
            fi
        else
            break
        fi
    done
    log_info "场景 1 执行完毕。"
}

run_scenario_2_reject_flow() {
    log_warn "=========================================="
    log_warn "场景 2: 驳回流程测试"
    log_warn "=========================================="
    
    INST_ID=$(start_process "fwoBuildingLevel" "TEST-REJECT-001" '{"isTopBuilding": 0}')
    [ "$INST_ID" == "FAIL" ] && return
    
    sleep 1
    if get_my_tasks; then
        FIRST_TASK=$(curl -s "$WORKFLOW_URL/tasks/pending" -H "Authorization: Bearer $TOKEN" | grep -o '"id":"[^"]*"' | head -1 | cut -d'"' -f4)
        if [ -n "$FIRST_TASK" ]; then
            reject_task "$FIRST_TASK" "测试驳回 - 场景 2"
        fi
    fi
    log_info "场景 2 执行完毕。"
}

run_scenario_3_batch_test() {
    log_warn "=========================================="
    log_warn "场景 3: 批量压测 (启动 50 个流程)"
    log_warn "=========================================="
    
    local count=50
    for i in $(seq 1 $count); do
        # 随机变量
        VAL=$((RANDOM % 2))
        start_process "fwoBuildingLevel" "TEST-BATCH-$i" "{\"isTopBuilding\": $VAL}" > /dev/null
        echo -ne "进度: $i/$count\r"
    done
    echo ""
    log_info "场景 3 执行完毕。已启动 $count 个流程实例。"
}

run_scenario_4_error_handling() {
    log_warn "=========================================="
    log_warn "场景 4: 异常处理测试"
    log_warn "=========================================="
    
    log_step "测试缺少必要变量..."
    start_process "fwoBuildingLevel" "TEST-ERROR-MISSING" '{}'
    
    log_step "测试无效流程定义 Key..."
    start_process "invalid_key" "TEST-ERROR-KEY" '{}'
    
    log_info "场景 4 执行完毕。"
}

# 主入口
main() {
    log_info "开始执行流程引擎全链路测试..."
    login
    
    run_scenario_1_normal_flow
    echo ""
    run_scenario_2_reject_flow
    echo ""
    run_scenario_3_batch_test
    echo ""
    run_scenario_4_error_handling
    
    log_info "=========================================="
    log_info "所有测试场景执行完成！"
    log_info "=========================================="
}

main
