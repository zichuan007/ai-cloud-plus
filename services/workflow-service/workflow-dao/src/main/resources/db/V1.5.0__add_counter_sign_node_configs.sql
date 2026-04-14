-- =====================================================
-- AI Cloud Plus - 或签/会签流程节点配置脚本 v1.5.0
-- 版本: v1.5.0
-- 说明: 为 3 种审批模式插入对应的流程节点配置
-- =====================================================

-- 1. 或签流程 (leave_or_sign) 节点配置
INSERT IGNORE INTO `wf_process_node_groups` 
(`process_definition_key`, `node_id`, `node_name`, `group_id`, `group_type`, `condition_expression`, `tenant_id`, `create_user_id`, `create_time`) VALUES
('leave_or_sign', 'dept_manager_approval', '部门经理审批(或签)', 1, 'APPROVER', NULL, 1, '1', NOW()),
('leave_or_sign', 'director_approval', '总监审批(或签)', 2, 'APPROVER', NULL, 1, '1', NOW());

-- 2. 会签流程 (leave_counter_sign) 节点配置
INSERT IGNORE INTO `wf_process_node_groups` 
(`process_definition_key`, `node_id`, `node_name`, `group_id`, `group_type`, `condition_expression`, `tenant_id`, `create_user_id`, `create_time`) VALUES
('leave_counter_sign', 'dept_manager_approval', '部门经理审批(会签)', 1, 'APPROVER', NULL, 1, '1', NOW()),
('leave_counter_sign', 'director_approval', '总监审批(会签)', 2, 'APPROVER', NULL, 1, '1', NOW());

-- 3. 混合流程 (leave_mixed) 节点配置
INSERT IGNORE INTO `wf_process_node_groups` 
(`process_definition_key`, `node_id`, `node_name`, `group_id`, `group_type`, `condition_expression`, `tenant_id`, `create_user_id`, `create_time`) VALUES
('leave_mixed', 'dept_manager_approval', '部门经理审批(或签)', 1, 'APPROVER', NULL, 1, '1', NOW()),
('leave_mixed', 'director_approval', '总监审批(会签)', 2, 'APPROVER', NULL, 1, '1', NOW());

-- 验证数据
SELECT process_definition_key, node_name, group_id 
FROM wf_process_node_groups 
WHERE delete_flag = 0 
ORDER BY process_definition_key, node_id;
