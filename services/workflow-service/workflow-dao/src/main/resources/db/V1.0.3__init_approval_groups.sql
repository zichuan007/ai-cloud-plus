-- =====================================================
-- AI Cloud Plus - 工作流审批组初始化脚本
-- 版本: v1.0.0
-- 说明: 插入审批组、成员及流程节点关联数据
-- 基于 RBAC 系统中的用户数据
-- =====================================================

-- =====================================================
-- 1. 审批组数据 (wf_approval_groups)
-- =====================================================

-- 审批组1: 部门经理审批组
-- 包含 RBAC 系统中的部门经理角色用户：张三、李四、王五
INSERT INTO `wf_approval_groups` 
(`group_code`, `group_name`, `group_type`, `assignment_strategy`, `max_assignees`, `min_assignees`, `status`, `description`, `tenant_id`, `create_user_id`, `create_time`, `update_user_id`, `update_time`, `delete_flag`, `valid_status`) 
VALUES 
('DEPT_MANAGER_GROUP', '部门经理审批组', 'STATIC', 'ROUND_ROBIN', 3, 1, 1, '负责部门级别的请假审批，成员包含各部门经理', 1, '1', NOW(), '1', NOW(), 0, 1);

-- 审批组2: 总监审批组
-- 包含 RBAC 系统中的管理员：系统管理员（代表总监角色）
INSERT INTO `wf_approval_groups` 
(`group_code`, `group_name`, `group_type`, `assignment_strategy`, `max_assignees`, `min_assignees`, `status`, `description`, `tenant_id`, `create_user_id`, `create_time`, `update_user_id`, `update_time`, `delete_flag`, `valid_status`) 
VALUES 
('DIRECTOR_GROUP', '总监审批组', 'STATIC', 'PRIORITY', 1, 1, 1, '负责最终的请假审批，由总监或系统管理员审批', 1, '1', NOW(), '1', NOW(), 0, 1);

-- =====================================================
-- 2. 审批组成员数据 (wf_group_members)
-- =====================================================

-- 部门经理审批组成员
-- 成员1: 张三 (ID=2, 技术研发部负责人)
INSERT INTO `wf_group_members` 
(`group_id`, `member_type`, `member_id`, `member_name`, `priority`, `status`, `tenant_id`, `create_user_id`, `create_time`, `update_user_id`, `update_time`, `delete_flag`, `valid_status`) 
VALUES 
(1, 'USER', 2, '张三', 10, 1, 1, '1', NOW(), '1', NOW(), 0, 1);

-- 成员2: 李四 (ID=3, 产品运营部负责人)
INSERT INTO `wf_group_members` 
(`group_id`, `member_type`, `member_id`, `member_name`, `priority`, `status`, `tenant_id`, `create_user_id`, `create_time`, `update_user_id`, `update_time`, `delete_flag`, `valid_status`) 
VALUES 
(1, 'USER', 3, '李四', 10, 1, 1, '1', NOW(), '1', NOW(), 0, 1);

-- 成员3: 王五 (ID=4, 市场营销部负责人)
INSERT INTO `wf_group_members` 
(`group_id`, `member_type`, `member_id`, `member_name`, `priority`, `status`, `tenant_id`, `create_user_id`, `create_time`, `update_user_id`, `update_time`, `delete_flag`, `valid_status`) 
VALUES 
(1, 'USER', 4, '王五', 10, 1, 1, '1', NOW(), '1', NOW(), 0, 1);

-- 总监审批组成员
-- 成员1: 系统管理员 (ID=1, 代表总监角色)
INSERT INTO `wf_group_members` 
(`group_id`, `member_type`, `member_id`, `member_name`, `priority`, `status`, `tenant_id`, `create_user_id`, `create_time`, `update_user_id`, `update_time`, `delete_flag`, `valid_status`) 
VALUES 
(2, 'USER', 1, '系统管理员', 10, 1, 1, '1', NOW(), '1', NOW(), 0, 1);

-- =====================================================
-- 3. 流程节点与审批组关联数据 (wf_process_node_groups)
-- =====================================================

-- 请假审批流程 - 部门经理审批节点 → 部门经理审批组 (ID=1)
INSERT INTO `wf_process_node_groups` 
(`process_definition_key`, `node_id`, `node_name`, `group_id`, `group_type`, `condition_expression`, `tenant_id`, `create_user_id`, `create_time`, `update_user_id`, `update_time`, `delete_flag`, `valid_status`) 
VALUES 
('leave_approval', 'dept_manager_approval', '部门经理审批', 1, 'APPROVER', NULL, 1, '1', NOW(), '1', NOW(), 0, 1);

-- 请假审批流程 - 总监审批节点 → 总监审批组 (ID=2)
INSERT INTO `wf_process_node_groups` 
(`process_definition_key`, `node_id`, `node_name`, `group_id`, `group_type`, `condition_expression`, `tenant_id`, `create_user_id`, `create_time`, `update_user_id`, `update_time`, `delete_flag`, `valid_status`) 
VALUES 
('leave_approval', 'director_approval', '总监审批', 2, 'APPROVER', NULL, 1, '1', NOW(), '1', NOW(), 0, 1);

-- =====================================================
-- 验证数据
-- =====================================================
SELECT '审批组数据' AS table_name, COUNT(*) AS count FROM wf_approval_groups WHERE delete_flag = 0
UNION ALL
SELECT '审批组成员', COUNT(*) FROM wf_group_members WHERE delete_flag = 0
UNION ALL
SELECT '节点审批组关联', COUNT(*) FROM wf_process_node_groups WHERE delete_flag = 0;

-- 查看审批组详情
SELECT 
    g.id AS group_id,
    g.group_code,
    g.group_name,
    g.assignment_strategy,
    m.member_id AS user_id,
    m.member_name,
    m.priority
FROM wf_approval_groups g
LEFT JOIN wf_group_members m ON g.id = m.group_id AND m.delete_flag = 0 AND m.status = 1
WHERE g.delete_flag = 0 AND g.status = 1
ORDER BY g.id, m.priority DESC;

-- 查看流程节点关联
SELECT 
    p.process_definition_key,
    p.node_id,
    p.node_name,
    g.group_name,
    g.group_code
FROM wf_process_node_groups p
LEFT JOIN wf_approval_groups g ON p.group_id = g.id
WHERE p.delete_flag = 0
ORDER BY p.process_definition_key, p.node_id;
