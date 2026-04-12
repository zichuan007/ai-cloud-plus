-- =====================================================
-- AI Cloud Plus - RBAC 数据库初始化脚本
-- 版本: v1.0.0
-- 说明: 包含表结构定义和初始数据
-- =====================================================

-- ----------------------------
-- 1. 部门表
-- ----------------------------
DROP TABLE IF EXISTS `sys_department`;
CREATE TABLE `sys_department` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `parent_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '上级部门 ID',
  `name` varchar(100) NOT NULL COMMENT '部门名称',
  `sort` int(11) NOT NULL DEFAULT '0' COMMENT '显示顺序',
  `leader` varchar(64) DEFAULT NULL COMMENT '负责人',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `status` int(11) NOT NULL DEFAULT '1' COMMENT '状态 (0-停用 1-正常)',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建用户 id',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建用户工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建用户名字',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新用户 id',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新用户工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新用户名字',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT '0' COMMENT '逻辑删除 (0-未删除 1-已删除)',
  `valid_status` int(11) NOT NULL DEFAULT '1' COMMENT '数据状态 (0-无效 1-有效)',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路 id',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- ----------------------------
-- 2. 用户表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `user_no` varchar(50) NOT NULL COMMENT '工号',
  `password` varchar(100) NOT NULL COMMENT '密码 (BCrypt 加密)',
  `nickname` varchar(50) NOT NULL COMMENT '姓名',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像 URL',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `gender` int(11) DEFAULT '0' COMMENT '性别 (0-未知 1-男 2-女)',
  `department_id` bigint(20) DEFAULT NULL COMMENT '部门 ID',
  `role_ids` varchar(255) DEFAULT NULL COMMENT '角色 ID 列表（逗号分隔）',
  `status` int(11) NOT NULL DEFAULT '1' COMMENT '状态 (0-禁用 1-正常)',
  `login_ip` varchar(50) DEFAULT NULL COMMENT '最后登录 IP',
  `login_date` timestamp NULL DEFAULT NULL COMMENT '最后登录时间',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建用户 id',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建用户工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建用户名字',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新用户 id',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新用户工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新用户名字',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT '0' COMMENT '逻辑删除 (0-未删除 1-已删除)',
  `valid_status` int(11) NOT NULL DEFAULT '1' COMMENT '数据状态 (0-无效 1-有效)',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路 id',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_user_no` (`user_no`),
  KEY `idx_department_id` (`department_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 3. 角色表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `data_scope` int(11) NOT NULL DEFAULT '3' COMMENT '数据权限 (1-全部 2-本部门及下级 3-本部门 4-仅本人 5-自定义)',
  `sort` int(11) NOT NULL DEFAULT '0' COMMENT '显示顺序',
  `status` int(11) NOT NULL DEFAULT '1' COMMENT '状态 (0-禁用 1-正常)',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建用户 id',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建用户工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建用户名字',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新用户 id',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新用户工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新用户名字',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT '0' COMMENT '逻辑删除 (0-未删除 1-已删除)',
  `valid_status` int(11) NOT NULL DEFAULT '1' COMMENT '数据状态 (0-无效 1-有效)',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路 id',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ----------------------------
-- 4. 菜单表
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `parent_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '上级菜单 ID',
  `name` varchar(50) NOT NULL COMMENT '菜单名称',
  `type` int(11) NOT NULL COMMENT '类型 (1-目录 2-菜单 3-按钮)',
  `icon` varchar(100) DEFAULT NULL COMMENT '图标',
  `path` varchar(200) DEFAULT NULL COMMENT '路由路径',
  `component` varchar(200) DEFAULT NULL COMMENT '组件路径',
  `permission` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `sort` int(11) NOT NULL DEFAULT '0' COMMENT '显示顺序',
  `visible` int(11) NOT NULL DEFAULT '1' COMMENT '是否显示 (0-隐藏 1-显示)',
  `keep_alive` int(11) NOT NULL DEFAULT '1' COMMENT '是否缓存 (0-否 1-是)',
  `status` int(11) NOT NULL DEFAULT '1' COMMENT '状态 (0-停用 1-正常)',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建用户 id',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建用户工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建用户名字',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新用户 id',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新用户工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新用户名字',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT '0' COMMENT '逻辑删除 (0-未删除 1-已删除)',
  `valid_status` int(11) NOT NULL DEFAULT '1' COMMENT '数据状态 (0-无效 1-有效)',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路 id',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ----------------------------
-- 5. 用户角色关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户 ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色 ID',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ----------------------------
-- 6. 角色菜单关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色 ID',
  `menu_id` bigint(20) NOT NULL COMMENT '菜单 ID',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- =====================================================
-- 初始化数据
-- =====================================================

-- ----------------------------
-- 1. 初始化部门数据
-- ----------------------------
INSERT INTO `sys_department` (`id`, `parent_id`, `name`, `sort`, `leader`, `phone`, `email`, `status`) VALUES
(1, 0, 'AI Cloud Plus 科技有限公司', 0, 'CEO', '13800000000', 'ceo@aicloudplus.com', 1),
(2, 1, '技术研发部', 1, '张三', '13800000001', 'tech@aicloudplus.com', 1),
(3, 1, '产品运营部', 2, '李四', '13800000002', 'product@aicloudplus.com', 1),
(4, 1, '市场营销部', 3, '王五', '13800000003', 'marketing@aicloudplus.com', 1),
(5, 2, '前端开发组', 1, '赵六', '13800000004', 'frontend@aicloudplus.com', 1),
(6, 2, '后端开发组', 2, '钱七', '13800000005', 'backend@aicloudplus.com', 1),
(7, 2, '测试组', 3, '孙八', '13800000006', 'qa@aicloudplus.com', 1),
(8, 3, '产品策划组', 1, '周九', '13800000007', 'pm@aicloudplus.com', 1),
(9, 3, '用户运营组', 2, '吴十', '13800000008', 'ops@aicloudplus.com', 1);

-- ----------------------------
-- 2. 初始化用户数据 (密码均为 admin123, BCrypt 加密)
-- ----------------------------
INSERT INTO `sys_user` (`id`, `username`, `user_no`, `password`, `nickname`, `email`, `phone`, `department_id`, `status`) VALUES
(1, 'admin', 'EMP2026040001', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 'admin@aicloudplus.com', '13800000000', 1, 1),
(2, 'zhangsan', 'EMP2026040002', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张三', 'zhangsan@aicloudplus.com', '13800000001', 2, 1),
(3, 'lisi', 'EMP2026040003', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李四', 'lisi@aicloudplus.com', '13800000002', 3, 1),
(4, 'wangwu', 'EMP2026040004', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '王五', 'wangwu@aicloudplus.com', '13800000003', 4, 1),
(5, 'zhaoliu', 'EMP2026040005', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '赵六', 'zhaoliu@aicloudplus.com', '13800000004', 5, 1),
(6, 'qianqi', 'EMP2026040006', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '钱七', 'qianqi@aicloudplus.com', '13800000005', 6, 1);

-- ----------------------------
-- 3. 初始化角色数据
-- ----------------------------
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `data_scope`, `sort`, `status`, `remark`) VALUES
(1, '超级管理员', 'super_admin', 1, 0, 1, '拥有系统所有权限'),
(2, '系统管理员', 'admin', 1, 1, 1, '系统管理权限'),
(3, '部门经理', 'dept_manager', 2, 2, 1, '本部门及下级数据权限'),
(4, '普通员工', 'employee', 4, 3, 1, '仅本人数据权限'),
(5, '流程审批人', 'workflow_approver', 3, 4, 1, '流程审批权限');

-- ----------------------------
-- 4. 初始化菜单数据
-- ----------------------------
-- 一级菜单
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `icon`, `path`, `component`, `permission`, `sort`, `visible`, `keep_alive`, `status`) VALUES
(1, 0, '首页', 2, 'HomeFilled', 'dashboard', 'dashboard/index', NULL, 0, 1, 1, 1),
(2, 0, '权限管理', 1, 'User', 'rbac', NULL, NULL, 1, 1, 1, 1),
(3, 0, '流程引擎', 1, 'Connection', 'workflow', NULL, NULL, 2, 1, 1, 1),
(4, 0, '系统管理', 1, 'Setting', 'system', NULL, NULL, 3, 1, 1, 1);

-- 权限管理子菜单
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `icon`, `path`, `component`, `permission`, `sort`, `visible`, `keep_alive`, `status`) VALUES
(10, 2, '用户管理', 2, 'UserFilled', 'users', 'rbac/users/index', 'user:list', 1, 1, 1, 1),
(11, 2, '角色管理', 2, 'Avatar', 'roles', 'rbac/roles/index', 'role:list', 2, 1, 1, 1),
(12, 2, '菜单管理', 2, 'Menu', 'menus', 'rbac/menus/index', 'menu:list', 3, 1, 1, 1),
(13, 2, '部门管理', 2, 'OfficeBuilding', 'departments', 'rbac/departments/index', 'dept:list', 4, 1, 1, 1);

