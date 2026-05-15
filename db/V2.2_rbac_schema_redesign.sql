-- ============================================================
-- RBAC 系统完整建表脚本 V2.2
-- 数据库: rbac_system (MySQL 8.0+)
-- 包含: 12 张表 DDL + 全量初始化数据
--
-- 变更说明 (相对 V1.0):
--   1. sys_menu.permission 统一为 sys:resource:action 格式
--   2. sys_role.data_scope 注释修正, 默认值改为 4(仅本人)
--   3. 关联表 (user_role/role_menu/role_dept) 精简为最小字段集 + 唯一约束
--   4. sys_operation_log 新增查询索引
--   5. 新增 sys_system_config (系统配置持久化)
--   6. 新增 sys_notify_channel (通知渠道配置)
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. sys_department 部门表
-- ----------------------------
DROP TABLE IF EXISTS `sys_department`;
CREATE TABLE `sys_department` (
  `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `name`             varchar(100) NOT NULL COMMENT '部门名称',
  `parent_id`        bigint       NOT NULL DEFAULT 0 COMMENT '父部门 ID (0=顶级)',
  `sort`             int          NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `status`           int          NOT NULL DEFAULT 1 COMMENT '状态 (0-停用 1-正常)',
  `leader_user_id`   bigint       DEFAULT NULL COMMENT '负责人用户 ID',
  `phone`            varchar(20)  DEFAULT NULL COMMENT '联系电话',
  `email`            varchar(100) DEFAULT NULL COMMENT '联系邮箱',
  `create_user_id`   varchar(64)  DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no`   varchar(64)  DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64)  DEFAULT NULL COMMENT '创建人姓名',
  `create_time`      timestamp    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id`   varchar(64)  DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no`   varchar(64)  DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64)  DEFAULT NULL COMMENT '更新人姓名',
  `update_time`      timestamp    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag`      int          NOT NULL DEFAULT 0 COMMENT '逻辑删除 (0-未删除 1-已删除)',
  `valid_status`     int          NOT NULL DEFAULT 1 COMMENT '数据状态 (0-无效 1-有效)',
  `trace_id`         varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark`           varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version`     int          NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

INSERT INTO `sys_department` VALUES
(1,  '集团总部',   0,  0, 1, 1,  NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, '顶级组织', 0),
(2,  '技术中心',   1,  1, 1, 3,  NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(3,  '产品中心',   1,  2, 1, 4,  NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(4,  '运营中心',   1,  3, 1, 5,  NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(5,  '前端开发组', 2,  1, 1, 10, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(6,  '后端开发组', 2,  2, 1, 12, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(7,  '测试组',     2,  3, 1, 7,  NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(8,  '产品规划组', 3,  1, 1, 18, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(9,  'UI 设计组',  3,  2, 1, 19, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(10, '运维组',     2,  4, 1, 8,  NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(11, '架构组',     2,  5, 1, 9,  NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(12, '数据组',     2,  6, 1, 20, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(13, '市场部',     1,  4, 1, 24, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(14, '品牌推广组', 13, 1, 1, 25, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(15, '商务拓展部', 1,  5, 1, 28, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(16, '财务部',     1,  6, 1, 33, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(17, '行政部',     1,  7, 1, 36, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(18, '人力资源部', 1,  8, 1, 29, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0),
(19, '培训发展组', 18, 1, 1, 30, NULL, NULL, NULL, NULL, NULL, '2026-04-08 16:14:08', NULL, NULL, NULL, '2026-04-08 16:14:08', 0, 1, NULL, NULL, 0);

-- ----------------------------
-- 2. sys_user 用户表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `username`         varchar(50)  NOT NULL COMMENT '用户名',
  `user_no`          varchar(50)  NOT NULL COMMENT '工号',
  `password`         varchar(100) NOT NULL COMMENT '密码 (BCrypt)',
  `nickname`         varchar(50)  NOT NULL COMMENT '姓名',
  `avatar`           varchar(255) DEFAULT NULL COMMENT '头像 URL',
  `email`            varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone`            varchar(20)  DEFAULT NULL COMMENT '手机号',
  `feishu_open_id`   varchar(100) DEFAULT NULL COMMENT '飞书 Open ID',
  `dingtalk_userid`  varchar(100) DEFAULT NULL COMMENT '钉钉 User ID',
  `gender`           int          DEFAULT 0 COMMENT '性别 (0-未知 1-男 2-女)',
  `department_id`    bigint       DEFAULT NULL COMMENT '部门 ID',
  `status`           int          NOT NULL DEFAULT 1 COMMENT '状态 (0-禁用 1-正常)',
  `login_ip`         varchar(50)  DEFAULT NULL COMMENT '最后登录 IP',
  `login_date`       timestamp    DEFAULT NULL COMMENT '最后登录时间',
  `create_user_id`   varchar(64)  DEFAULT NULL,
  `create_user_no`   varchar(64)  DEFAULT NULL,
  `create_user_name` varchar(64)  DEFAULT NULL,
  `create_time`      timestamp    DEFAULT CURRENT_TIMESTAMP,
  `update_user_id`   varchar(64)  DEFAULT NULL,
  `update_user_no`   varchar(64)  DEFAULT NULL,
  `update_user_name` varchar(64)  DEFAULT NULL,
  `update_time`      timestamp    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag`      int          NOT NULL DEFAULT 0,
  `valid_status`     int          NOT NULL DEFAULT 1,
  `trace_id`         varchar(255) DEFAULT NULL,
  `remark`           varchar(255) DEFAULT NULL,
  `data_version`     int          NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_user_no` (`user_no`),
  INDEX `idx_department_id` (`department_id`)
) ENGINE=InnoDB AUTO_INCREMENT=38 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

