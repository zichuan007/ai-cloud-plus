-- =====================================================
-- AI Cloud Plus - 审批组人员分配脚本 v1.2.0
-- 版本: v1.2.0
-- 说明: 根据用户角色和部门，将人员分配到对应的审批组
-- =====================================================

-- =====================================================
-- 1. 创建/扩展审批组定义
-- =====================================================
INSERT IGNORE INTO `wf_approval_groups` (`id`, `group_code`, `group_name`, `group_type`, `assignment_strategy`, `max_assignees`, `min_assignees`, `status`, `description`, `tenant_id`, `create_user_id`, `create_time`) VALUES
(1, 'DEPT_MANAGER_GROUP', '部门经理审批组', 'STATIC', 'ROUND_ROBIN', 3, 1, 1, '负责部门级别的请假审批，成员包含各部门经理', 1, '1', NOW()),
(2, 'DIRECTOR_GROUP', '总监审批组', 'STATIC', 'PRIORITY', 1, 1, 1, '负责最终的请假审批，由总监或系统管理员审批', 1, '1', NOW()),
(3, 'FINANCE_GROUP', '财务审批组', 'STATIC', 'PRIORITY', 1, 1, 1, '负责财务相关的审批，如报销、预算等', 1, '1', NOW()),
(4, 'TECH_EXPERT_GROUP', '技术专家组', 'STATIC', 'ROUND_ROBIN', 2, 1, 1, '负责技术方案评审、架构审批', 1, '1', NOW()),
(5, 'HR_GROUP', '人事审批组', 'STATIC', 'ROUND_ROBIN', 1, 1, 1, '负责入职、离职、考勤等人事审批', 1, '1', NOW());

-- =====================================================
-- 2. 清空现有成员数据 (重新分配)
-- =====================================================
DELETE FROM `wf_group_members`;

-- =====================================================
-- 3. 批量分配成员
-- =====================================================

-- 3.1 部门经理审批组 (Group 1): 所有角色包含 '3' (部门经理) 的用户
INSERT INTO `wf_group_members` (`group_id`, `member_type`, `member_id`, `member_name`, `priority`, `status`, `tenant_id`, `create_user_id`, `create_time`)
SELECT 1, 'USER', u.id, u.nickname, 10, 1, 1, '1', NOW()
FROM rbac_system.sys_user u
JOIN rbac_system.sys_user_role ur ON u.id = ur.user_id
WHERE ur.role_id = 3 AND u.status = 1 AND u.delete_flag = 0;

-- 3.2 总监审批组 (Group 2): 系统管理员 (role_id=2) 和 超级管理员 (role_id=1)
INSERT INTO `wf_group_members` (`group_id`, `member_type`, `member_id`, `member_name`, `priority`, `status`, `tenant_id`, `create_user_id`, `create_time`)
SELECT 2, 'USER', u.id, u.nickname, 20, 1, 1, '1', NOW()
FROM rbac_system.sys_user u
JOIN rbac_system.sys_user_role ur ON u.id = ur.user_id
WHERE ur.role_id IN (1, 2) AND u.status = 1 AND u.delete_flag = 0;

-- 3.3 财务审批组 (Group 3): 财务部 (dept_id=16) 的所有人
INSERT INTO `wf_group_members` (`group_id`, `member_type`, `member_id`, `member_name`, `priority`, `status`, `tenant_id`, `create_user_id`, `create_time`)
SELECT 3, 'USER', u.id, u.nickname, 10, 1, 1, '1', NOW()
FROM rbac_system.sys_user u
WHERE u.department_id = 16 AND u.status = 1 AND u.delete_flag = 0;

-- 3.4 技术专家组 (Group 4): 角色包含 '5' (流程审批人) 的用户
INSERT INTO `wf_group_members` (`group_id`, `member_type`, `member_id`, `member_name`, `priority`, `status`, `tenant_id`, `create_user_id`, `create_time`)
SELECT 4, 'USER', u.id, u.nickname, 10, 1, 1, '1', NOW()
FROM rbac_system.sys_user u
JOIN rbac_system.sys_user_role ur ON u.id = ur.user_id
WHERE ur.role_id = 5 AND u.status = 1 AND u.delete_flag = 0;

-- 3.5 人事审批组 (Group 5): 人力资源部 (dept_id=15) 的所有人
INSERT INTO `wf_group_members` (`group_id`, `member_type`, `member_id`, `member_name`, `priority`, `status`, `tenant_id`, `create_user_id`, `create_time`)
SELECT 5, 'USER', u.id, u.nickname, 10, 1, 1, '1', NOW()
FROM rbac_system.sys_user u
WHERE u.department_id = 15 AND u.status = 1 AND u.delete_flag = 0;

-- =====================================================
-- 验证数据
-- =====================================================
SELECT 
    g.group_name,
    COUNT(m.id) AS member_count,
    GROUP_CONCAT(m.member_name ORDER BY m.priority DESC) AS members
FROM wf_approval_groups g
LEFT JOIN wf_group_members m ON g.id = m.group_id AND m.delete_flag = 0
WHERE g.delete_flag = 0
GROUP BY g.id, g.group_name
ORDER BY g.id;