-- 用户管理按钮权限
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `path`, `permission`, `sort`, `status`) VALUES
(100, 10, '新增用户', 3, NULL, 'user:add', 1, 1),
(101, 10, '编辑用户', 3, NULL, 'user:edit', 2, 1),
(102, 10, '删除用户', 3, NULL, 'user:delete', 3, 1),
(103, 10, '重置密码', 3, NULL, 'user:reset-pwd', 4, 1),
(104, 10, '分配角色', 3, NULL, 'user:assign-role', 5, 1);

-- 角色管理按钮权限
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `path`, `permission`, `sort`, `status`) VALUES
(110, 11, '新增角色', 3, NULL, 'role:add', 1, 1),
(111, 11, '编辑角色', 3, NULL, 'role:edit', 2, 1),
(112, 11, '删除角色', 3, NULL, 'role:delete', 3, 1),
(113, 11, '分配权限', 3, NULL, 'role:assign-perm', 4, 1);

-- 菜单管理按钮权限
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `path`, `permission`, `sort`, `status`) VALUES
(120, 12, '新增菜单', 3, NULL, 'menu:add', 1, 1),
(121, 12, '编辑菜单', 3, NULL, 'menu:edit', 2, 1),
(122, 12, '删除菜单', 3, NULL, 'menu:delete', 3, 1);

