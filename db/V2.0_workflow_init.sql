-- ==========================================
-- Workflow Service V2.0 Database Schema
-- Created: 2026-05-03
-- Description: 全新的 CQRS 架构审批中心表结构
-- ==========================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 流程定义业务扩展表
-- 补充 Flowable 原生表缺失的业务属性 (图标/分类/表单 URL 等)
-- ----------------------------
DROP TABLE IF EXISTS `wf_process_def_ext`;
CREATE TABLE `wf_process_def_ext` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_def_id` varchar(64) NOT NULL COMMENT 'Flowable 流程定义 ID',
  `process_def_key` varchar(64) NOT NULL COMMENT '流程定义 Key',
  `process_name` varchar(128) NOT NULL COMMENT '流程名称',
  `category` varchar(64) DEFAULT NULL COMMENT '业务分类 (人事/财务/行政)',
  `form_url` varchar(255) DEFAULT NULL COMMENT '业务表单 URL 或 Form Key',
  `icon_url` varchar(255) DEFAULT NULL COMMENT '流程图标 URL',
  `is_visible` int(11) DEFAULT '1' COMMENT '是否可见 (0-隐藏 1-可见)',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序权重',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  -- 强制审计字段
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) DEFAULT '0' COMMENT '逻辑删除 (0/1)',
  `valid_status` int(11) DEFAULT '1' COMMENT '数据状态 (0/1)',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) DEFAULT '0' COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_proc_def_id` (`process_def_id`, `delete_flag`),
  KEY `idx_category` (`category`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程定义业务扩展表';

-- ----------------------------
-- 2. 节点策略配置表
-- 将 BPMN 节点与业务策略解耦，支持动态配置审批人、驳回模式、超时等
-- ----------------------------
DROP TABLE IF EXISTS `wf_node_config`;
CREATE TABLE `wf_node_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_def_key` varchar(64) NOT NULL COMMENT '流程定义 Key',
  `node_def_key` varchar(128) NOT NULL COMMENT 'BPMN 节点定义 Key (UserTask ID)',
  `node_name` varchar(128) DEFAULT NULL COMMENT '节点名称',
  -- 分配策略
  `assign_type` varchar(32) NOT NULL DEFAULT 'ROLE' COMMENT '分配类型: USER/ROLE/DEPT/POST/API',
  `assign_value` varchar(512) NOT NULL COMMENT '分配值 (角色编码/部门ID/表达式)',
  -- 审批模式
  `approve_mode` varchar(32) NOT NULL DEFAULT 'ANY' COMMENT '审批模式: ANY(或签)/ALL(会签)/SEQUENTIAL(顺签)',
  `pass_threshold` int(11) DEFAULT '1' COMMENT '通过阈值',
  -- 驳回策略
  `reject_mode` varchar(32) DEFAULT 'INITIATOR' COMMENT '驳回模式: INITIATOR/PREVIOUS/CUSTOM/BPMN',
  `reject_target_node` varchar(128) DEFAULT NULL COMMENT '自定义驳回目标节点 Key',
  -- 超时策略
  `timeout_hours` decimal(10,2) DEFAULT NULL COMMENT '超时时长 (小时)',
  `timeout_strategy` varchar(32) DEFAULT NULL COMMENT '超时策略: AUTO_APPROVE/AUTO_TRANSFER',
  -- 权限控制
  `allow_transfer` int(11) DEFAULT '1' COMMENT '允许转办 (0-否 1-是)',
  `allow_add_sign` int(11) DEFAULT '1' COMMENT '允许加签 (0-否 1-是)',
  `empty_handler` varchar(32) DEFAULT 'TO_ADMIN' COMMENT '找不到人处理策略',
  `enabled` int(11) DEFAULT '1' COMMENT '是否启用',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序权重',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  -- 强制审计字段
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) DEFAULT '0' COMMENT '逻辑删除 (0/1)',
  `valid_status` int(11) DEFAULT '1' COMMENT '数据状态 (0/1)',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) DEFAULT '0' COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_process_node` (`process_def_key`, `node_def_key`, `delete_flag`),
  KEY `idx_process_def` (`process_def_key`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='节点策略配置表';

-- ----------------------------
-- 3. 流程实例业务视图
-- 读模型表，用于业务侧高频查询 (我发起的/运行中)，替代直接查询 Flowable 表
-- ----------------------------
DROP TABLE IF EXISTS `wf_process_instance`;
CREATE TABLE `wf_process_instance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_instance_id` varchar(64) NOT NULL COMMENT 'Flowable 流程实例 ID',
  `process_def_key` varchar(64) NOT NULL COMMENT '流程定义 Key',
  `business_key` varchar(128) DEFAULT NULL COMMENT '业务主键 (关联业务表)',
  `business_data_summary` json DEFAULT NULL COMMENT '业务数据摘要 (用于列表展示)',
  `status` varchar(32) NOT NULL DEFAULT 'RUNNING' COMMENT '状态: RUNNING/COMPLETED/TERMINATED',
  `current_node_key` varchar(128) DEFAULT NULL COMMENT '当前停留节点 Key',
  `current_assignee` varchar(255) DEFAULT NULL COMMENT '当前处理人 ID (逗号分隔)',
  `initiator_id` varchar(64) NOT NULL COMMENT '发起人 ID',
  `initiator_name` varchar(128) DEFAULT NULL COMMENT '发起人姓名',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `duration_seconds` int(11) DEFAULT NULL COMMENT '流程总耗时 (秒)',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  -- 强制审计字段
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) DEFAULT '0' COMMENT '逻辑删除 (0/1)',
  `valid_status` int(11) DEFAULT '1' COMMENT '数据状态 (0/1)',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) DEFAULT '0' COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_proc_inst_id` (`process_instance_id`, `delete_flag`),
  KEY `idx_initiator_status` (`initiator_id`, `status`, `tenant_id`),
  KEY `idx_business_key` (`business_key`, `process_def_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程实例业务视图';

-- ----------------------------
-- 4. 任务业务视图
-- 读模型表，用于业务侧任务查询 (我的待办/已办)，解决 Flowable 原生查询性能差的问题
-- ----------------------------
DROP TABLE IF EXISTS `wf_task`;
CREATE TABLE `wf_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `task_id` varchar(64) NOT NULL COMMENT 'Flowable 任务 ID',
  `process_instance_id` varchar(64) NOT NULL COMMENT '流程实例 ID',
  `process_def_key` varchar(64) NOT NULL COMMENT '流程定义 Key',
  `node_def_key` varchar(128) NOT NULL COMMENT '节点定义 Key',
  `node_name` varchar(128) DEFAULT NULL COMMENT '节点名称',
  `status` varchar(32) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/COMPLETED/CANCELED',
  `assignee_id` varchar(64) DEFAULT NULL COMMENT '办理人 ID',
  `assignee_name` varchar(128) DEFAULT NULL COMMENT '办理人姓名',
  `candidate_users` varchar(512) DEFAULT NULL COMMENT '候选人 ID 列表 (逗号分隔)',
  `create_time` datetime NOT NULL COMMENT '任务创建时间',
  `claim_time` datetime DEFAULT NULL COMMENT '签收时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  `duration_seconds` int(11) DEFAULT NULL COMMENT '处理耗时 (秒)',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  -- 强制审计字段
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) DEFAULT '0' COMMENT '逻辑删除 (0/1)',
  `valid_status` int(11) DEFAULT '1' COMMENT '数据状态 (0/1)',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) DEFAULT '0' COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_id` (`task_id`, `delete_flag`),
  KEY `idx_assignee_status` (`assignee_id`, `status`, `tenant_id`),
  KEY `idx_proc_inst` (`process_instance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务业务视图';

