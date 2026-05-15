-- ============================================================
-- V3.0 Workflow 业务表初始化脚本
-- 包含 9 张 wf_* 业务表（Flowable 原生 act_* 表由引擎自动管理）
-- 执行环境: MySQL 5.7+ / 8.0+
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- -----------------------------------------------------------
-- 1. wf_process_instance  流程实例业务视图
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wf_process_instance`;
CREATE TABLE `wf_process_instance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_instance_id` varchar(64) NOT NULL COMMENT 'Flowable 流程实例 ID',
  `process_def_key` varchar(100) NOT NULL COMMENT '流程定义 Key',
  `business_key` varchar(200) DEFAULT NULL COMMENT '业务主键 (关联业务表)',
  `business_data_summary` varchar(500) DEFAULT NULL COMMENT '业务数据摘要 (用于列表展示)',
  `status` varchar(20) NOT NULL DEFAULT 'RUNNING' COMMENT '状态: RUNNING/COMPLETED/TERMINATED',
  `current_node_key` varchar(100) DEFAULT NULL COMMENT '当前停留节点 Key',
  `current_assignee` varchar(500) DEFAULT NULL COMMENT '当前处理人 ID (逗号分隔)',
  `initiator_id` varchar(64) NOT NULL COMMENT '发起人 ID',
  `initiator_name` varchar(64) DEFAULT NULL COMMENT '发起人姓名',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `duration_seconds` int(11) DEFAULT NULL COMMENT '流程总耗时 (秒)',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_process_instance_id` (`process_instance_id`),
  INDEX `idx_initiator_id` (`initiator_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_process_def_key` (`process_def_key`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程实例业务视图';

-- -----------------------------------------------------------
-- 2. wf_task  任务业务视图
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wf_task`;
CREATE TABLE `wf_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `task_id` varchar(64) NOT NULL COMMENT 'Flowable 任务 ID',
  `process_instance_id` varchar(64) NOT NULL COMMENT '流程实例 ID',
  `process_def_key` varchar(100) DEFAULT NULL COMMENT '流程定义 Key',
  `node_def_key` varchar(100) DEFAULT NULL COMMENT '节点定义 Key',
  `node_name` varchar(200) DEFAULT NULL COMMENT '节点名称',
  `status` varchar(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/COMPLETED/CANCELED',
  `assignee_id` varchar(64) DEFAULT NULL COMMENT '办理人 ID',
  `assignee_name` varchar(64) DEFAULT NULL COMMENT '办理人姓名',
  `candidate_users` varchar(2000) DEFAULT NULL COMMENT '候选人 ID 列表 (逗号分隔)',
  `claim_time` datetime DEFAULT NULL COMMENT '签收时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  `duration_seconds` int(11) DEFAULT NULL COMMENT '处理耗时 (秒)',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_id` (`task_id`),
  INDEX `idx_process_instance_id` (`process_instance_id`),
  INDEX `idx_assignee_id` (`assignee_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务业务视图';

-- -----------------------------------------------------------
-- 3. wf_approval_record  审批操作流水
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wf_approval_record`;
CREATE TABLE `wf_approval_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_instance_id` varchar(64) NOT NULL COMMENT '流程实例 ID',
  `task_id` varchar(64) DEFAULT NULL COMMENT '任务 ID',
  `node_def_key` varchar(100) DEFAULT NULL COMMENT '节点定义 Key',
  `node_name` varchar(200) DEFAULT NULL COMMENT '节点名称',
  `operator_id` varchar(64) NOT NULL COMMENT '操作人 ID',
  `operator_name` varchar(64) DEFAULT NULL COMMENT '操作人姓名',
  `action` varchar(30) NOT NULL COMMENT '动作: APPROVE/REJECT/TRANSFER/DELEGATE/ADD_SIGN/RECALL/TERMINATE/RETRIEVE/CC/URGE/COSIGN',
  `comment` varchar(2000) DEFAULT NULL COMMENT '审批意见',
  `attachments` text COMMENT '附件列表 (URL 数组 JSON)',
  `flow_type` varchar(20) DEFAULT NULL COMMENT '流转分类: NORMAL/REJECT/RETURN/TRANSFER',
  `source_node_key` varchar(100) DEFAULT NULL COMMENT '来源节点 Key',
  `target_node_key` varchar(100) DEFAULT NULL COMMENT '目标节点 Key',
  `target_user_id` varchar(64) DEFAULT NULL COMMENT '转办/委派/加签目标人 ID',
  `target_user_name` varchar(64) DEFAULT NULL COMMENT '目标人姓名',
  `action_time` datetime DEFAULT NULL COMMENT '操作时间',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  INDEX `idx_process_instance_id` (`process_instance_id`),
  INDEX `idx_task_id` (`task_id`),
  INDEX `idx_operator_id` (`operator_id`),
  INDEX `idx_action` (`action`),
  INDEX `idx_action_time` (`action_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批操作流水';

-- -----------------------------------------------------------
-- 4. wf_node_config  节点策略配置
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wf_node_config`;
CREATE TABLE `wf_node_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_def_key` varchar(100) NOT NULL COMMENT '流程定义 Key',
  `node_def_key` varchar(100) NOT NULL COMMENT 'BPMN 节点定义 Key (UserTask ID)',
  `node_name` varchar(200) DEFAULT NULL COMMENT '节点名称',
  `assign_type` varchar(30) DEFAULT NULL COMMENT '分配类型: USER/ROLE/DEPT/POST/API',
  `assign_value` varchar(500) DEFAULT NULL COMMENT '分配值 (角色编码/部门ID/表达式)',
  `approve_mode` varchar(20) DEFAULT NULL COMMENT '审批模式: ANY(或签)/ALL(会签)/SEQUENTIAL(顺签)',
  `pass_threshold` int(11) DEFAULT NULL COMMENT '通过阈值',
  `reject_mode` varchar(20) DEFAULT NULL COMMENT '驳回模式: INITIATOR/PREVIOUS/CUSTOM/BPMN',
  `reject_target_node` varchar(100) DEFAULT NULL COMMENT '自定义驳回目标节点 Key',
  `timeout_hours` decimal(10,2) DEFAULT NULL COMMENT '超时时长 (小时)',
  `timeout_strategy` varchar(30) DEFAULT NULL COMMENT '超时策略: AUTO_APPROVE/AUTO_TRANSFER',
  `allow_transfer` int(11) NOT NULL DEFAULT 1 COMMENT '允许转办 (0-否 1-是)',
  `allow_add_sign` int(11) NOT NULL DEFAULT 0 COMMENT '允许加签 (0-否 1-是)',
  `empty_handler` varchar(30) DEFAULT NULL COMMENT '找不到人处理策略',
  `enabled` int(11) NOT NULL DEFAULT 1 COMMENT '是否启用 (0-否 1-是)',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序权重',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_def_node` (`process_def_key`, `node_def_key`),
  INDEX `idx_process_def_key` (`process_def_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='节点策略配置';

-- -----------------------------------------------------------
-- 5. wf_cc_record  抄送记录
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wf_cc_record`;
CREATE TABLE `wf_cc_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_instance_id` varchar(64) NOT NULL COMMENT '流程实例 ID',
  `cc_user_id` varchar(64) NOT NULL COMMENT '抄送人 ID',
  `cc_user_name` varchar(64) DEFAULT NULL COMMENT '抄送人姓名',
  `is_read` int(11) NOT NULL DEFAULT 0 COMMENT '是否已读 (0-否 1-是)',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  INDEX `idx_process_instance_id` (`process_instance_id`),
  INDEX `idx_cc_user_id` (`cc_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抄送记录';

-- -----------------------------------------------------------
-- 6. wf_urge_log  催办日志
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wf_urge_log`;
CREATE TABLE `wf_urge_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_instance_id` varchar(64) NOT NULL COMMENT '流程实例 ID',
  `task_id` varchar(64) DEFAULT NULL COMMENT '被催办任务 ID',
  `urge_user_id` varchar(64) NOT NULL COMMENT '催办人 ID',
  `urge_user_name` varchar(64) DEFAULT NULL COMMENT '催办人姓名',
  `target_user_id` varchar(64) DEFAULT NULL COMMENT '被催办人 ID',
  `target_user_name` varchar(64) DEFAULT NULL COMMENT '被催办人姓名',
  `urge_time` datetime DEFAULT NULL COMMENT '催办时间',
  `channel` varchar(30) DEFAULT NULL COMMENT '催办渠道',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  INDEX `idx_process_instance_id` (`process_instance_id`),
  INDEX `idx_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='催办日志';

-- -----------------------------------------------------------
-- 7. wf_process_def_ext  流程定义业务扩展
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wf_process_def_ext`;
CREATE TABLE `wf_process_def_ext` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_def_id` varchar(64) DEFAULT NULL COMMENT 'Flowable 流程定义 ID',
  `process_def_key` varchar(100) NOT NULL COMMENT '流程定义 Key',
  `process_name` varchar(200) DEFAULT NULL COMMENT '流程名称',
  `category` varchar(50) DEFAULT NULL COMMENT '业务分类 (人事/财务/行政)',
  `form_url` varchar(500) DEFAULT NULL COMMENT '业务表单 URL 或 Form Key',
  `icon_url` varchar(500) DEFAULT NULL COMMENT '流程图标 URL',
  `is_visible` int(11) NOT NULL DEFAULT 1 COMMENT '是否可见 (0-隐藏 1-可见)',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序权重',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_process_def_key` (`process_def_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程定义业务扩展';

-- -----------------------------------------------------------
-- 8. wf_app_registry  接入应用注册
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wf_app_registry`;
CREATE TABLE `wf_app_registry` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `app_code` varchar(50) NOT NULL COMMENT '应用唯一编码 (如: OA, ERP, CRM)',
  `app_name` varchar(100) NOT NULL COMMENT '应用名称',
  `app_secret` varchar(255) DEFAULT NULL COMMENT '应用密钥 (用于签名验签)',
  `callback_url` varchar(500) DEFAULT NULL COMMENT '审批完成回调地址',
  `status` varchar(20) NOT NULL DEFAULT 'ENABLED' COMMENT '状态: ENABLED/DISABLED',
  `rate_limit` int(11) DEFAULT NULL COMMENT 'API 限流 (QPS)',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_app_code` (`app_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接入应用注册';

-- -----------------------------------------------------------
-- 9. wf_unified_task  统一待办视图
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wf_unified_task`;
CREATE TABLE `wf_unified_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `app_code` varchar(50) NOT NULL COMMENT '来源应用编码',
  `biz_task_id` varchar(100) NOT NULL COMMENT '业务系统原始任务 ID',
  `biz_type` varchar(50) DEFAULT NULL COMMENT '业务类型 (如: LEAVE, EXPENSE, CONTRACT)',
  `title` varchar(200) DEFAULT NULL COMMENT '待办标题',
  `summary` varchar(500) DEFAULT NULL COMMENT '待办摘要 (用于列表展示)',
  `assignee_id` varchar(64) DEFAULT NULL COMMENT '处理人 ID',
  `assignee_name` varchar(64) DEFAULT NULL COMMENT '处理人姓名',
  `status` varchar(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/COMPLETED/CANCELED',
  `priority` varchar(10) NOT NULL DEFAULT 'NORMAL' COMMENT '优先级: LOW/NORMAL/HIGH/URGENT',
  `biz_detail_url` varchar(500) DEFAULT NULL COMMENT '业务详情跳转链接',
  `support_quick_approve` int(11) NOT NULL DEFAULT 0 COMMENT '是否支持快捷审批 (0-否 1-是)',
  `due_time` datetime DEFAULT NULL COMMENT '期望完成时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  `duration_seconds` int(11) DEFAULT NULL COMMENT '处理耗时 (秒)',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  INDEX `idx_assignee_status` (`assignee_id`, `status`),
  INDEX `idx_app_biz` (`app_code`, `biz_task_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统一待办视图';

-- ============================================================
-- 初始数据
-- ============================================================

-- workflow-service 自身注册为接入应用
INSERT INTO `wf_app_registry` (`app_code`, `app_name`, `app_secret`, `callback_url`, `status`, `rate_limit`,
                               `create_user_id`, `create_user_name`)
VALUES ('WORKFLOW', '工作流引擎', NULL, NULL, 'ENABLED', 100, 'system', '系统');

SET FOREIGN_KEY_CHECKS = 1;
