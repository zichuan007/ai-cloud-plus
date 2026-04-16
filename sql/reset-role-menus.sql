-- 重新生成角色菜单关系及用户角色配置

SET NAMES utf8mb4;

-- =============================================
-- 1. 清空旧数据
-- =============================================
DELETE FROM sys_role_menu;
DELETE FROM sys_user_role;

-- =============================================
-- 2. 超级管理员 (role_id=1) - 所有菜单
-- =============================================
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE valid_status = 1 AND delete_flag = 0;

-- =============================================
-- 3. 系统管理员 (role_id=2) - 所有菜单
-- =============================================
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 2, id FROM sys_menu WHERE valid_status = 1 AND delete_flag = 0;

-- =============================================
-- 4. 流程审批人 (role_id=5) - 仅流程引擎(id=3)及所有子孙菜单
-- =============================================
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT 5, m.id 
FROM sys_menu m
WHERE m.valid_status = 1 AND m.delete_flag = 0
  AND (
    m.id = 3                                    -- 流程引擎目录
    OR m.parent_id = 3                          -- 直接子菜单
    OR m.parent_id IN (                         -- 孙子菜单（如待办任务220）
        SELECT id FROM (
            SELECT id FROM sys_menu WHERE parent_id = 3
        ) AS children
    )
    OR m.parent_id IN (                         -- 曾孙按钮（如审批任务2200）
        SELECT id FROM (
            SELECT id FROM sys_menu 
            WHERE parent_id IN (
                SELECT id FROM (
                    SELECT id FROM sys_menu WHERE parent_id = 3
                ) AS grandchildren
            )
        ) AS great_grandchildren
    )
  );

-- =============================================
-- 5. 用户关联角色
-- =============================================
-- admin (id=1) -> 超级管理员 (role_id=1)
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- zhangsan (id=2) -> 系统管理员 (role_id=2)
INSERT INTO sys_user_role (user_id, role_id) VALUES (2, 2);

-- 其他所有用户 (id>2) -> 流程审批人 (role_id=5)
INSERT INTO sys_user_role (user_id, role_id)
SELECT id, 5 FROM sys_user 
WHERE id > 2 AND valid_status = 1 AND delete_flag = 0;

-- =============================================
-- 6. 验证
-- =============================================
SELECT '=== 角色菜单数量 ===' AS info;
SELECT r.role_name, COUNT(rm.menu_id) AS menu_count
FROM sys_role r
LEFT JOIN sys_role_menu rm ON r.id = rm.role_id
GROUP BY r.id, r.role_name;

SELECT '=== 用户角色分配 ===' AS info;
SELECT u.id, u.username, u.nickname, r.role_name
FROM sys_user u
LEFT JOIN sys_user_role ur ON u.id = ur.user_id
LEFT JOIN sys_role r ON ur.role_id = r.id
WHERE u.valid_status = 1 AND u.delete_flag = 0
ORDER BY u.id;

SELECT '=== 流程审批人菜单详情 ===' AS info;
SELECT rm.menu_id, m.name, m.type, m.parent_id, m.permission
FROM sys_role_menu rm
LEFT JOIN sys_menu m ON rm.menu_id = m.id
WHERE rm.role_id = 5
ORDER BY m.parent_id, m.sort;