-- ----------------------------
-- 5. 审批操作流水表
-- 历史域核心表，全量记录所有审批操作，供审计、报表、轨迹展示使用
-- ----------------------------
DROP TABLE IF EXISTS `wf_approval_record`;
CREATE TABLE `wf_approval_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_instance_id` varchar(64) NOT NULL COMMENT '流程实例 ID',
  `task_id` varchar(64) NOT NULL COMMENT '任务 ID',
  `node_def_key` varchar(128) NOT NULL COMMENT '节点定义 Key',
  `node_name` varchar(128) DEFAULT NULL COMMENT '节点名称',
  `operator_id` varchar(64) NOT NULL COMMENT '操作人 ID',
  `operator_name` varchar(128) DEFAULT NULL COMMENT '操作人姓名',
  `action` varchar(32) NOT NULL COMMENT '动作: APPROVE/REJECT/TRANSFER/DELEGATE/ADD_SIGN/RECALL',
  `comment` varchar(1024) DEFAULT NULL COMMENT '审批意见',
  `attachments` json DEFAULT NULL COMMENT '附件列表 (URL 数组)',
  `flow_type` varchar(32) DEFAULT 'NORMAL' COMMENT '流转分类: NORMAL/REJECT/RETURN/TRANSFER',
  `source_node_key` varchar(128) DEFAULT NULL COMMENT '来源节点 Key',
  `target_node_key` varchar(128) DEFAULT NULL COMMENT '目标节点 Key',
  `target_user_id` varchar(64) DEFAULT NULL COMMENT '转办/委派/加签目标人 ID',
  `target_user_name` varchar(128) DEFAULT NULL COMMENT '目标人姓名',
  `action_time` datetime NOT NULL COMMENT '操作时间',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  -- 强制审计字段
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) DEFAULT '0' COMMENT '逻辑删除 (0/1)',
  `valid_status` int(11) DEFAULT '1' COMMENT '数据状态 (0/1)',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) DEFAULT '0' COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  KEY `idx_proc_inst` (`process_instance_id`, `action_time`),
  KEY `idx_operator` (`operator_id`, `action_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批操作流水表';

-- ----------------------------
-- 6. 抄送记录表
-- 辅助域，管理流程抄送与已读状态
-- ----------------------------
DROP TABLE IF EXISTS `wf_cc_record`;
CREATE TABLE `wf_cc_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_instance_id` varchar(64) NOT NULL COMMENT '流程实例 ID',
  `cc_user_id` varchar(64) NOT NULL COMMENT '抄送人 ID',
  `cc_user_name` varchar(128) DEFAULT NULL COMMENT '抄送人姓名',
  `is_read` int(11) DEFAULT '0' COMMENT '是否已读 (0-否 1-是)',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  -- 强制审计字段
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) DEFAULT '0' COMMENT '逻辑删除 (0/1)',
  `valid_status` int(11) DEFAULT '1' COMMENT '数据状态 (0/1)',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) DEFAULT '0' COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  KEY `idx_cc_user` (`cc_user_id`, `is_read`, `tenant_id`),
  KEY `idx_proc_inst` (`process_instance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抄送记录表';

-- ----------------------------
-- 7. 催办日志表
-- 辅助域，记录流程催办操作与防抖控制
-- ----------------------------
DROP TABLE IF EXISTS `wf_urge_log`;
CREATE TABLE `wf_urge_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `process_instance_id` varchar(64) NOT NULL COMMENT '流程实例 ID',
  `task_id` varchar(64) NOT NULL COMMENT '被催办任务 ID',
  `urge_user_id` varchar(64) NOT NULL COMMENT '催办人 ID',
  `urge_user_name` varchar(128) DEFAULT NULL COMMENT '催办人姓名',
  `target_user_id` varchar(64) NOT NULL COMMENT '被催办人 ID',
  `target_user_name` varchar(128) DEFAULT NULL COMMENT '被催办人姓名',
  `urge_time` datetime NOT NULL COMMENT '催办时间',
  `channel` varchar(32) DEFAULT 'SYSTEM' COMMENT '催办渠道',
  `tenant_id` varchar(64) DEFAULT NULL COMMENT '租户 ID',
  -- 强制审计字段
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) DEFAULT '0' COMMENT '逻辑删除 (0/1)',
  `valid_status` int(11) DEFAULT '1' COMMENT '数据状态 (0/1)',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) DEFAULT '0' COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_target_user` (`target_user_id`, `urge_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='催办日志表';

SET FOREIGN_KEY_CHECKS = 1;
