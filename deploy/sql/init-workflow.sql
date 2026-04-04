-- 工作流数据库表结构
CREATE DATABASE IF NOT EXISTS ai_cloud_workflow CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ai_cloud_workflow;

-- 审批组表
CREATE TABLE `wf_approval_groups` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `group_code` varchar(50) NOT NULL COMMENT '审批组编码',
  `group_name` varchar(100) NOT NULL COMMENT '审批组名称',
  `group_type` varchar(20) DEFAULT 'STATIC' COMMENT '审批组类型：STATIC-静态组,DYNAMIC-动态组',
  `condition_expression` text COMMENT '条件表达式',
  `assignment_strategy` varchar(20) DEFAULT 'ROUND_ROBIN' COMMENT '任务分配策略：ROUND_ROBIN-轮询,LOAD_BALANCE-负载均衡,PRIORITY-优先级,ALL-全部分配',
  `max_assignees` int DEFAULT 1 COMMENT '最大审批人数',
  `min_assignees` int DEFAULT 1 COMMENT '最小审批人数',
  `status` tinyint DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  `deleted` tinyint DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_code` (`group_code`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审批组表';

-- 流程审批记录表
CREATE TABLE `wf_process_approval_records` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `process_instance_id` varchar(100) NOT NULL COMMENT '流程实例ID',
  `process_definition_key` varchar(100) NOT NULL COMMENT '流程定义Key',
  `process_definition_name` varchar(200) DEFAULT NULL COMMENT '流程定义名称',
  `execution_id` varchar(100) DEFAULT NULL COMMENT '执行实例ID',
  `task_id` varchar(100) DEFAULT NULL COMMENT '任务ID',
  `node_id` varchar(100) DEFAULT NULL COMMENT '节点ID',
  `node_name` varchar(200) DEFAULT NULL COMMENT '节点名称',
  `initiator_id` bigint NOT NULL COMMENT '发起人ID',
  `initiator_name` varchar(100) NOT NULL COMMENT '发起人名称',
  `approver_id` bigint NOT NULL COMMENT '审批人ID',
  `approver_name` varchar(100) NOT NULL COMMENT '审批人名称',
  `approval_action` varchar(20) NOT NULL COMMENT '审批操作：APPROVE-同意,REJECT-拒绝,REDIRECT-转办,DELEGATE-委派',
  `approval_comment` text COMMENT '审批意见',
  `attachment_urls` text COMMENT '附件URL列表（JSON数组）',
  `approval_time` datetime NOT NULL COMMENT '审批时间',
  `duration_seconds` int DEFAULT NULL COMMENT '审批耗时（秒）',
  `previous_task_status` varchar(20) DEFAULT NULL COMMENT '前置任务状态',
  `current_task_status` varchar(20) DEFAULT NULL COMMENT '当前任务状态',
  `business_data_snapshot` text COMMENT '业务数据快照（JSON）',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  `deleted` tinyint DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_process_instance_id` (`process_instance_id`),
  KEY `idx_process_definition_key` (`process_definition_key`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_node_id` (`node_id`),
  KEY `idx_approver_id` (`approver_id`),
  KEY `idx_approval_action` (`approval_action`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='流程审批记录表';

-- 流程实例查询视图表
CREATE TABLE `wf_process_instances_view` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `process_instance_id` varchar(100) NOT NULL COMMENT '流程实例ID',
  `process_definition_key` varchar(100) NOT NULL COMMENT '流程定义Key',
  `process_definition_name` varchar(200) DEFAULT NULL COMMENT '流程定义名称',
  `initiator_id` bigint NOT NULL COMMENT '发起人ID',
  `initiator_name` varchar(100) NOT NULL COMMENT '发起人名称',
  `business_key` varchar(100) DEFAULT NULL COMMENT '业务Key',
  `business_data_summary` varchar(500) DEFAULT NULL COMMENT '业务数据摘要',
  `current_task_id` varchar(100) DEFAULT NULL COMMENT '当前任务ID',
  `current_task_name` varchar(200) DEFAULT NULL COMMENT '当前任务名称',
  `current_assignee_ids` text COMMENT '当前处理人ID（逗号分隔）',
  `current_assignee_names` text COMMENT '当前处理人名称（逗号分隔）',
  `status` varchar(20) DEFAULT 'RUNNING' COMMENT '流程实例状态：RUNNING-运行中,COMPLETED-已完成,SUSPENDED-已挂起,TERMINATED-已终止,CANCELED-已取消',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `duration_seconds` int DEFAULT NULL COMMENT '流程时长（秒）',
  `priority` varchar(10) DEFAULT 'MEDIUM' COMMENT '流程优先级：LOW, MEDIUM, HIGH, URGENT',
  `progress_percentage` decimal(5,2) DEFAULT 0.00 COMMENT '进度百分比',
  `variables_snapshot` text COMMENT '流程变量快照（JSON）',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  `deleted` tinyint DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_process_instance_id` (`process_instance_id`),
  KEY `idx_process_definition_key` (`process_definition_key`),
  KEY `idx_business_key` (`business_key`),
  KEY `idx_initiator_id` (`initiator_id`),
  KEY `idx_status` (`status`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='流程实例查询视图表';

-- 审批组成员关联表
CREATE TABLE `wf_group_members` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `group_id` bigint NOT NULL COMMENT '审批组ID',
  `member_id` bigint NOT NULL COMMENT '成员ID',
  `member_name` varchar(100) NOT NULL COMMENT '成员名称',
  `member_type` varchar(20) DEFAULT 'USER' COMMENT '成员类型：USER-用户,ROLE-角色',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `status` tinyint DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  `deleted` tinyint DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_group_id` (`group_id`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审批组成员关联表';

-- 流程节点组关联表
CREATE TABLE `wf_process_node_groups` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `process_definition_key` varchar(100) NOT NULL COMMENT '流程定义Key',
  `node_id` varchar(100) NOT NULL COMMENT '节点ID',
  `group_id` bigint NOT NULL COMMENT '审批组ID',
  `assignment_strategy` varchar(20) DEFAULT 'ROUND_ROBIN' COMMENT '分配策略：ROUND_ROBIN-轮询,LOAD_BALANCE-负载均衡,PRIORITY-优先级',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  `deleted` tinyint DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_process_definition_key` (`process_definition_key`),
  KEY `idx_node_id` (`node_id`),
  KEY `idx_group_id` (`group_id`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='流程节点组关联表';

-- 用户动态角色表
CREATE TABLE `wf_user_dynamic_roles` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_code` varchar(50) NOT NULL COMMENT '角色代码',
  `role_name` varchar(100) NOT NULL COMMENT '角色名称',
  `business_context` varchar(200) DEFAULT NULL COMMENT '业务上下文',
  `effective_start_time` datetime NOT NULL COMMENT '生效开始时间',
  `effective_end_time` datetime DEFAULT NULL COMMENT '生效结束时间',
  `status` tinyint DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  `deleted` tinyint DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_code` (`role_code`),
  KEY `idx_effective_start_time` (`effective_start_time`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户动态角色表';

-- 用户流程统计表
CREATE TABLE `wf_user_process_stats` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `process_key` varchar(100) NOT NULL COMMENT '流程Key',
  `total_processed` int DEFAULT 0 COMMENT '总处理数',
  `avg_processing_time` int DEFAULT 0 COMMENT '平均处理时间（秒）',
  `completed_count` int DEFAULT 0 COMMENT '完成数量',
  `rejected_count` int DEFAULT 0 COMMENT '拒绝数量',
  `pending_count` int DEFAULT 0 COMMENT '待处理数量',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  `deleted` tinyint DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_date_process` (`user_id`, `stat_date`, `process_key`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_process_key` (`process_key`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户流程统计表';

-- 权限集成配置表
CREATE TABLE `wf_permission_integration` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `integration_name` varchar(100) NOT NULL COMMENT '集成名称',
  `integration_type` varchar(50) NOT NULL COMMENT '集成类型：RBAC,LDAP,OIDC等',
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` text COMMENT '配置值',
  `status` tinyint DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  `deleted` tinyint DEFAULT '0' COMMENT '是否删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_integration_type` (`integration_type`),
  KEY `idx_config_key` (`config_key`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限集成配置表';