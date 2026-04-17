-- 系统操作日志表
CREATE TABLE `sys_operation_log` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  
  -- 业务字段
  `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '链路追踪 ID',
  `user_id` VARCHAR(64) DEFAULT NULL COMMENT '操作人 ID',
  `username` VARCHAR(64) DEFAULT NULL COMMENT '操作人账号',
  `module` VARCHAR(64) DEFAULT NULL COMMENT '操作模块',
  `type` VARCHAR(20) DEFAULT NULL COMMENT '操作类型',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '操作描述',
  `method` VARCHAR(255) DEFAULT NULL COMMENT '请求方法',
  `request_url` VARCHAR(255) DEFAULT NULL COMMENT '请求 URL',
  `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方式',
  `request_params` TEXT COMMENT '请求参数',
  `response_result` TEXT COMMENT '响应结果',
  `ip` VARCHAR(64) DEFAULT NULL COMMENT '操作 IP',
  `user_agent` VARCHAR(255) DEFAULT NULL COMMENT '浏览器标识',
  `execute_time` BIGINT(20) DEFAULT NULL COMMENT '执行耗时 (ms)',
  `success` TINYINT(1) DEFAULT 1 COMMENT '状态 (1 成功 0 失败)',
  `exception` TEXT COMMENT '异常信息',
  
  -- 审计字段 (AGENTS.md 强制要求)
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
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) DEFAULT '0' COMMENT '乐观锁版本号',
  
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';
