-- =====================================================
-- AI Cloud Plus - 测试流程节点配置脚本 v2.1.0
-- 版本: v2.1.0
-- 说明: 为 3 个测试流程插入对应的节点审批人配置
--       覆盖所有策略类型：GROUP/USER/ROLE/DEPT_LEADER
--       覆盖所有审批方式：OR_SIGN/COUNTER_SIGN
-- =====================================================

USE `flowable`;

-- =====================================================
-- 1. 测试流程1：或签会签测试 (test_or_counter_sign)
-- =====================================================
INSERT IGNORE INTO `wf_node_assignee_config` 
(`process_def_key`, `node_id`, `node_name`, `assignee_type`, `assignee_config`, `sign_type`, `empty_handler`, `allow_transfer`, `allow_add_sign`, `tenant_id`, `create_user_id`, `create_user_name`) VALUES
-- 节点1：部门经理审批（或签）- GROUP 策略，组ID=1
('test_or_counter_sign', 'dept_manager_or_sign', '部门经理审批(或签)', 'GROUP', '{"groupId": 1}', 'OR_SIGN', 'TO_ADMIN', 1, 1, 1, '1', '系统管理员'),
-- 节点2：总监审批（会签）- GROUP 策略，组ID=2
('test_or_counter_sign', 'director_counter_sign', '总监审批(会签)', 'GROUP', '{"groupId": 2}', 'COUNTER_SIGN', 'TO_ADMIN', 1, 1, 1, '1', '系统管理员');

-- =====================================================
-- 2. 测试流程2：指定人员角色测试 (test_user_role)
-- =====================================================
INSERT IGNORE INTO `wf_node_assignee_config` 
(`process_def_key`, `node_id`, `node_name`, `assignee_type`, `assignee_config`, `sign_type`, `empty_handler`, `allow_transfer`, `allow_add_sign`, `tenant_id`, `create_user_id`, `create_user_name`) VALUES
-- 节点1：指定人员审批（USER 策略）- 张三(2)、李四(3) 或签
('test_user_role', 'user_assignee', '指定人员审批', 'USER', '{"userIds": [2, 3]}', 'OR_SIGN', 'TO_ADMIN', 1, 1, 1, '1', '系统管理员'),
-- 节点2：角色审批（ROLE 策略）- 部门经理角色(roleId=3) 会签
('test_user_role', 'role_assignee', '角色审批', 'ROLE', '{"roleIds": [3]}', 'COUNTER_SIGN', 'TO_ADMIN', 1, 1, 1, '1', '系统管理员');

-- =====================================================
-- 3. 测试流程3：部门主管混合测试 (test_dept_leader_mixed)
-- =====================================================
INSERT IGNORE INTO `wf_node_assignee_config` 
(`process_def_key`, `node_id`, `node_name`, `assignee_type`, `assignee_config`, `sign_type`, `empty_handler`, `allow_transfer`, `allow_add_sign`, `tenant_id`, `create_user_id`, `create_user_name`) VALUES
-- 节点1：部门主管审批（DEPT_LEADER 策略）- 发起人的一级主管
('test_dept_leader_mixed', 'dept_leader_approval', '部门主管审批', 'DEPT_LEADER', '{"level": 1}', 'OR_SIGN', 'TO_ADMIN', 1, 1, 1, '1', '系统管理员'),
-- 节点2：财务审批（GROUP 策略）- 财务审批组(ID=3) 或签
('test_dept_leader_mixed', 'finance_approval', '财务审批', 'GROUP', '{"groupId": 3}', 'OR_SIGN', 'TO_ADMIN', 1, 1, 1, '1', '系统管理员'),
-- 节点3：最终确认（USER 策略）- 指定 admin(1)
('test_dept_leader_mixed', 'final_confirm', '最终确认', 'USER', '{"userIds": [1]}', 'OR_SIGN', 'TO_ADMIN', 1, 1, 1, '1', '系统管理员');

-- =====================================================
-- 验证数据
-- =====================================================
SELECT 
    process_def_key AS '流程Key',
    node_id AS '节点ID',
    node_name AS '节点名称',
    assignee_type AS '策略类型',
    assignee_config AS '策略配置',
    sign_type AS '审批方式',
    empty_handler AS '空处理'
FROM wf_node_assignee_config 
WHERE delete_flag = 0 
ORDER BY process_def_key, node_id;