-- 部门管理按钮权限
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `path`, `permission`, `sort`, `status`) VALUES
(130, 13, '新增部门', 3, NULL, 'dept:add', 1, 1),
(131, 13, '编辑部门', 3, NULL, 'dept:edit', 2, 1),
(132, 13, '删除部门', 3, NULL, 'dept:delete', 3, 1);

-- 流程引擎子菜单
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `icon`, `path`, `component`, `permission`, `sort`, `visible`, `keep_alive`, `status`) VALUES
(20, 3, '流程定义', 2, 'Document', 'definitions', 'workflow/definitions/index', 'workflow:definition:list', 1, 1, 1, 1),
(21, 3, '流程实例', 2, 'List', 'instances', 'workflow/instances/index', 'workflow:instance:list', 2, 1, 1, 1),
(22, 3, '我的任务', 2, 'Tickets', 'tasks', NULL, 'workflow:task:list', 3, 1, 1, 1);

-- 我的任务子菜单
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `permission`, `sort`, `visible`, `keep_alive`, `status`) VALUES
(220, 22, '待办任务', 2, 'todo', 'workflow/tasks/todo/index', 'workflow:task:todo', 1, 1, 1, 1),
(221, 22, '已办任务', 2, 'done', 'workflow/tasks/done/index', 'workflow:task:done', 2, 1, 1, 1),
(222, 22, '我发起的', 2, 'initiated', 'workflow/tasks/initiated/index', 'workflow:task:initiated', 3, 1, 1, 1);

