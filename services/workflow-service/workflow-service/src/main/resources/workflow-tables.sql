-- =============================================
-- 工作流服务数据库表结构
-- 创建时间: 2026-04-03
-- 说明: Flowable源表之外的业务相关表
-- 审计字段规范: create_user_id, create_user_no, create_user_name, create_time,
--              update_user_id, update_user_no, update_user_name, update_time,
--              delete_flag, valid_status, trace_id, remark, data_version
-- =============================================

SET FOREIGN_KEY_CHECKS = 0;

-- =============================================
-- 1. 审批记录表
-- 存储流程中每个节点的审批操作记录
-- =============================================
DROP TABLE IF EXISTS `wf_process_approval_records`;
CREATE TABLE `wf_process_approval_records` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `process_instance_id` VARCHAR(64) NOT NULL COMMENT '流程实例ID',
  `process_definition_key` VARCHAR(64) COMMENT '流程定义KEY',
  `process_definition_name` VARCHAR(128) COMMENT '流程定义名称',
  `execution_id` VARCHAR(64) COMMENT '执行ID',
  `task_id` VARCHAR(64) COMMENT '任务ID',
  `node_id` VARCHAR(64) COMMENT '节点ID',
  `node_name` VARCHAR(128) COMMENT '节点名称',
  `initiator_id` BIGINT COMMENT '发起人ID',
  `initiator_name` VARCHAR(64) COMMENT '发起人名称',
  `approver_id` BIGINT COMMENT '审批人ID',
  `approver_name` VARCHAR(64) COMMENT '审批人名称',
  `approval_action` VARCHAR(32) COMMENT '审批操作类型：APPROVE-同意, REJECT-拒绝, REDIRECT-转办, DELEGATE-委派',
  `approval_comment` TEXT COMMENT '审批意见',
  `attachment_urls` VARCHAR(512) COMMENT '附件URL列表，逗号分隔',
  `approval_time` DATETIME COMMENT '审批时间',
  `duration_seconds` INT COMMENT '审批耗时（秒）',
  `previous_task_status` VARCHAR(32) COMMENT '前置任务状态',
  `current_task_status` VARCHAR(32) COMMENT '当前任务状态：CREATED-已创建, ASSIGNED-已分配, PENDING-待处理, COMPLETED-已完成, REJECTED-已拒绝, CANCELLED-已取消',
  `business_data_snapshot` TEXT COMMENT '业务数据快照（JSON格式）',
  `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
  `trace_id` VARCHAR(255) COMMENT '调用链追踪ID，用于全链路追踪',
  `create_user_id` VARCHAR(64) COMMENT '创建用户ID',
  `create_user_no` VARCHAR(64) COMMENT '创建用户工号',
  `create_user_name` VARCHAR(64) COMMENT '创建用户姓名',
  `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` VARCHAR(64) COMMENT '更新用户ID',
  `update_user_no` VARCHAR(64) COMMENT '更新用户工号',
  `update_user_name` VARCHAR(64) COMMENT '更新用户姓名',
  `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `valid_status` INT DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
  `remark` VARCHAR(255) COMMENT '备注',
  `data_version` INT DEFAULT 0 COMMENT '数据版本号（乐观锁）',
  INDEX `idx_trace_id` (`trace_id`),
  INDEX `idx_process_instance_id` (`process_instance_id`),
  INDEX `idx_approver_id` (`approver_id`),
  INDEX `idx_tenant_id` (`tenant_id`),
  INDEX `idx_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程审批记录表';

-- =============================================
-- 2. 审批组表
-- 管理审批流程中的审批组
-- 支持静态审批组（固定成员）和动态审批组（基于条件动态确定成员）
-- =============================================
DROP TABLE IF EXISTS `wf_approval_groups`;
CREATE TABLE `wf_approval_groups` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `group_code` VARCHAR(64) NOT NULL COMMENT '审批组编码（唯一）',
  `group_name` VARCHAR(128) NOT NULL COMMENT '审批组名称',
  `group_type` VARCHAR(32) COMMENT '审批组类型：STATIC-静态组（固定成员）, DYNAMIC-动态组（基于条件动态确定成员）',
  `condition_expression` TEXT COMMENT '条件表达式，用于动态组确定成员',
  `assignment_strategy` VARCHAR(32) COMMENT '任务分配策略：ROUND_ROBIN-轮询, LOAD_BALANCE-负载均衡, PRIORITY-优先级, ALL-全部分配',
  `max_assignees` INT COMMENT '最大分配人数',
  `min_assignees` INT COMMENT '最小分配人数',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
  `description` VARCHAR(512) COMMENT '描述',
  `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
  `trace_id` VARCHAR(255) COMMENT '调用链追踪ID，用于全链路追踪',
  `create_user_id` VARCHAR(64) COMMENT '创建用户ID',
  `create_user_no` VARCHAR(64) COMMENT '创建用户工号',
  `create_user_name` VARCHAR(64) COMMENT '创建用户姓名',
  `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` VARCHAR(64) COMMENT '更新用户ID',
  `update_user_no` VARCHAR(64) COMMENT '更新用户工号',
  `update_user_name` VARCHAR(64) COMMENT '更新用户姓名',
  `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `valid_status` INT DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
  `remark` VARCHAR(255) COMMENT '备注',
  `data_version` INT DEFAULT 0 COMMENT '数据版本号（乐观锁）',
  UNIQUE KEY `uk_group_code_tenant` (`group_code`, `tenant_id`),
  INDEX `idx_trace_id` (`trace_id`),
  INDEX `idx_group_code` (`group_code`),
  INDEX `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批组表';

