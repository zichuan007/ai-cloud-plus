-- =====================================================
-- AI Cloud Plus - RBAC 菜单数据重置与修复脚本 v1.3.0
-- 版本: v1.3.0
-- 说明: 清理混乱的菜单数据，重新构建标准菜单树及权限分配
-- =====================================================

-- 1. 清理现有菜单及权限关联数据
DELETE FROM `sys_role_menu`;
DELETE FROM `sys_menu` WHERE `id` > 1; -- 保留首页 ID=1，其余清空重建

-- 2. 插入标准菜单树结构
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `icon`, `path`, `component`, `permission`, `sort`, `visible`, `keep_alive`, `status`) VALUES
-- 一级菜单
(2, 0, '权限管理', 1, 'User', 'rbac', NULL, NULL, 1, 1, 1, 1),
(3, 0, '流程引擎', 1, 'Connection', 'workflow', NULL, NULL, 2, 1, 1, 1),
(4, 0, '系统管理', 1, 'Setting', 'system', NULL, NULL, 3, 1, 1, 1),
(5, 0, '微信公众号', 1, 'ChatDotRound', 'wechat-oa', NULL, NULL, 4, 1, 1, 1),

-- 权限管理子菜单
(10, 2, '用户管理', 2, 'UserFilled', 'users', 'rbac/users/index', 'user:list', 1, 1, 1, 1),
(11, 2, '角色管理', 2, 'Avatar', 'roles', 'rbac/roles/index', 'role:list', 2, 1, 1, 1),
(12, 2, '菜单管理', 2, 'Menu', 'menus', 'rbac/menus/index', 'menu:list', 3, 1, 1, 1),
(13, 2, '部门管理', 2, 'OfficeBuilding', 'departments', 'rbac/departments/index', 'dept:list', 4, 1, 1, 1),

-- 流程引擎子菜单
(20, 3, '流程定义', 2, 'Document', 'definitions', 'workflow/definitions/index', 'workflow:definition:list', 1, 1, 1, 1),
(21, 3, '流程实例', 2, 'List', 'instances', 'workflow/instances/index', 'workflow:instance:list', 2, 1, 1, 1),
(22, 3, '我的任务', 2, 'Tickets', 'tasks', NULL, 'workflow:task:list', 3, 1, 1, 1),
(220, 22, '待办任务', 2, NULL, 'todo', 'workflow/tasks/todo/index', 'workflow:task:todo', 1, 1, 1, 1),
(221, 22, '已办任务', 2, NULL, 'done', 'workflow/tasks/done/index', 'workflow:task:done', 2, 1, 1, 1),
(222, 22, '我发起的', 2, NULL, 'initiated', 'workflow/tasks/initiated/index', 'workflow:task:initiated', 3, 1, 1, 1),

-- 系统管理子菜单
(30, 4, '操作日志', 2, 'Document', 'operation-logs', 'system/operation-logs/index', 'system:log:list', 1, 1, 1, 1),
(31, 4, '系统配置', 2, 'Tools', 'settings', 'system/settings/index', 'system:setting:list', 2, 1, 1, 1),

-- 微信公众号子菜单
(40, 5, '素材管理', 2, 'Picture', 'materials', 'wechat-oa/materials/index', 'wechat:material:list', 1, 1, 1, 1),
(41, 5, '消息管理', 2, 'Message', 'messages', 'wechat-oa/messages/index', 'wechat:message:list', 2, 1, 1, 1),
(42, 5, '用户管理', 2, 'User', 'fans', 'wechat-oa/fans/index', 'wechat:fans:list', 3, 1, 1, 1),
(43, 5, '菜单配置', 2, 'Menu', 'menu-config', 'wechat-oa/menu-config/index', 'wechat:menu:config', 4, 1, 1, 1);

-- 3. 插入按钮权限 (Type=3)
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `path`, `permission`, `sort`, `status`) VALUES
-- 用户管理按钮
(100, 10, '新增用户', 3, NULL, 'user:add', 1, 1),
(101, 10, '编辑用户', 3, NULL, 'user:edit', 2, 1),
(102, 10, '删除用户', 3, NULL, 'user:delete', 3, 1),
(103, 10, '重置密码', 3, NULL, 'user:reset-pwd', 4, 1),
(104, 10, '分配角色', 3, NULL, 'user:assign-role', 5, 1),