-- 流程引擎按钮权限
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `path`, `permission`, `sort`, `status`) VALUES
(200, 20, '部署流程', 3, NULL, 'workflow:definition:deploy', 1, 1),
(201, 20, '挂起流程', 3, NULL, 'workflow:definition:suspend', 2, 1),
(202, 20, '激活流程', 3, NULL, 'workflow:definition:activate', 3, 1),
(203, 20, '删除流程', 3, NULL, 'workflow:definition:delete', 4, 1),
(210, 21, '查看实例', 3, NULL, 'workflow:instance:detail', 1, 1),
(211, 21, '终止实例', 3, NULL, 'workflow:instance:terminate', 2, 1),
(2200, 220, '审批任务', 3, NULL, 'workflow:task:approve', 1, 1),
(2201, 220, '驳回任务', 3, NULL, 'workflow:task:reject', 2, 1),
(2202, 220, '转办任务', 3, NULL, 'workflow:task:transfer', 3, 1);

-- 系统管理子菜单
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `icon`, `path`, `component`, `permission`, `sort`, `visible`, `keep_alive`, `status`) VALUES
(30, 4, '操作日志', 2, 'Document', 'operation-logs', 'system/operation-logs/index', 'system:log:list', 1, 1, 1, 1),
(31, 4, '系统配置', 2, 'Tools', 'settings', 'system/settings/index', 'system:setting:list', 2, 1, 1, 1);

-- ----------------------------
-- 5. 初始化用户角色关联数据
-- ----------------------------
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),  -- admin -> 超级管理员
(2, 2),  -- zhangsan -> 系统管理员
(3, 3),  -- lisi -> 部门经理
(4, 3),  -- wangwu -> 部门经理
(5, 4),  -- zhaoliu -> 普通员工
(6, 4);  -- qianqi -> 普通员工

-- ----------------------------
-- 6. 初始化角色菜单关联数据 (超级管理员拥有所有权限)
-- ----------------------------
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM `sys_menu` WHERE `delete_flag` = 0;

-- 系统管理员权限 (除系统管理外全部)
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 2, id FROM `sys_menu` WHERE `delete_flag` = 0 AND id NOT IN (30, 31);

-- 部门经理权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(3, 1),   -- 首页
(3, 2),   -- 权限管理
(3, 10),  -- 用户管理 (仅查看)
(3, 11),  -- 角色管理 (仅查看)
(3, 12),  -- 菜单管理 (仅查看)
(3, 13),  -- 部门管理
(3, 30),  -- 操作日志
(3, 20),  -- 流程定义
(3, 21),  -- 流程实例
(3, 22),  -- 我的任务
(3, 220), -- 待办任务
(3, 221), -- 已办任务
(3, 222); -- 我发起的

-- 普通员工权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(4, 1),   -- 首页
(4, 22),  -- 我的任务
(4, 220), -- 待办任务
(4, 221), -- 已办任务
(4, 222); -- 我发起的

-- 流程审批人权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(5, 1),   -- 首页
(5, 20),  -- 流程定义
(5, 21),  -- 流程实例
(5, 22),  -- 我的任务
(5, 220), -- 待办任务
(5, 221), -- 已办任务
(5, 222), -- 我发起的
(5, 2200),-- 审批任务
(5, 2201),-- 驳回任务
(5, 2202);-- 转办任务

-- =====================================================
-- 初始化完成
-- =====================================================

-- 验证数据
SELECT '部门数据' AS table_name, COUNT(*) AS count FROM sys_department WHERE delete_flag = 0
UNION ALL
SELECT '用户数据', COUNT(*) FROM sys_user WHERE delete_flag = 0
UNION ALL
SELECT '角色数据', COUNT(*) FROM sys_role WHERE delete_flag = 0
UNION ALL
SELECT '菜单数据', COUNT(*) FROM sys_menu WHERE delete_flag = 0
UNION ALL
SELECT '用户角色关联', COUNT(*) FROM sys_user_role
UNION ALL
SELECT '角色菜单关联', COUNT(*) FROM sys_role_menu;
