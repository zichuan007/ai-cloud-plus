-- 初始化菜单和权限数据

SET NAMES utf8mb4;

-- =============================================
-- 1. 菜单数据初始化
-- =============================================

-- 清空旧数据（可选）
-- DELETE FROM sys_role_menu;
-- DELETE FROM sys_user_role;
-- DELETE FROM sys_role;
-- DELETE FROM sys_menu;

-- 权限管理目录 (id=2)
INSERT INTO sys_menu (id, name, parent_id, type, path, component, permission, icon, sort, visible, keep_alive, status) VALUES
(2, '权限管理', 0, 1, 'rbac', NULL, NULL, 'User', 1, 1, 1, 1)
ON DUPLICATE KEY UPDATE name=name;

-- 权限管理子菜单
INSERT INTO sys_menu (id, name, parent_id, type, path, component, permission, icon, sort, visible, keep_alive, status) VALUES
(10, '用户管理', 2, 2, 'users', 'rbac/users/index', 'user:list', 'UserFilled', 1, 1, 1, 1),
(11, '角色管理', 2, 2, 'roles', 'rbac/roles/index', 'role:list', 'Avatar', 2, 1, 1, 1),
(12, '菜单管理', 2, 2, 'menus', 'rbac/menus/index', 'menu:list', 'Menu', 3, 1, 1, 1),
(13, '部门管理', 2, 2, 'departments', 'rbac/departments/index', 'dept:list', 'OfficeBuilding', 4, 1, 1, 1)
ON DUPLICATE KEY UPDATE name=name;

-- 流程引擎目录 (id=3)
INSERT INTO sys_menu (id, name, parent_id, type, path, component, permission, icon, sort, visible, keep_alive, status) VALUES
(3, '流程引擎', 0, 1, 'workflow', NULL, NULL, 'Connection', 2, 1, 1, 1)
ON DUPLICATE KEY UPDATE name=name;

-- 流程引擎子菜单
INSERT INTO sys_menu (id, name, parent_id, type, path, component, permission, icon, sort, visible, keep_alive, status) VALUES
(20, '流程定义', 3, 2, 'definitions', 'workflow/definitions/index', 'workflow:definition:list', 'Document', 1, 1, 1, 1),
(21, '流程实例', 3, 2, 'instances', 'workflow/instances/index', 'workflow:instance:list', 'List', 2, 1, 1, 1),
(24, '流程模型', 3, 2, 'models', 'workflow/models/index', 'workflow:model:list', 'EditPen', 5, 1, 1, 1)
ON DUPLICATE KEY UPDATE name=name;

-- 系统管理目录 (id=4)
INSERT INTO sys_menu (id, name, parent_id, type, path, component, permission, icon, sort, visible, keep_alive, status) VALUES
(4, '系统管理', 0, 1, 'system', NULL, NULL, 'Setting', 3, 1, 1, 1)
ON DUPLICATE KEY UPDATE name=name;

-- 系统管理子菜单
INSERT INTO sys_menu (id, name, parent_id, type, path, component, permission, icon, sort, visible, keep_alive, status) VALUES
(30, '操作日志', 4, 2, 'operation-logs', 'system/operation-logs/index', 'system:log:list', 'Document', 1, 1, 1, 1),
(31, '系统配置', 4, 2, 'settings', 'system/settings/index', 'system:setting:list', 'Tools', 2, 1, 1, 1)
ON DUPLICATE KEY UPDATE name=name;

-- 微信公众号目录 (id=5)
INSERT INTO sys_menu (id, name, parent_id, type, path, component, permission, icon, sort, visible, keep_alive, status) VALUES
(5, '微信公众号', 0, 1, 'wechat-oa', NULL, NULL, 'ChatDotRound', 4, 1, 1, 1)
ON DUPLICATE KEY UPDATE name=name;

-- 微信公众号子菜单
INSERT INTO sys_menu (id, name, parent_id, type, path, component, permission, icon, sort, visible, keep_alive, status) VALUES
(40, '素材管理', 5, 2, 'materials', 'wechat-oa/materials/index', 'wechat:material:list', 'Picture', 1, 1, 1, 1),
(41, '消息管理', 5, 2, 'messages', 'wechat-oa/messages/index', 'wechat:message:list', 'Message', 2, 1, 1, 1),
(45, '图文管理', 5, 2, 'articles', 'wechat-oa/articles/index', 'wechat:article:list', 'Document', 6, 1, 1, 1)
ON DUPLICATE KEY UPDATE name=name;

-- =============================================
-- 2. 角色初始化
-- =============================================
INSERT INTO sys_role (id, role_name, role_code, data_scope, sort, status) VALUES
(1, '管理员', 'admin', 3, 1, 1)
ON DUPLICATE KEY UPDATE role_name=role_name;

-- =============================================
-- 3. ��户关联角色
-- =============================================
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1)
ON DUPLICATE KEY UPDATE user_id=user_id;

-- =============================================
-- 4. 角色关联菜单
-- =============================================
INSERT INTO sys_role_menu (role_id, menu_id) VALUES 
(1, 2), (1, 10), (1, 11), (1, 12), (1, 13),
(1, 3), (1, 20), (1, 21), (1, 24),
(1, 4), (1, 30), (1, 31),
(1, 5), (1, 40), (1, 41), (1, 45)
ON DUPLICATE KEY UPDATE role_id=role_id;

-- =============================================
-- 5. 验证结果
-- =============================================
SELECT '=== 角色数据 ===' AS info;
SELECT * FROM sys_role;

SELECT '=== 用户角色关联 ===' AS info;
SELECT ur.user_id, ur.role_id FROM sys_user_role ur;

SELECT '=== 角色菜单关联 ===' AS info;
SELECT rm.role_id, rm.menu_id, m.name, m.type 
FROM sys_role_menu rm 
LEFT JOIN sys_menu m ON rm.menu_id = m.id
WHERE rm.role_id = 1;

SELECT '=== 菜单数据 ===' AS info;
SELECT id, name, parent_id, type, path FROM sys_menu ORDER BY id;