INSERT INTO `sys_user` (`id`,`username`,`user_no`,`password`,`nickname`,`email`,`phone`,`gender`,`department_id`,`status`,`create_time`,`update_time`,`delete_flag`,`valid_status`,`data_version`) VALUES
(1,  'admin',       'EMP2026040001', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 'admin@aicloudplus.com',       '13800000001', 0, 1,  1, '2026-04-08 16:14:08', '2026-04-20 07:19:09', 0, 1, 0),
(2,  'zhangsan',    'EMP2026040002', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张三',       'zhangsan@aicloudplus.com',    '13800000002', 0, 2,  1, '2026-04-08 16:14:08', '2026-04-20 07:19:09', 0, 1, 0),
(3,  'lisi',        'EMP2026040003', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李四',       'lisi@aicloudplus.com',        '13800000003', 0, 3,  1, '2026-04-08 16:14:08', '2026-04-20 07:19:09', 0, 1, 0),
(4,  'wangwu',      'EMP2026040004', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '王五',       'wangwu@aicloudplus.com',      '13800000004', 0, 4,  1, '2026-04-08 16:14:08', '2026-04-20 07:19:09', 0, 1, 0),
(5,  'zhaoliu',     'EMP2026040005', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '赵六',       'zhaoliu@aicloudplus.com',     '13800000005', 0, 5,  1, '2026-04-08 16:14:08', '2026-04-20 07:19:09', 0, 1, 0),
(6,  'qianqi',      'EMP2026040006', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '钱七',       'qianqi@aicloudplus.com',      '13800000006', 0, 6,  1, '2026-04-08 16:14:08', '2026-04-20 07:19:09', 0, 1, 0),
(7,  'sunba',       'EMP2026040007', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '孙八',       'sunba@aicloudplus.com',       '13800000007', 1, 7,  1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(8,  'zhengshiyi',  'EMP2026040008', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '郑十一',     'zhengshiyi@aicloudplus.com',  '13800000008', 1, 10, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(9,  'chenshier',   'EMP2026040009', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '陈十二',     'chenshier@aicloudplus.com',   '13800000009', 1, 11, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(10, 'dev01',       'EMP2026040010', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '刘开发',     'dev01@aicloudplus.com',       '13800000010', 1, 5,  1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(11, 'dev02',       'EMP2026040011', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '黄代码',     'dev02@aicloudplus.com',       '13800000011', 2, 5,  1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(12, 'dev03',       'EMP2026040012', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '林后端',     'dev03@aicloudplus.com',       '13800000012', 1, 6,  1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(13, 'dev04',       'EMP2026040013', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '何全栈',     'dev04@aicloudplus.com',       '13800000013', 2, 6,  1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(14, 'qa01',        'EMP2026040014', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '罗测试',     'qa01@aicloudplus.com',        '13800000014', 1, 7,  1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(15, 'qa02',        'EMP2026040015', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '高质检',     'qa02@aicloudplus.com',        '13800000015', 2, 7,  1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(16, 'ops01',       'EMP2026040016', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '马运维',     'ops01@aicloudplus.com',       '13800000016', 1, 10, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(17, 'arch01',      'EMP2026040017', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '宋架构',     'arch01@aicloudplus.com',      '13800000017', 1, 11, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(18, 'zhoujiu',     'EMP2026040018', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '周九',       'zhoujiu@aicloudplus.com',     '13800000018', 1, 8,  1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(19, 'wushi',       'EMP2026040019', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '吴十',       'wushi@aicloudplus.com',       '13800000019', 2, 9,  1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(20, 'fengshisan',  'EMP2026040020', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '冯十三',     'fengshisan@aicloudplus.com',  '13800000020', 1, 12, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(21, 'pm01',        'EMP2026040021', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '丁产品',     'pm01@aicloudplus.com',        '13800000021', 2, 8,  1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(22, 'ops02',       'EMP2026040022', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '许运营',     'ops02@aicloudplus.com',       '13800000022', 1, 9,  1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(23, 'data01',      'EMP2026040023', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '曹数据',     'data01@aicloudplus.com',      '13800000023', 1, 12, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(24, 'weishisi',    'EMP2026040024', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '卫十四',     'weishisi@aicloudplus.com',    '13800000024', 1, 13, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(25, 'jiangshiwu',  'EMP2026040025', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '蒋十五',     'jiangshiwu@aicloudplus.com',  '13800000025', 2, 14, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(26, 'mkt01',       'EMP2026040026', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '沈市场',     'mkt01@aicloudplus.com',       '13800000026', 1, 13, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(27, 'mkt02',       'EMP2026040027', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '韩推广',     'mkt02@aicloudplus.com',       '13800000027', 2, 14, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(28, 'shenshiliu',  'EMP2026040028', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '沈十六',     'shenshiliu@aicloudplus.com',  '13800000028', 1, 15, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(29, 'zhushijiu',   'EMP2026040029', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '朱十九',     'zhushijiu@aicloudplus.com',   '13800000029', 2, 18, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(30, 'qinershi',    'EMP2026040030', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '秦二十',     'qinershi@aicloudplus.com',    '13800000030', 1, 19, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(31, 'hr01',        'EMP2026040031', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '尤人事',     'hr01@aicloudplus.com',        '13800000031', 2, 18, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(32, 'hr02',        'EMP2026040032', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '施培训',     'hr02@aicloudplus.com',        '13800000032', 1, 19, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(33, 'hanshiqi',    'EMP2026040033', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '韩十七',     'hanshiqi@aicloudplus.com',    '13800000033', 1, 16, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(34, 'fin01',       'EMP2026040034', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张财务',     'fin01@aicloudplus.com',       '13800000034', 2, 16, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(35, 'fin02',       'EMP2026040035', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '孔会计',     'fin02@aicloudplus.com',       '13800000035', 1, 16, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(36, 'yangshiba',   'EMP2026040036', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '杨十八',     'yangshiba@aicloudplus.com',   '13800000036', 2, 17, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0),
(37, 'admin01',     'EMP2026040037', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '严行政',     'admin01@aicloudplus.com',     '13800000037', 1, 17, 1, '2026-04-13 09:36:54', '2026-04-20 07:19:09', 0, 1, 0);

-- ----------------------------
-- 3. sys_role 角色表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `role_name`        varchar(50)  NOT NULL COMMENT '角色名称',
  `role_code`        varchar(50)  NOT NULL COMMENT '角色编码',
  `data_scope`       int          NOT NULL DEFAULT 4 COMMENT '数据权限 (1-全部 2-本部门 3-本部门及下级 4-仅本人 5-自定义)',
  `sort`             int          NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `status`           int          NOT NULL DEFAULT 1 COMMENT '状态 (0-禁用 1-正常)',
  `create_user_id`   varchar(64)  DEFAULT NULL,
  `create_user_no`   varchar(64)  DEFAULT NULL,
  `create_user_name` varchar(64)  DEFAULT NULL,
  `create_time`      timestamp    DEFAULT CURRENT_TIMESTAMP,
  `update_user_id`   varchar(64)  DEFAULT NULL,
  `update_user_no`   varchar(64)  DEFAULT NULL,
  `update_user_name` varchar(64)  DEFAULT NULL,
  `update_time`      timestamp    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag`      int          NOT NULL DEFAULT 0,
  `valid_status`     int          NOT NULL DEFAULT 1,
  `trace_id`         varchar(255) DEFAULT NULL,
  `remark`           varchar(255) DEFAULT NULL,
  `data_version`     int          NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

INSERT INTO `sys_role` (`id`,`role_name`,`role_code`,`data_scope`,`sort`,`status`,`create_time`,`update_time`,`delete_flag`,`valid_status`,`remark`,`data_version`) VALUES
(1, '超级管理员', 'super_admin',      1, 0, 1, '2026-04-08 16:14:08', '2026-04-08 16:14:08', 0, 1, '拥有系统所有权限', 0),
(2, '系统管理员', 'admin',            1, 1, 1, '2026-04-08 16:14:08', '2026-04-17 06:34:52', 0, 1, '系统管理权限',     0),
(3, '部门经理',   'dept_manager',     3, 2, 1, '2026-04-08 16:14:08', '2026-04-17 06:34:52', 0, 1, '本部门及下级数据权限', 0),
(4, '普通员工',   'employee',         4, 3, 1, '2026-04-08 16:14:08', '2026-04-08 16:14:08', 0, 1, '仅本人数据权限',   0),
(5, '流程审批人', 'workflow_approver', 4, 4, 1, '2026-04-08 16:14:08', '2026-04-17 06:34:52', 0, 1, '流程审批权限',     0);

-- ----------------------------
-- 4. sys_menu 菜单表 (权限标识已统一为 sys:resource:action)
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `parent_id`        bigint       NOT NULL DEFAULT 0 COMMENT '父菜单 ID (0=顶级)',
  `name`             varchar(100) NOT NULL COMMENT '菜单名称',
  `type`             int          NOT NULL DEFAULT 1 COMMENT '类型 (1-目录 2-菜单 3-按钮)',
  `icon`             varchar(100) DEFAULT NULL COMMENT '图标',
  `path`             varchar(200) DEFAULT NULL COMMENT '路由路径',
  `component`        varchar(255) DEFAULT NULL COMMENT '组件路径',
  `permission`       varchar(100) DEFAULT NULL COMMENT '权限标识 (sys:resource:action)',
  `sort`             int          NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `visible`          int          NOT NULL DEFAULT 1 COMMENT '是否可见 (0-隐藏 1-显示)',
  `keep_alive`       int          NOT NULL DEFAULT 1 COMMENT '是否缓存 (0-否 1-是)',
  `status`           int          NOT NULL DEFAULT 1 COMMENT '状态 (0-禁用 1-正常)',
  `create_user_id`   varchar(64)  DEFAULT NULL,
  `create_user_no`   varchar(64)  DEFAULT NULL,
  `create_user_name` varchar(64)  DEFAULT NULL,
  `create_time`      timestamp    DEFAULT CURRENT_TIMESTAMP,
  `update_user_id`   varchar(64)  DEFAULT NULL,
  `update_user_no`   varchar(64)  DEFAULT NULL,
  `update_user_name` varchar(64)  DEFAULT NULL,
  `update_time`      timestamp    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag`      int          NOT NULL DEFAULT 0,
  `valid_status`     int          NOT NULL DEFAULT 1,
  `trace_id`         varchar(255) DEFAULT NULL,
  `remark`           varchar(255) DEFAULT NULL,
  `data_version`     int          NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2378 DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 一级目录
INSERT INTO `sys_menu` (`id`,`parent_id`,`name`,`type`,`icon`,`path`,`component`,`permission`,`sort`,`visible`,`keep_alive`,`status`,`create_time`,`update_time`,`delete_flag`,`valid_status`,`data_version`) VALUES
(2,  0, '权限管理',   1, 'User',          'rbac',       NULL, NULL, 1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(3,  0, '流程引擎',   1, 'Connection',    'workflow',   NULL, NULL, 2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(4,  0, '系统管理',   1, 'Setting',       'system',     NULL, NULL, 3, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(5,  0, '微信公众号', 1, 'ChatDotRound',  'wechat-oa',  NULL, NULL, 4, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0);

-- 权限管理 二级菜单 (permission 已统一为 sys: 前缀)
INSERT INTO `sys_menu` (`id`,`parent_id`,`name`,`type`,`icon`,`path`,`component`,`permission`,`sort`,`visible`,`keep_alive`,`status`,`create_time`,`update_time`,`delete_flag`,`valid_status`,`data_version`) VALUES
(10, 2, '用户管理', 2, 'UserFilled',      'users',       'rbac/users/index',       'sys:user:list', 1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(11, 2, '角色管理', 2, 'Avatar',          'roles',       'rbac/roles/index',       'sys:role:list', 2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(12, 2, '菜单管理', 2, 'Menu',            'menus',       'rbac/menus/index',       'sys:menu:list', 3, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(13, 2, '部门管理', 2, 'OfficeBuilding',  'departments', 'rbac/departments/index', 'sys:dept:list', 4, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0);

-- 权限管理 三级按钮 (permission 已统一)
INSERT INTO `sys_menu` (`id`,`parent_id`,`name`,`type`,`permission`,`sort`,`visible`,`keep_alive`,`status`,`create_time`,`update_time`,`delete_flag`,`valid_status`,`data_version`) VALUES
-- 用户按钮
(100, 10, '新增用户', 3, 'sys:user:add',        1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(101, 10, '编辑用户', 3, 'sys:user:edit',       2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(102, 10, '删除用户', 3, 'sys:user:delete',     3, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(103, 10, '重置密码', 3, 'sys:user:resetPwd',   4, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(104, 10, '分配角色', 3, 'sys:user:assignRole', 5, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
-- 角色按钮
(110, 11, '新增角色', 3, 'sys:role:add',        1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(111, 11, '编辑角色', 3, 'sys:role:edit',       2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(112, 11, '删除角色', 3, 'sys:role:delete',     3, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(113, 11, '分配权限', 3, 'sys:role:assignPerm', 4, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
-- 菜单按钮
(120, 12, '新增菜单', 3, 'sys:menu:add',    1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(121, 12, '编辑菜单', 3, 'sys:menu:edit',   2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(122, 12, '删除菜单', 3, 'sys:menu:delete', 3, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
-- 部门按钮
(130, 13, '新增部门', 3, 'sys:dept:add',    1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(131, 13, '编辑部门', 3, 'sys:dept:edit',   2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(132, 13, '删除部门', 3, 'sys:dept:delete', 3, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0);

-- 系统管理 二级菜单
INSERT INTO `sys_menu` (`id`,`parent_id`,`name`,`type`,`icon`,`path`,`component`,`permission`,`sort`,`visible`,`keep_alive`,`status`,`create_time`,`update_time`,`delete_flag`,`valid_status`,`data_version`) VALUES
(31,   4, '系统配置', 2, 'Tools',    'settings',      'system/settings/index',       'sys:config:list', 2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(2376, 4, '操作日志', 2, 'Document', 'operation-log',  'system/operation-log/index',  'sys:log:list',    10, 1, 1, 1, '2026-04-18 05:43:30', '2026-04-18 13:07:03', 0, 1, 0);

-- 流程引擎 二级菜单 + 按钮 (保持原有权限标识)
INSERT INTO `sys_menu` (`id`,`parent_id`,`name`,`type`,`icon`,`path`,`component`,`permission`,`sort`,`visible`,`keep_alive`,`status`,`create_time`,`update_time`,`delete_flag`,`valid_status`,`data_version`) VALUES
(20, 3, '流程定义', 2, 'Document',        'definitions',   'workflow/definitions/index',      'workflow:definition:list',  1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(21, 3, '流程实例', 2, 'List',            'instances',     'workflow/instances/index',        'workflow:instance:list',    2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(22, 3, '我的任务', 2, 'Tickets',         'tasks',         NULL,                              'workflow:task:list',        3, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(23, 3, '审批组管理', 2, 'User',          'approval-groups','workflow/approval-groups/index', 'workflow:group:list',       4, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(24, 3, '流程模型', 2, 'EditPen',         'models',        'workflow/models/index',           'workflow:model:list',       5, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(25, 3, '流程监控', 2, 'Monitor',         'monitor',       'workflow/monitor/index',          'workflow:monitor:list',     6, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(26, 3, '数据大屏', 2, 'DataAnalysis',    'dashboard',     'workflow/statistics/index',       'workflow:dashboard:view',   7, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(27, 3, '发起流程', 2, 'Plus',            'start',         'workflow/start-process/index',    'workflow:start:process',    8, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(28, 3, '流程模拟', 2, 'Cpu',             'simulation',    'workflow/simulation/index',       'workflow:simulation:run',   9, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(29, 3, '实例详情', 2, 'View',            'instance-detail','workflow/instance-detail/index', 'workflow:instance:detail', 10, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(32, 3, '引擎健康', 2, 'FirstAidKit',     'health',        'workflow/engine-health/index',    'workflow:health:view',     11, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(33, 3, '通知配置', 2, 'Bell',            'notification',  'workflow/notification-config/index','workflow:notification:config',12, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(34, 3, '版本对比', 2, 'ScaleToOriginal', 'version-compare','workflow/version-compare/index', 'workflow:version:compare', 13, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(35, 3, '数据监听', 2, 'View',            'data-monitor',  'workflow/data-monitor/index',     'workflow:monitor:data',    14, 1, 1, 1, '2026-04-14 01:24:32', '2026-04-14 01:24:32', 0, 1, 0),
(36, 3, '节点配置', 2, 'Setting',         'node-config',   'workflow/node-config/index',      'workflow:node:config',     15, 1, 1, 1, '2026-04-14 05:37:28', '2026-04-14 05:37:28', 0, 1, 0),
(2377, 3, '通知配置', 1, NULL,             'notification-config', 'workflow/notification-config/index', 'workflow:notification:view', 4, 1, 1, 1, '2026-04-20 04:07:06', '2026-04-20 04:07:06', 0, 1, 0);

-- 流程按钮权限
INSERT INTO `sys_menu` (`id`,`parent_id`,`name`,`type`,`permission`,`sort`,`visible`,`keep_alive`,`status`,`create_time`,`update_time`,`delete_flag`,`valid_status`,`data_version`) VALUES
(200,  20, '部署流程',   3, 'workflow:definition:deploy',   1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(201,  20, '挂起流程',   3, 'workflow:definition:suspend',  2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(202,  20, '激活流程',   3, 'workflow:definition:activate', 3, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(203,  20, '删除流程',   3, 'workflow:definition:delete',   4, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(210,  21, '查看实例',   3, 'workflow:instance:detail',     1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(211,  21, '终止实例',   3, 'workflow:instance:terminate',  2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(220,  22, '待办任务',   2, 'workflow:task:todo',       1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(221,  22, '已办任务',   2, 'workflow:task:done',       2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(222,  22, '我发起的',   2, 'workflow:task:initiated',  3, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(230,  23, '新增审批组', 3, 'workflow:group:add',       1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(231,  23, '编辑审批组', 3, 'workflow:group:edit',      2, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(232,  23, '删除审批组', 3, 'workflow:group:delete',    3, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(233,  23, '配置成员',   3, 'workflow:group:member',    4, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(240,  24, '新建模型',   3, 'workflow:model:add',       1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(241,  24, '编辑模型',   3, 'workflow:model:edit',      2, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(242,  24, '删除模型',   3, 'workflow:model:delete',    3, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(243,  24, '部署模型',   3, 'workflow:model:deploy',    4, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(250,  25, '查看监控',   3, 'workflow:monitor:view',    1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(251,  25, '导出报表',   3, 'workflow:monitor:export',  2, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(260,  26, '查看大屏',   3, 'workflow:dashboard:view',  1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(270,  27, '发起流程',   3, 'workflow:start:process',   1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(280,  28, '运行模拟',   3, 'workflow:simulation:run',  1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(290,  29, '查看详情',   3, 'workflow:instance:detail', 1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(291,  29, '查看流程图', 3, 'workflow:instance:diagram',2, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(320,  32, '查看健康',   3, 'workflow:health:view',     1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(330,  33, '配置通知',   3, 'workflow:notification:config', 1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(331,  33, '测试通知',   3, 'workflow:notification:test',   2, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(340,  34, '对比版本',   3, 'workflow:version:compare', 1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(2200, 220, '审批任务',  3, 'workflow:task:approve',    1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(2201, 220, '驳回任务',  3, 'workflow:task:reject',     2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(2202, 220, '转办任务',  3, 'workflow:task:transfer',   3, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0);

-- 微信公众号 二级菜单 + 按钮
INSERT INTO `sys_menu` (`id`,`parent_id`,`name`,`type`,`icon`,`path`,`component`,`permission`,`sort`,`visible`,`keep_alive`,`status`,`create_time`,`update_time`,`delete_flag`,`valid_status`,`data_version`) VALUES
(40, 5, '素材管理', 2, 'Picture',       'materials',   'wechat-oa/materials/index',   'wechat:material:list',   1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(41, 5, '消息管理', 2, 'Message',       'messages',    'wechat-oa/messages/index',    'wechat:message:list',    2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(42, 5, '用户管理', 2, 'User',          'fans',        'wechat-oa/fans/index',        'wechat:fans:list',       3, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(43, 5, '菜单配置', 2, 'Menu',          'menu-config', 'wechat-oa/menu-config/index', 'wechat:menu:config',     4, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(44, 5, '账号管理', 2, 'Setting',       'accounts',    'wechat-oa/accounts/index',    'wechat:account:list',    5, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(45, 5, '图文管理', 2, 'Document',      'articles',    'wechat-oa/articles/index',    'wechat:article:list',    6, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(46, 5, '自动回复', 2, 'ChatLineRound', 'auto-reply',  'wechat-oa/auto-reply/index',  'wechat:autoreply:config',7, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(47, 5, '标签管理', 2, 'PriceTag',      'tags',        'wechat-oa/tags/index',        'wechat:tag:list',        8, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(48, 5, '数据概览', 2, 'DataLine',      'wechat-dashboard','wechat-oa/dashboard/index','wechat:dashboard:view', 9, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(49, 5, '菜单管理', 2, 'Menu',          'wechat-menus','wechat-oa/menus/index',       'wechat:menu:list',      10, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0);

INSERT INTO `sys_menu` (`id`,`parent_id`,`name`,`type`,`permission`,`sort`,`visible`,`keep_alive`,`status`,`create_time`,`update_time`,`delete_flag`,`valid_status`,`data_version`) VALUES
(400, 40, '上传素材', 3, 'wechat:material:upload',  1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(401, 40, '删除素材', 3, 'wechat:material:delete',  2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(410, 41, '发送消息', 3, 'wechat:message:send',     1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(411, 41, '查看消息', 3, 'wechat:message:view',     2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(420, 42, '同步粉丝', 3, 'wechat:fans:sync',        1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(421, 42, '删除粉丝', 3, 'wechat:fans:delete',      2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(430, 43, '保存菜单', 3, 'wechat:menu:save',        1, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(431, 43, '发布菜单', 3, 'wechat:menu:publish',     2, 1, 1, 1, '2026-04-13 15:55:38', '2026-04-13 15:55:38', 0, 1, 0),
(440, 44, '查看账号', 3, 'wechat:account:list',     1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(441, 44, '新增账号', 3, 'wechat:account:add',      2, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(442, 44, '编辑账号', 3, 'wechat:account:edit',     3, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(443, 44, '删除账号', 3, 'wechat:account:delete',   4, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(444, 44, '刷新Token', 3, 'wechat:account:token',   5, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(450, 45, '新建图文', 3, 'wechat:article:add',      1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(451, 45, '编辑图文', 3, 'wechat:article:edit',     2, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(452, 45, '删除图文', 3, 'wechat:article:delete',   3, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(453, 45, '发布图文', 3, 'wechat:article:publish',  4, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(460, 46, '查看规则', 3, 'wechat:autoreply:list',   1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(461, 46, '新增规则', 3, 'wechat:autoreply:add',    2, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(462, 46, '编辑规则', 3, 'wechat:autoreply:edit',   3, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(463, 46, '删除规则', 3, 'wechat:autoreply:delete', 4, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(470, 47, '新增标签', 3, 'wechat:tag:add',          1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(471, 47, '删除标签', 3, 'wechat:tag:delete',       2, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(472, 47, '编辑标签', 3, 'wechat:tag:edit',         3, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(473, 47, '同步标签', 3, 'wechat:tag:sync',         4, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(480, 48, '查看数据', 3, 'wechat:dashboard:view',   1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(490, 49, '同步菜单', 3, 'wechat:menu:sync',        1, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(491, 49, '发布菜单', 3, 'wechat:menu:publish',     2, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0),
(492, 49, '删除菜单', 3, 'wechat:menu:delete',      3, 1, 1, 1, '2026-04-13 16:13:38', '2026-04-13 16:13:38', 0, 1, 0);

-- ----------------------------
-- 5. sys_user_role 用户角色关联 (精简版)
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id`          bigint    NOT NULL AUTO_INCREMENT,
  `user_id`     bigint    NOT NULL COMMENT '用户 ID',
  `role_id`     bigint    NOT NULL COMMENT '角色 ID',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  INDEX `idx_role_id` (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=39 DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

INSERT INTO `sys_user_role` (`id`,`user_id`,`role_id`,`create_time`) VALUES
(2,  1,  1, '2026-04-08 16:14:08'),
(3,  2,  2, '2026-04-08 16:14:08'),
(4,  3,  5, '2026-04-08 16:14:08'),
(5,  4,  5, '2026-04-08 16:14:08'),
(6,  5,  5, '2026-04-08 16:14:08'),
(7,  6,  5, '2026-04-08 16:14:08'),
(8,  7,  5, '2026-04-08 16:14:08'),
(9,  8,  5, '2026-04-08 16:14:08'),
(10, 9,  5, '2026-04-08 16:14:08'),
(11, 10, 5, '2026-04-08 16:14:08'),
(12, 11, 5, '2026-04-08 16:14:08'),
(13, 12, 5, '2026-04-08 16:14:08'),
(14, 13, 5, '2026-04-08 16:14:08'),
(15, 14, 5, '2026-04-08 16:14:08'),
(16, 15, 5, '2026-04-08 16:14:08'),
(17, 16, 5, '2026-04-08 16:14:08'),
(18, 17, 5, '2026-04-08 16:14:08'),
(19, 18, 5, '2026-04-08 16:14:08'),
(20, 19, 5, '2026-04-08 16:14:08'),
(21, 20, 5, '2026-04-08 16:14:08'),
(22, 21, 5, '2026-04-08 16:14:08'),
(23, 22, 5, '2026-04-08 16:14:08'),
(24, 23, 5, '2026-04-08 16:14:08'),
(25, 24, 5, '2026-04-08 16:14:08'),
(26, 25, 5, '2026-04-08 16:14:08'),
(27, 26, 5, '2026-04-08 16:14:08'),
(28, 27, 5, '2026-04-08 16:14:08'),
(29, 28, 5, '2026-04-08 16:14:08'),
(30, 29, 5, '2026-04-08 16:14:08'),
(31, 30, 5, '2026-04-08 16:14:08'),
(32, 31, 5, '2026-04-08 16:14:08'),
(33, 32, 5, '2026-04-08 16:14:08'),
(34, 33, 5, '2026-04-08 16:14:08'),
(35, 34, 5, '2026-04-08 16:14:08'),
(36, 35, 5, '2026-04-08 16:14:08'),
(37, 36, 5, '2026-04-08 16:14:08'),
(38, 37, 5, '2026-04-08 16:14:08');

-- ----------------------------
-- 6. sys_role_menu 角色菜单关联 (精简版)
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id`          bigint    NOT NULL AUTO_INCREMENT,
  `role_id`     bigint    NOT NULL COMMENT '角色 ID',
  `menu_id`     bigint    NOT NULL COMMENT '菜单 ID',
  `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`),
  INDEX `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=346 DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- role_id=1 超级管理员 (所有菜单)
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`,`create_time`) VALUES
(1,2,'2026-04-08 16:14:08'),(1,3,'2026-04-08 16:14:08'),(1,4,'2026-04-08 16:14:08'),(1,5,'2026-04-08 16:14:08'),
(1,10,'2026-04-08 16:14:08'),(1,11,'2026-04-08 16:14:08'),(1,12,'2026-04-08 16:14:08'),(1,13,'2026-04-08 16:14:08'),
(1,20,'2026-04-08 16:14:08'),(1,21,'2026-04-08 16:14:08'),(1,22,'2026-04-08 16:14:08'),(1,23,'2026-04-08 16:14:08'),
(1,24,'2026-04-08 16:14:08'),(1,25,'2026-04-08 16:14:08'),(1,26,'2026-04-08 16:14:08'),(1,27,'2026-04-08 16:14:08'),
(1,28,'2026-04-08 16:14:08'),(1,29,'2026-04-08 16:14:08'),(1,31,'2026-04-08 16:14:08'),
(1,32,'2026-04-08 16:14:08'),(1,33,'2026-04-08 16:14:08'),(1,34,'2026-04-08 16:14:08'),
(1,35,'2026-04-08 16:14:08'),(1,36,'2026-04-08 16:14:08'),
(1,40,'2026-04-08 16:14:08'),(1,41,'2026-04-08 16:14:08'),(1,42,'2026-04-08 16:14:08'),(1,43,'2026-04-08 16:14:08'),
(1,44,'2026-04-08 16:14:08'),(1,45,'2026-04-08 16:14:08'),(1,46,'2026-04-08 16:14:08'),(1,47,'2026-04-08 16:14:08'),
(1,48,'2026-04-08 16:14:08'),(1,49,'2026-04-08 16:14:08'),
(1,100,'2026-04-08 16:14:08'),(1,101,'2026-04-08 16:14:08'),(1,102,'2026-04-08 16:14:08'),(1,103,'2026-04-08 16:14:08'),(1,104,'2026-04-08 16:14:08'),
(1,110,'2026-04-08 16:14:08'),(1,111,'2026-04-08 16:14:08'),(1,112,'2026-04-08 16:14:08'),(1,113,'2026-04-08 16:14:08'),
(1,120,'2026-04-08 16:14:08'),(1,121,'2026-04-08 16:14:08'),(1,122,'2026-04-08 16:14:08'),
(1,130,'2026-04-08 16:14:08'),(1,131,'2026-04-08 16:14:08'),(1,132,'2026-04-08 16:14:08'),
(1,200,'2026-04-08 16:14:08'),(1,201,'2026-04-08 16:14:08'),(1,202,'2026-04-08 16:14:08'),(1,203,'2026-04-08 16:14:08'),
(1,210,'2026-04-08 16:14:08'),(1,211,'2026-04-08 16:14:08'),
(1,220,'2026-04-08 16:14:08'),(1,221,'2026-04-08 16:14:08'),(1,222,'2026-04-08 16:14:08'),
(1,230,'2026-04-08 16:14:08'),(1,231,'2026-04-08 16:14:08'),(1,232,'2026-04-08 16:14:08'),(1,233,'2026-04-08 16:14:08'),
(1,240,'2026-04-08 16:14:08'),(1,241,'2026-04-08 16:14:08'),(1,242,'2026-04-08 16:14:08'),(1,243,'2026-04-08 16:14:08'),
(1,250,'2026-04-08 16:14:08'),(1,251,'2026-04-08 16:14:08'),
(1,260,'2026-04-08 16:14:08'),(1,270,'2026-04-08 16:14:08'),(1,280,'2026-04-08 16:14:08'),
(1,290,'2026-04-08 16:14:08'),(1,291,'2026-04-08 16:14:08'),
(1,320,'2026-04-08 16:14:08'),(1,330,'2026-04-08 16:14:08'),(1,331,'2026-04-08 16:14:08'),(1,340,'2026-04-08 16:14:08'),
(1,400,'2026-04-08 16:14:08'),(1,401,'2026-04-08 16:14:08'),
(1,410,'2026-04-08 16:14:08'),(1,411,'2026-04-08 16:14:08'),
(1,420,'2026-04-08 16:14:08'),(1,421,'2026-04-08 16:14:08'),(1,430,'2026-04-08 16:14:08'),(1,431,'2026-04-08 16:14:08'),
(1,440,'2026-04-08 16:14:08'),(1,441,'2026-04-08 16:14:08'),(1,442,'2026-04-08 16:14:08'),(1,443,'2026-04-08 16:14:08'),(1,444,'2026-04-08 16:14:08'),
(1,450,'2026-04-08 16:14:08'),(1,451,'2026-04-08 16:14:08'),(1,452,'2026-04-08 16:14:08'),(1,453,'2026-04-08 16:14:08'),
(1,460,'2026-04-08 16:14:08'),(1,461,'2026-04-08 16:14:08'),(1,462,'2026-04-08 16:14:08'),(1,463,'2026-04-08 16:14:08'),
(1,470,'2026-04-08 16:14:08'),(1,471,'2026-04-08 16:14:08'),(1,472,'2026-04-08 16:14:08'),(1,473,'2026-04-08 16:14:08'),
(1,480,'2026-04-08 16:14:08'),(1,490,'2026-04-08 16:14:08'),(1,491,'2026-04-08 16:14:08'),(1,492,'2026-04-08 16:14:08'),
(1,2200,'2026-04-08 16:14:08'),(1,2201,'2026-04-08 16:14:08'),(1,2202,'2026-04-08 16:14:08'),
(1,2376,'2026-04-18 05:43:47');

-- role_id=2 系统管理员 (同超级管理员)
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`,`create_time`) VALUES
(2,2,'2026-04-08 16:14:08'),(2,3,'2026-04-08 16:14:08'),(2,4,'2026-04-08 16:14:08'),(2,5,'2026-04-08 16:14:08'),
(2,10,'2026-04-08 16:14:08'),(2,11,'2026-04-08 16:14:08'),(2,12,'2026-04-08 16:14:08'),(2,13,'2026-04-08 16:14:08'),
(2,20,'2026-04-08 16:14:08'),(2,21,'2026-04-08 16:14:08'),(2,22,'2026-04-08 16:14:08'),(2,23,'2026-04-08 16:14:08'),
(2,24,'2026-04-08 16:14:08'),(2,25,'2026-04-08 16:14:08'),(2,26,'2026-04-08 16:14:08'),(2,27,'2026-04-08 16:14:08'),
(2,28,'2026-04-08 16:14:08'),(2,29,'2026-04-08 16:14:08'),(2,31,'2026-04-08 16:14:08'),
(2,32,'2026-04-08 16:14:08'),(2,33,'2026-04-08 16:14:08'),(2,34,'2026-04-08 16:14:08'),
(2,35,'2026-04-08 16:14:08'),(2,36,'2026-04-08 16:14:08'),
(2,40,'2026-04-08 16:14:08'),(2,41,'2026-04-08 16:14:08'),(2,42,'2026-04-08 16:14:08'),(2,43,'2026-04-08 16:14:08'),
(2,44,'2026-04-08 16:14:08'),(2,45,'2026-04-08 16:14:08'),(2,46,'2026-04-08 16:14:08'),(2,47,'2026-04-08 16:14:08'),
(2,48,'2026-04-08 16:14:08'),(2,49,'2026-04-08 16:14:08'),
(2,100,'2026-04-08 16:14:08'),(2,101,'2026-04-08 16:14:08'),(2,102,'2026-04-08 16:14:08'),(2,103,'2026-04-08 16:14:08'),(2,104,'2026-04-08 16:14:08'),
(2,110,'2026-04-08 16:14:08'),(2,111,'2026-04-08 16:14:08'),(2,112,'2026-04-08 16:14:08'),(2,113,'2026-04-08 16:14:08'),
(2,120,'2026-04-08 16:14:08'),(2,121,'2026-04-08 16:14:08'),(2,122,'2026-04-08 16:14:08'),
(2,130,'2026-04-08 16:14:08'),(2,131,'2026-04-08 16:14:08'),(2,132,'2026-04-08 16:14:08'),
(2,200,'2026-04-08 16:14:08'),(2,201,'2026-04-08 16:14:08'),(2,202,'2026-04-08 16:14:08'),(2,203,'2026-04-08 16:14:08'),
(2,210,'2026-04-08 16:14:08'),(2,211,'2026-04-08 16:14:08'),
(2,220,'2026-04-08 16:14:08'),(2,221,'2026-04-08 16:14:08'),(2,222,'2026-04-08 16:14:08'),
(2,230,'2026-04-08 16:14:08'),(2,231,'2026-04-08 16:14:08'),(2,232,'2026-04-08 16:14:08'),(2,233,'2026-04-08 16:14:08'),
(2,240,'2026-04-08 16:14:08'),(2,241,'2026-04-08 16:14:08'),(2,242,'2026-04-08 16:14:08'),(2,243,'2026-04-08 16:14:08'),
(2,250,'2026-04-08 16:14:08'),(2,251,'2026-04-08 16:14:08'),
(2,260,'2026-04-08 16:14:08'),(2,270,'2026-04-08 16:14:08'),(2,280,'2026-04-08 16:14:08'),
(2,290,'2026-04-08 16:14:08'),(2,291,'2026-04-08 16:14:08'),
(2,320,'2026-04-08 16:14:08'),(2,330,'2026-04-08 16:14:08'),(2,331,'2026-04-08 16:14:08'),(2,340,'2026-04-08 16:14:08'),
(2,400,'2026-04-08 16:14:08'),(2,401,'2026-04-08 16:14:08'),
(2,410,'2026-04-08 16:14:08'),(2,411,'2026-04-08 16:14:08'),
(2,420,'2026-04-08 16:14:08'),(2,421,'2026-04-08 16:14:08'),(2,430,'2026-04-08 16:14:08'),(2,431,'2026-04-08 16:14:08'),
(2,440,'2026-04-08 16:14:08'),(2,441,'2026-04-08 16:14:08'),(2,442,'2026-04-08 16:14:08'),(2,443,'2026-04-08 16:14:08'),(2,444,'2026-04-08 16:14:08'),
(2,450,'2026-04-08 16:14:08'),(2,451,'2026-04-08 16:14:08'),(2,452,'2026-04-08 16:14:08'),(2,453,'2026-04-08 16:14:08'),
(2,460,'2026-04-08 16:14:08'),(2,461,'2026-04-08 16:14:08'),(2,462,'2026-04-08 16:14:08'),(2,463,'2026-04-08 16:14:08'),
(2,470,'2026-04-08 16:14:08'),(2,471,'2026-04-08 16:14:08'),(2,472,'2026-04-08 16:14:08'),(2,473,'2026-04-08 16:14:08'),
(2,480,'2026-04-08 16:14:08'),(2,490,'2026-04-08 16:14:08'),(2,491,'2026-04-08 16:14:08'),(2,492,'2026-04-08 16:14:08'),
(2,2200,'2026-04-08 16:14:08'),(2,2201,'2026-04-08 16:14:08'),(2,2202,'2026-04-08 16:14:08'),
(2,2376,'2026-04-18 05:43:47');

-- role_id=3 部门经理 (操作日志)
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`,`create_time`) VALUES (3,2376,'2026-04-18 05:43:47');

-- role_id=5 流程审批人 (流程 + 工作流按钮)
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`,`create_time`) VALUES
(5,3,'2026-04-08 16:14:08'),
(5,20,'2026-04-08 16:14:08'),(5,21,'2026-04-08 16:14:08'),(5,22,'2026-04-08 16:14:08'),(5,23,'2026-04-08 16:14:08'),
(5,24,'2026-04-08 16:14:08'),(5,25,'2026-04-08 16:14:08'),(5,26,'2026-04-08 16:14:08'),(5,27,'2026-04-08 16:14:08'),
(5,28,'2026-04-08 16:14:08'),(5,29,'2026-04-08 16:14:08'),
(5,32,'2026-04-08 16:14:08'),(5,33,'2026-04-08 16:14:08'),(5,34,'2026-04-08 16:14:08'),
(5,35,'2026-04-08 16:14:08'),(5,36,'2026-04-08 16:14:08'),
(5,200,'2026-04-08 16:14:08'),(5,201,'2026-04-08 16:14:08'),(5,202,'2026-04-08 16:14:08'),(5,203,'2026-04-08 16:14:08'),
(5,210,'2026-04-08 16:14:08'),(5,211,'2026-04-08 16:14:08'),
(5,220,'2026-04-08 16:14:08'),(5,221,'2026-04-08 16:14:08'),(5,222,'2026-04-08 16:14:08'),
(5,230,'2026-04-08 16:14:08'),(5,231,'2026-04-08 16:14:08'),(5,232,'2026-04-08 16:14:08'),(5,233,'2026-04-08 16:14:08'),
(5,240,'2026-04-08 16:14:08'),(5,241,'2026-04-08 16:14:08'),(5,242,'2026-04-08 16:14:08'),(5,243,'2026-04-08 16:14:08'),
(5,250,'2026-04-08 16:14:08'),(5,251,'2026-04-08 16:14:08'),
(5,260,'2026-04-08 16:14:08'),(5,270,'2026-04-08 16:14:08'),(5,280,'2026-04-08 16:14:08'),
(5,290,'2026-04-08 16:14:08'),(5,291,'2026-04-08 16:14:08'),
(5,320,'2026-04-08 16:14:08'),(5,330,'2026-04-08 16:14:08'),(5,331,'2026-04-08 16:14:08'),(5,340,'2026-04-08 16:14:08'),
(5,2200,'2026-04-08 16:14:08'),(5,2201,'2026-04-08 16:14:08'),(5,2202,'2026-04-08 16:14:08');

-- ----------------------------
-- 7. sys_role_dept 角色部门关联 (精简版)
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_dept`;
CREATE TABLE `sys_role_dept` (
  `id`             bigint    NOT NULL AUTO_INCREMENT,
  `role_id`        bigint    NOT NULL COMMENT '角色 ID',
  `dept_id`        bigint    NOT NULL COMMENT '部门 ID',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_time`    timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_dept` (`role_id`, `dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色部门数据权限关联表';

-- ----------------------------
-- 8. sys_password_history 密码历史表
-- ----------------------------
DROP TABLE IF EXISTS `sys_password_history`;
CREATE TABLE `sys_password_history` (
  `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `user_id`          bigint       NOT NULL COMMENT '用户 ID',
  `password`         varchar(100) NOT NULL COMMENT '历史密码 (BCrypt)',
  `create_user_id`   varchar(64)  DEFAULT NULL,
  `create_user_no`   varchar(64)  DEFAULT NULL,
  `create_user_name` varchar(64)  DEFAULT NULL,
  `create_time`      timestamp    DEFAULT CURRENT_TIMESTAMP,
  `update_user_id`   varchar(64)  DEFAULT NULL,
  `update_user_no`   varchar(64)  DEFAULT NULL,
  `update_user_name` varchar(64)  DEFAULT NULL,
  `update_time`      timestamp    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag`      int          NOT NULL DEFAULT 0,
  `valid_status`     int          NOT NULL DEFAULT 1,
  `trace_id`         varchar(255) DEFAULT NULL,
  `remark`           varchar(255) DEFAULT NULL,
  `data_version`     int          NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='密码历史表';

-- ----------------------------
-- 9. sys_verification_code 验证码表
-- ----------------------------
DROP TABLE IF EXISTS `sys_verification_code`;
CREATE TABLE `sys_verification_code` (
  `id`               bigint       NOT NULL AUTO_INCREMENT,
  `email`            varchar(128) NOT NULL COMMENT '邮箱',
  `code`             varchar(10)  NOT NULL COMMENT '验证码',
  `type`             varchar(32)  NOT NULL COMMENT '类型 (FORGOT_PASSWORD/REGISTER/CHANGE_EMAIL)',
  `used`             tinyint      DEFAULT 0 COMMENT '是否已使用',
  `expire_time`      datetime     NOT NULL COMMENT '过期时间',
  `create_user_id`   varchar(64)  DEFAULT NULL,
  `create_user_no`   varchar(64)  DEFAULT NULL,
  `create_user_name` varchar(64)  DEFAULT NULL,
  `create_time`      timestamp    DEFAULT CURRENT_TIMESTAMP,
  `update_user_id`   varchar(64)  DEFAULT NULL,
  `update_user_no`   varchar(64)  DEFAULT NULL,
  `update_user_name` varchar(64)  DEFAULT NULL,
  `update_time`      timestamp    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag`      int          DEFAULT 0,
  `valid_status`     int          DEFAULT 1,
  `trace_id`         varchar(255) DEFAULT NULL,
  `remark`           varchar(255) DEFAULT NULL,
  `data_version`     int          DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表';

-- ----------------------------
-- 10. sys_operation_log 操作日志表 (新增索引)
-- ----------------------------
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
  `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `user_id`          varchar(64)  DEFAULT NULL COMMENT '用户 ID',
  `username`         varchar(64)  DEFAULT NULL COMMENT '用户名',
  `module`           varchar(64)  DEFAULT NULL COMMENT '操作模块',
  `type`             varchar(64)  DEFAULT NULL COMMENT '操作类型',
  `description`      varchar(255) DEFAULT NULL COMMENT '操作描述',
  `method`           varchar(255) DEFAULT NULL COMMENT '请求方法',
  `request_url`      varchar(255) DEFAULT NULL COMMENT '请求 URL',
  `request_method`   varchar(10)  DEFAULT NULL COMMENT '请求方式',
  `request_params`   text         COMMENT '请求参数',
  `response_result`  text         COMMENT '响应结果',
  `ip`               varchar(64)  DEFAULT NULL COMMENT 'IP 地址',
  `user_agent`       varchar(255) DEFAULT NULL COMMENT 'User-Agent',
  `execute_time`     bigint       DEFAULT NULL COMMENT '执行耗时 (ms)',
  `success`          tinyint(1)   DEFAULT NULL COMMENT '是否成功',
  `exception`        text         COMMENT '异常信息',
  `create_user_id`   varchar(64)  DEFAULT NULL,
  `create_user_no`   varchar(64)  DEFAULT NULL,
  `create_user_name` varchar(64)  DEFAULT NULL,
  `create_time`      timestamp    DEFAULT CURRENT_TIMESTAMP,
  `update_user_id`   varchar(64)  DEFAULT NULL,
  `update_user_no`   varchar(64)  DEFAULT NULL,
  `update_user_name` varchar(64)  DEFAULT NULL,
  `update_time`      timestamp    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag`      int          DEFAULT 0,
  `valid_status`     int          DEFAULT 1,
  `trace_id`         varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark`           varchar(255) DEFAULT NULL,
  `data_version`     int          DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_create_time` (`create_time`),
  INDEX `idx_username` (`username`),
  INDEX `idx_module_type` (`module`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';

-- ----------------------------
-- 11. sys_system_config 系统配置表 (新建)
-- ----------------------------
DROP TABLE IF EXISTS `sys_system_config`;
CREATE TABLE `sys_system_config` (
  `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `config_key`       varchar(100) NOT NULL COMMENT '配置键',
  `config_value`     text         COMMENT '配置值',
  `config_group`     varchar(50)  NOT NULL DEFAULT 'default' COMMENT '配置分组 (basic/email/sms)',
  `description`      varchar(255) DEFAULT NULL COMMENT '配置说明',
  `sort`             int          NOT NULL DEFAULT 0 COMMENT '排序',
  `create_user_id`   varchar(64)  DEFAULT NULL,
  `create_user_no`   varchar(64)  DEFAULT NULL,
  `create_user_name` varchar(64)  DEFAULT NULL,
  `create_time`      timestamp    DEFAULT CURRENT_TIMESTAMP,
  `update_user_id`   varchar(64)  DEFAULT NULL,
  `update_user_no`   varchar(64)  DEFAULT NULL,
  `update_user_name` varchar(64)  DEFAULT NULL,
  `update_time`      timestamp    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag`      int          NOT NULL DEFAULT 0,
  `valid_status`     int          NOT NULL DEFAULT 1,
  `trace_id`         varchar(255) DEFAULT NULL,
  `remark`           varchar(255) DEFAULT NULL,
  `data_version`     int          NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

INSERT INTO `sys_system_config` (`config_key`, `config_value`, `config_group`, `description`, `sort`) VALUES
('systemName',        'AI Cloud Plus', 'basic', '系统名称',         1),
('systemVersion',     'v1.0.0',        'basic', '系统版本',         2),
('loginTimeout',      '30',            'basic', '登录超时(分钟)',    3),
('maxLoginFailCount', '5',             'basic', '最大登录失败次数',  4),
('minPasswordLength', '8',             'basic', '最小密码长度',      5),
('smtpHost',          '',              'email', 'SMTP 服务器地址',   1),
('smtpPort',          '465',           'email', 'SMTP 端口',         2),
('fromEmail',         '',              'email', '发件人邮箱',        3),
('fromPassword',      '',              'email', '发件人密码',        4),
('enableSsl',         'true',          'email', '启用 SSL',          5),
('smsProvider',       'aliyun',        'sms',   '短信服务商',        1),
('smsAccessKey',      '',              'sms',   'AccessKey',         2),
('smsSecretKey',      '',              'sms',   'SecretKey',         3),
('smsSignName',       '',              'sms',   '短信签名',          4);

-- ----------------------------
-- 12. sys_notify_channel 通知渠道配置表 (新建)
-- ----------------------------
DROP TABLE IF EXISTS `sys_notify_channel`;
CREATE TABLE `sys_notify_channel` (
  `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `channel_code`     varchar(50)  NOT NULL COMMENT '渠道编码 (feishu/dingtalk/wechat_work)',
  `channel_name`     varchar(100) NOT NULL COMMENT '渠道名称',
  `enabled`          int          NOT NULL DEFAULT 0 COMMENT '是否启用 (0-否 1-是)',
  `config_json`      text         COMMENT '配置 JSON (App ID, Secret 等)',
  `sort`             int          NOT NULL DEFAULT 0 COMMENT '排序',
  `create_user_id`   varchar(64)  DEFAULT NULL,
  `create_user_no`   varchar(64)  DEFAULT NULL,
  `create_user_name` varchar(64)  DEFAULT NULL,
  `create_time`      timestamp    DEFAULT CURRENT_TIMESTAMP,
  `update_user_id`   varchar(64)  DEFAULT NULL,
  `update_user_no`   varchar(64)  DEFAULT NULL,
  `update_user_name` varchar(64)  DEFAULT NULL,
  `update_time`      timestamp    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag`      int          NOT NULL DEFAULT 0,
  `valid_status`     int          NOT NULL DEFAULT 1,
  `trace_id`         varchar(255) DEFAULT NULL,
  `remark`           varchar(255) DEFAULT NULL,
  `data_version`     int          NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_channel_code` (`channel_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知渠道配置表';

INSERT INTO `sys_notify_channel` (`channel_code`, `channel_name`, `enabled`, `sort`) VALUES
('feishu',      '飞书',     0, 1),
('dingtalk',    '钉钉',     0, 2),
('wechat_work', '企业微信', 0, 3);

SET FOREIGN_KEY_CHECKS = 1;
