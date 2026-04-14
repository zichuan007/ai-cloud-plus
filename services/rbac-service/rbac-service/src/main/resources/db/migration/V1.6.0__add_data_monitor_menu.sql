-- 添加数据监听菜单
INSERT IGNORE INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `icon`, `path`, `component`, `permission`, `sort`, `visible`, `keep_alive`, `status`) VALUES
(35, 3, '数据监听', 2, 'View', 'data-monitor', 'workflow/data-monitor/index', 'workflow:monitor:data', 14, 1, 1, 1);

-- 给超级管理员授权
INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (1, 35);