-- 角色管理按钮
(110, 11, '新增角色', 3, NULL, 'role:add', 1, 1),
(111, 11, '编辑角色', 3, NULL, 'role:edit', 2, 1),
(112, 11, '删除角色', 3, NULL, 'role:delete', 3, 1),
(113, 11, '分配权限', 3, NULL, 'role:assign-perm', 4, 1),

-- 菜单管理按钮
(120, 12, '新增菜单', 3, NULL, 'menu:add', 1, 1),
(121, 12, '编辑菜单', 3, NULL, 'menu:edit', 2, 1),
(122, 12, '删除菜单', 3, NULL, 'menu:delete', 3, 1),

-- 部门管理按钮
(130, 13, '新增部门', 3, NULL, 'dept:add', 1, 1),
(131, 13, '编辑部门', 3, NULL, 'dept:edit', 2, 1),
(132, 13, '删除部门', 3, NULL, 'dept:delete', 3, 1),

-- 流程定义按钮
(200, 20, '部署流程', 3, NULL, 'workflow:definition:deploy', 1, 1),
(201, 20, '挂起流程', 3, NULL, 'workflow:definition:suspend', 2, 1),
(202, 20, '激活流程', 3, NULL, 'workflow:definition:activate', 3, 1),
(203, 20, '删除流程', 3, NULL, 'workflow:definition:delete', 4, 1),

-- 流程实例按钮
(210, 21, '查看实例', 3, NULL, 'workflow:instance:detail', 1, 1),
(211, 21, '终止实例', 3, NULL, 'workflow:instance:terminate', 2, 1),

-- 任务操作按钮
(2200, 220, '审批任务', 3, NULL, 'workflow:task:approve', 1, 1),
(2201, 220, '驳回任务', 3, NULL, 'workflow:task:reject', 2, 1),
(2202, 220, '转办任务', 3, NULL, 'workflow:task:transfer', 3, 1),

-- 微信公众号按钮
(400, 40, '上传素材', 3, NULL, 'wechat:material:upload', 1, 1),
(401, 40, '删除素材', 3, NULL, 'wechat:material:delete', 2, 1),
(410, 41, '发送消息', 3, NULL, 'wechat:message:send', 1, 1),
(411, 41, '查看消息', 3, NULL, 'wechat:message:view', 2, 1),
(420, 42, '同步粉丝', 3, NULL, 'wechat:fans:sync', 1, 1),
(430, 43, '保存菜单', 3, NULL, 'wechat:menu:save', 1, 1),
(431, 43, '发布菜单', 3, NULL, 'wechat:menu:publish', 2, 1);

-- 4. 重新分配角色菜单权限

-- 4.1 超级管理员 (Role 1): 拥有所有权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM `sys_menu` WHERE `delete_flag` = 0;

-- 4.2 其他角色 (Role 2,3,4,5): 仅保留 首页 + 流程引擎 相关权限
-- 包含 ID: 1(首页), 3(流程引擎), 20-22(子菜单), 220-222(任务子菜单), 200-203, 210-211, 2200-2202(按钮)
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.id, m.id
FROM sys_role r
CROSS JOIN sys_menu m
WHERE r.id IN (2, 3, 4, 5)
  AND m.id IN (
    1, -- 首页
    3, -- 流程引擎
    20, 21, 22, -- 流程定义/实例/我的任务
    220, 221, 222, -- 待办/已办/我发起的
    200, 201, 202, 203, -- 流程按钮
    210, 211, -- 实例按钮
    2200, 2201, 2202 -- 任务按钮
  );

-- 5. 验证结果
SELECT '菜单总数' AS item, COUNT(*) AS count FROM sys_menu WHERE delete_flag = 0
UNION ALL
SELECT '权限关联数', COUNT(*) FROM sys_role_menu;

SELECT '角色名称' AS role, COUNT(rm.menu_id) AS menu_count
FROM sys_role r
LEFT JOIN sys_role_menu rm ON r.id = rm.role_id
GROUP BY r.id, r.role_name;