-- =============================================
-- 3. 审批组成员表
-- 存储审批组的成员信息
-- 成员可以是用户、角色、部门、职位等类型
-- =============================================
DROP TABLE IF EXISTS `wf_group_members`;
CREATE TABLE `wf_group_members` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `group_id` BIGINT NOT NULL COMMENT '审批组ID',
  `member_type` VARCHAR(32) COMMENT '成员类型：USER-用户, ROLE-角色, DEPT-部门, POSITION-职位',
  `member_id` BIGINT NOT NULL COMMENT '成员ID',
  `member_name` VARCHAR(128) COMMENT '成员名称',
  `priority` INT DEFAULT 0 COMMENT '优先级（数值越大越优先）',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
  `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
  `trace_id` VARCHAR(255) COMMENT '调用链追踪ID，用于全链路追踪',
  `create_user_id` VARCHAR(64) COMMENT '创建用户ID',
  `create_user_no` VARCHAR(64) COMMENT '创建用户工号',
  `create_user_name` VARCHAR(64) COMMENT '创建用户姓名',
  `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` VARCHAR(64) COMMENT '更新用户ID',
  `update_user_no` VARCHAR(64) COMMENT '更新用户工号',
  `update_user_name` VARCHAR(64) COMMENT '更新用户姓名',
  `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `valid_status` INT DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
  `remark` VARCHAR(255) COMMENT '备注',
  `data_version` INT DEFAULT 0 COMMENT '数据版本号（乐观锁）',
  INDEX `idx_trace_id` (`trace_id`),
  INDEX `idx_group_id` (`group_id`),
  INDEX `idx_member_id` (`member_id`),
  INDEX `idx_member_type` (`member_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批组成员表';

-- =============================================
-- 4. 流程节点审批组关联表
-- 建立流程节点与审批组的对应关系
-- =============================================
DROP TABLE IF EXISTS `wf_process_node_groups`;
CREATE TABLE `wf_process_node_groups` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `process_definition_key` VARCHAR(64) NOT NULL COMMENT '流程定义KEY',
  `node_id` VARCHAR(64) NOT NULL COMMENT '节点ID',
  `node_name` VARCHAR(128) COMMENT '节点名称',
  `group_id` BIGINT NOT NULL COMMENT '审批组ID',
  `group_type` VARCHAR(32) COMMENT 'APPROVER-审批人, CC-抄送',
  `condition_expression` TEXT COMMENT '条件表达式',
  `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
  `trace_id` VARCHAR(255) COMMENT '调用链追踪ID，用于全链路追踪',
  `create_user_id` VARCHAR(64) COMMENT '创建用户ID',
  `create_user_no` VARCHAR(64) COMMENT '创建用户工号',
  `create_user_name` VARCHAR(64) COMMENT '创建用户姓名',
  `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` VARCHAR(64) COMMENT '更新用户ID',
  `update_user_no` VARCHAR(64) COMMENT '更新用户工号',
  `update_user_name` VARCHAR(64) COMMENT '更新用户姓名',
  `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `valid_status` INT DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
  `remark` VARCHAR(255) COMMENT '备注',
  `data_version` INT DEFAULT 0 COMMENT '数据版本号（乐观锁）',
  UNIQUE KEY `uk_process_node` (`process_definition_key`, `node_id`),
  INDEX `idx_trace_id` (`trace_id`),
  INDEX `idx_process_node` (`process_definition_key`, `node_id`),
  INDEX `idx_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程节点审批组关联表';

-- =============================================
-- 5. 权限集成表
-- 用于与HR系统等其他系统的权限同步
-- =============================================
DROP TABLE IF EXISTS `wf_permission_integration`;
CREATE TABLE `wf_permission_integration` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `source_system` VARCHAR(64) NOT NULL COMMENT '来源系统，如HR_SYSTEM',
  `entity_type` VARCHAR(32) NOT NULL COMMENT 'USER-用户, ROLE-角色, DEPT-部门',
  `entity_id` VARCHAR(64) NOT NULL COMMENT '源系统实体ID',
  `target_type` VARCHAR(32) COMMENT '映射目标类型',
  `target_id` BIGINT COMMENT '映射目标ID',
  `sync_status` VARCHAR(32) DEFAULT 'ACTIVE' COMMENT '同步状态：ACTIVE-有效, INACTIVE-无效',
  `sync_time` DATETIME COMMENT '最后同步时间',
  `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
  `trace_id` VARCHAR(255) COMMENT '调用链追踪ID，用于全链路追踪',
  `create_user_id` VARCHAR(64) COMMENT '创建用户ID',
  `create_user_no` VARCHAR(64) COMMENT '创建用户工号',
  `create_user_name` VARCHAR(64) COMMENT '创建用户姓名',
  `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` VARCHAR(64) COMMENT '更新用户ID',
  `update_user_no` VARCHAR(64) COMMENT '更新用户工号',
  `update_user_name` VARCHAR(64) COMMENT '更新用户姓名',
  `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `valid_status` INT DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
  `remark` VARCHAR(255) COMMENT '备注',
  `data_version` INT DEFAULT 0 COMMENT '数据版本号（乐观锁）',
  INDEX `idx_trace_id` (`trace_id`),
  INDEX `idx_source_entity` (`source_system`, `entity_type`, `entity_id`),
  INDEX `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限集成表';

-- =============================================
-- 6. 用户动态角色表
-- 存储用户动态分配的角色，用于流程审批
-- =============================================
DROP TABLE IF EXISTS `wf_user_dynamic_roles`;
CREATE TABLE `wf_user_dynamic_roles` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_code` VARCHAR(64) NOT NULL COMMENT '角色编码',
  `role_name` VARCHAR(128) COMMENT '角色名称',
  `valid_from` DATETIME COMMENT '生效开始时间',
  `valid_to` DATETIME COMMENT '生效结束时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
  `tenant_id` BIGINT DEFAULT 1 COMMENT '租户ID',
  `trace_id` VARCHAR(255) COMMENT '调用链追踪ID，用于全链路追踪',
  `create_user_id` VARCHAR(64) COMMENT '创建用户ID',
  `create_user_no` VARCHAR(64) COMMENT '创建用户工号',
  `create_user_name` VARCHAR(64) COMMENT '创建用户姓名',
  `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` VARCHAR(64) COMMENT '更新用户ID',
  `update_user_no` VARCHAR(64) COMMENT '更新用户工号',
  `update_user_name` VARCHAR(64) COMMENT '更新用户姓名',
  `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `valid_status` INT DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
  `remark` VARCHAR(255) COMMENT '备注',
  `data_version` INT DEFAULT 0 COMMENT '数据版本号（乐观锁）',
  INDEX `idx_trace_id` (`trace_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_role_code` (`role_code`),
  INDEX `idx_valid_period` (`valid_from`, `valid_to`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户动态角色表';

SET FOREIGN_KEY_CHECKS = 1;