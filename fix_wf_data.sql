-- Fix Workflow Data with Correct UTF-8 Encoding
-- Truncate existing data
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE wf_node_assignee_config;
TRUNCATE TABLE wf_group_member;
TRUNCATE TABLE wf_approval_group;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Insert Groups (Hardcoded Chinese names)
INSERT INTO wf_approval_group (id, group_code, group_name, description, status, tenant_id) VALUES
(1, 'universal_level1_group', '通用一级审批组', '通用动态审批流程 V3 - 一级审批', 1, 1),
(2, 'universal_level2_group', '通用二级审批组', '通用动态审批流程 V3 - 二级审批', 1, 1),
(3, 'universal_level3_group', '通用三级审批组', '通用动态审批流程 V3 - 三级审批', 1, 1),
(4, 'test_or_dept_group', '或签测试-部门经理组', '或签会签测试 - 部门经理审批 (或签)', 1, 1),
(5, 'test_or_director_group', '会签测试-总监组', '或签会签测试 - 总监审批 (会签)', 1, 1),
(6, 'test_user_role_group', '人员角色测试-审批组', '指定人员角色测试 - 节点审批', 1, 1),
(7, 'test_mixed_dept_group', '混合测试-部门主管组', '部门主管混合测试 - 部门主管审批', 1, 1),
(8, 'test_mixed_finance_group', '混合测试-财务组', '部门主管混合测试 - 财务审批', 1, 1),
(9, 'test_mixed_final_group', '混合测试-最终确认组', '部门主管混合测试 - 最终确认', 1, 1);

-- 2. Insert Members (Hardcoded Chinese names to avoid rbac sys_user encoding issues)
-- Group 1
INSERT INTO wf_group_member (group_id, member_id, member_name, member_type, priority, status, tenant_id) VALUES
(1, 1, '管理员', 'USER', 10, 1, 1),
(1, 2, '张三', 'USER', 10, 1, 1),
(1, 3, '李四', 'USER', 10, 1, 1);

-- Group 2
INSERT INTO wf_group_member (group_id, member_id, member_name, member_type, priority, status, tenant_id) VALUES
(2, 1, '管理员', 'USER', 10, 1, 1),
(2, 2, '张三', 'USER', 10, 1, 1),
(2, 3, '李四', 'USER', 10, 1, 1);

-- Group 3
INSERT INTO wf_group_member (group_id, member_id, member_name, member_type, priority, status, tenant_id) VALUES
(3, 1, '管理员', 'USER', 10, 1, 1),
(3, 2, '张三', 'USER', 10, 1, 1),
(3, 3, '李四', 'USER', 10, 1, 1);

-- Group 4
INSERT INTO wf_group_member (group_id, member_id, member_name, member_type, priority, status, tenant_id) VALUES
(4, 1, '管理员', 'USER', 10, 1, 1),
(4, 2, '张三', 'USER', 10, 1, 1),
(4, 3, '李四', 'USER', 10, 1, 1);

-- Group 5
INSERT INTO wf_group_member (group_id, member_id, member_name, member_type, priority, status, tenant_id) VALUES
(5, 1, '管理员', 'USER', 10, 1, 1),
(5, 2, '张三', 'USER', 10, 1, 1),
(5, 3, '李四', 'USER', 10, 1, 1);

-- Group 6
INSERT INTO wf_group_member (group_id, member_id, member_name, member_type, priority, status, tenant_id) VALUES
(6, 1, '管理员', 'USER', 10, 1, 1),
(6, 2, '张三', 'USER', 10, 1, 1),
(6, 3, '李四', 'USER', 10, 1, 1);

-- Group 7
INSERT INTO wf_group_member (group_id, member_id, member_name, member_type, priority, status, tenant_id) VALUES
(7, 1, '管理员', 'USER', 10, 1, 1),
(7, 2, '张三', 'USER', 10, 1, 1),
(7, 3, '李四', 'USER', 10, 1, 1);

-- Group 8
INSERT INTO wf_group_member (group_id, member_id, member_name, member_type, priority, status, tenant_id) VALUES
(8, 1, '管理员', 'USER', 10, 1, 1),
(8, 2, '张三', 'USER', 10, 1, 1),
(8, 3, '李四', 'USER', 10, 1, 1);

-- Group 9
INSERT INTO wf_group_member (group_id, member_id, member_name, member_type, priority, status, tenant_id) VALUES
(9, 1, '管理员', 'USER', 10, 1, 1),
(9, 2, '张三', 'USER', 10, 1, 1),
(9, 3, '李四', 'USER', 10, 1, 1);

-- 3. Insert Node Configs
INSERT INTO wf_node_assignee_config 
(id, process_def_key, node_id, node_name, assignee_type, assignee_config, sign_type, empty_handler, allow_transfer, allow_add_sign, tenant_id) 
VALUES
(1, 'universal_approval_v3', 'level1_approval', '一级审批', 'GROUP', '{"groupId": 1}', 'OR_SIGN', 'TO_ADMIN', 1, 1, 1),
(2, 'universal_approval_v3', 'level2_approval', '二级审批', 'GROUP', '{"groupId": 2}', 'COUNTER_SIGN', 'TO_ADMIN', 1, 1, 1),
(3, 'universal_approval_v3', 'level3_approval', '三级审批', 'GROUP', '{"groupId": 3}', 'OR_SIGN', 'TO_ADMIN', 1, 1, 1),
(4, 'test_or_counter_sign', 'dept_manager_or_sign', '部门经理审批 (或签)', 'GROUP', '{"groupId": 4}', 'OR_SIGN', 'TO_ADMIN', 1, 1, 1),
(5, 'test_or_counter_sign', 'director_counter_sign', '总监审批 (会签)', 'GROUP', '{"groupId": 5}', 'COUNTER_SIGN', 'TO_ADMIN', 1, 1, 1),
(6, 'test_user_role', 'user_assignee', '指定人员审批', 'GROUP', '{"groupId": 6}', 'OR_SIGN', 'TO_ADMIN', 1, 1, 1),
(7, 'test_user_role', 'role_assignee', '角色审批', 'GROUP', '{"groupId": 6}', 'COUNTER_SIGN', 'TO_ADMIN', 1, 1, 1),
(8, 'test_dept_leader_mixed', 'dept_leader_approval', '部门主管审批', 'GROUP', '{"groupId": 7}', 'OR_SIGN', 'TO_ADMIN', 1, 1, 1),
(9, 'test_dept_leader_mixed', 'finance_approval', '财务审批', 'GROUP', '{"groupId": 8}', 'COUNTER_SIGN', 'TO_ADMIN', 1, 1, 1),
(10, 'test_dept_leader_mixed', 'final_confirm', '最终确认', 'GROUP', '{"groupId": 9}', 'OR_SIGN', 'TO_ADMIN', 1, 1, 1);
