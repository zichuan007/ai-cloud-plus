-- =====================================================
-- AI Cloud Plus - Workflow 终极重构 DDL 脚本 v2.0.0 (完整版)
-- 版本: v2.0.0
-- 说明: 彻底重构审批人配置架构，采用策略驱动 + JSON 配置
--       包含项目规范要求的全部审计字段
-- =====================================================

USE `flowable`;

-- =====================================================
-- 1. 清理旧表 (彻底删除)
-- =====================================================
DROP TABLE IF EXISTS `wf_process_node_groups`;
DROP TABLE IF EXISTS `wf_approval_groups`;
DROP TABLE IF EXISTS `wf_group_members`;
DROP TABLE IF EXISTS `wf_permission_integration`;
DROP TABLE IF EXISTS `wf_user_dynamic_roles`;
DROP TABLE IF EXISTS `wf_user_process_stats`;

-- =====================================================
-- 2. 创建核心新表 (包含完整审计字段)
-- =====================================================

-- 2.1 节点审批人配置表 (核心替代 wf_process_node_groups)
CREATE TABLE `wf_node_assignee_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `process_def_key` varchar(64) NOT NULL COMMENT '流程定义Key',
  `node_id` varchar(64) NOT NULL COMMENT 'BPMN节点ID',
  `node_name` varchar(128) DEFAULT NULL COMMENT '节点名称',
  
  -- 核心策略字段
  `assignee_type` varchar(32) NOT NULL DEFAULT 'GROUP' COMMENT '审批人类型: GROUP/USER/ROLE/DEPT_LEADER/FORM_FIELD/STARTER自选',
  `assignee_config` json DEFAULT NULL COMMENT '策略配置JSON',
  `sign_type` varchar(16) NOT NULL DEFAULT 'OR_SIGN' COMMENT '审批方式: OR_SIGN(或签)/COUNTER_SIGN(会签)/SEQUENTIAL(依次)',
  
  -- 容灾与高级设置
  `empty_handler` varchar(32) DEFAULT 'TO_ADMIN' COMMENT '找不到人: TO_ADMIN/TO_INITIATOR/SKIP/REJECT',
  `allow_transfer` int(11) DEFAULT 1 COMMENT '允许转交: 0-否 1-是',
  `allow_add_sign` int(11) DEFAULT 1 COMMENT '允许加签: 0-否 1-是',
  `timeout_hours` int(11) DEFAULT NULL COMMENT '超时时间(小时)',
  `timeout_handler` varchar(32) DEFAULT NULL COMMENT '超时处理: NOTIFY/TRANSFER/ESCALATE',
  
  -- 项目规范强制审计字段
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
  `valid_status` int(11) DEFAULT 1 COMMENT '数据状态: 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) DEFAULT 1 COMMENT '乐观锁版本号',
  `tenant_id` bigint(20) DEFAULT 1 COMMENT '租户ID',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_process_node` (`process_def_key`, `node_id`, `delete_flag`),
  KEY `idx_process_key` (`process_def_key`),
  KEY `idx_node_id` (`node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='节点审批人配置表';

-- 2.2 审批组定义表 (完整版)
CREATE TABLE `wf_approval_group` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `group_code` varchar(64) NOT NULL COMMENT '组编码',
  `group_name` varchar(128) NOT NULL COMMENT '组名称',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `status` int(11) DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  
  -- 项目规范强制审计字段
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
  `valid_status` int(11) DEFAULT 1 COMMENT '数据状态: 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) DEFAULT 1 COMMENT '乐观锁版本号',
  `tenant_id` bigint(20) DEFAULT 1 COMMENT '租户ID',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`group_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批组定义表';

-- 2.3 审批组成员表 (完整版)
CREATE TABLE `wf_group_member` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `group_id` bigint(20) NOT NULL COMMENT '审批组ID',
  `member_type` varchar(32) DEFAULT 'USER' COMMENT '成员类型: USER/ROLE/DEPT',
  `member_id` bigint(20) NOT NULL COMMENT '成员ID',
  `member_name` varchar(128) DEFAULT NULL COMMENT '成员姓名',
  `priority` int(11) DEFAULT 10 COMMENT '优先级',
  `status` int(11) DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  
  -- 项目规范强制审计字段
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
  `valid_status` int(11) DEFAULT 1 COMMENT '数据状态: 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) DEFAULT 1 COMMENT '乐观锁版本号',
  `tenant_id` bigint(20) DEFAULT 1 COMMENT '租户ID',
  
  PRIMARY KEY (`id`),
  KEY `idx_group` (`group_id`),
  KEY `idx_member` (`member_type`, `member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批组成员表';

-- =====================================================
-- 3. 插入基础测试数据
-- =====================================================

-- 3.1 插入审批组
INSERT INTO `wf_approval_group` (`id`, `group_code`, `group_name`, `description`, `status`, `tenant_id`, `create_user_id`, `create_user_name`) VALUES
(1, 'DEPT_MANAGER_GROUP', '部门经理审批组', '负责部门级别的请假审批', 1, 1, '1', '系统管理员'),
(2, 'DIRECTOR_GROUP', '总监审批组', '负责最终的请假审批', 1, 1, '1', '系统管理员'),
(3, 'FINANCE_GROUP', '财务审批组', '负责财务相关的审批', 1, 1, '1', '系统管理员');

-- 3.2 插入审批组成员 (基于 RBAC 用户 ID)
INSERT INTO `wf_group_member` (`group_id`, `member_type`, `member_id`, `member_name`, `priority`, `status`, `tenant_id`, `create_user_id`) VALUES
(1, 'USER', 2, '张三', 10, 1, 1, '1'),
(1, 'USER', 3, '李四', 10, 1, 1, '1'),
(1, 'USER', 4, '王五', 10, 1, 1, '1'),
(2, 'USER', 1, '系统管理员', 10, 1, 1, '1'),
(3, 'USER', 33, '韩十七', 10, 1, 1, '1'),
(3, 'USER', 34, '张财务', 10, 1, 1, '1');

-- 3.3 插入节点配置示例 (leave_approval 流程)
INSERT INTO `wf_node_assignee_config` (`process_def_key`, `node_id`, `node_name`, `assignee_type`, `assignee_config`, `sign_type`, `empty_handler`, `tenant_id`, `create_user_id`, `create_user_name`) VALUES
('leave_approval', 'dept_manager_approval', '部门经理审批', 'GROUP', '{"groupId": 1}', 'OR_SIGN', 'TO_ADMIN', 1, '1', '系统管理员'),
('leave_approval', 'director_approval', '总监审批', 'GROUP', '{"groupId": 2}', 'OR_SIGN', 'TO_ADMIN', 1, '1', '系统管理员');

-- =====================================================
-- 4. 验证数据
-- =====================================================
SELECT '节点配置表' AS table_name, COUNT(*) AS count FROM wf_node_assignee_config WHERE delete_flag = 0
UNION ALL
SELECT '审批组', COUNT(*) FROM wf_approval_group WHERE delete_flag = 0
UNION ALL
SELECT '组成员', COUNT(*) FROM wf_group_member WHERE delete_flag = 0;

SELECT 
    g.group_name,
    COUNT(m.id) AS member_count,
    GROUP_CONCAT(m.member_name ORDER BY m.priority DESC) AS members
FROM wf_approval_group g
LEFT JOIN wf_group_member m ON g.id = m.group_id AND m.status = 1 AND m.delete_flag = 0
WHERE g.delete_flag = 0
GROUP BY g.id, g.group_name
ORDER BY g.id;
