-- =====================================================
-- AI Cloud Plus - 补全缺失菜单脚本 v1.4.0
-- 版本: v1.4.0
-- 说明: 根据前端实际 Vue 视图文件，补全所有缺失菜单
-- =====================================================

-- 1. 补全流程引擎缺失菜单 (parent_id=3)
INSERT IGNORE INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `icon`, `path`, `component`, `permission`, `sort`, `visible`, `keep_alive`, `status`) VALUES
(23, 3, '审批组管理', 2, 'User', 'approval-groups', 'workflow/approval-groups/index', 'workflow:group:list', 4, 1, 1, 1),
(24, 3, '流程模型', 2, 'EditPen', 'models', 'workflow/models/index', 'workflow:model:list', 5, 1, 1, 1),
(25, 3, '流程监控', 2, 'Monitor', 'monitor', 'workflow/monitor/index', 'workflow:monitor:list', 6, 1, 1, 1),
(26, 3, '数据大屏', 2, 'DataAnalysis', 'dashboard', 'workflow/statistics/index', 'workflow:dashboard:view', 7, 1, 1, 1),
(27, 3, '发起流程', 2, 'Plus', 'start', 'workflow/start-process/index', 'workflow:start:process', 8, 1, 1, 1),
(28, 3, '流程模拟', 2, 'Cpu', 'simulation', 'workflow/simulation/index', 'workflow:simulation:run', 9, 1, 1, 1),
(29, 3, '实例详情', 2, 'View', 'instance-detail', 'workflow/instance-detail/index', 'workflow:instance:detail', 10, 1, 1, 1),
(32, 3, '引擎健康', 2, 'FirstAidKit', 'health', 'workflow/engine-health/index', 'workflow:health:view', 11, 1, 1, 1),
(33, 3, '通知配置', 2, 'Bell', 'notification', 'workflow/notification-config/index', 'workflow:notification:config', 12, 1, 1, 1),
(34, 3, '版本对比', 2, 'ScaleToOriginal', 'version-compare', 'workflow/version-compare/index', 'workflow:version:compare', 13, 1, 1, 1);

-- 2. 补全微信公众号缺失菜单 (parent_id=5)
INSERT IGNORE INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `icon`, `path`, `component`, `permission`, `sort`, `visible`, `keep_alive`, `status`) VALUES
(44, 5, '账号管理', 2, 'Setting', 'accounts', 'wechat-oa/accounts/index', 'wechat:account:list', 5, 1, 1, 1),
(45, 5, '图文管理', 2, 'Document', 'articles', 'wechat-oa/articles/index', 'wechat:article:list', 6, 1, 1, 1),
(46, 5, '自动回复', 2, 'ChatLineRound', 'auto-reply', 'wechat-oa/auto-reply/index', 'wechat:autoreply:config', 7, 1, 1, 1),
(47, 5, '标签管理', 2, 'PriceTag', 'tags', 'wechat-oa/tags/index', 'wechat:tag:list', 8, 1, 1, 1),
(48, 5, '数据概览', 2, 'DataLine', 'wechat-dashboard', 'wechat-oa/dashboard/index', 'wechat:dashboard:view', 9, 1, 1, 1),
(49, 5, '菜单管理', 2, 'Menu', 'wechat-menus', 'wechat-oa/menus/index', 'wechat:menu:list', 10, 1, 1, 1);

-- 3. 补全缺失的按钮权限
INSERT IGNORE INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `path`, `permission`, `sort`, `status`) VALUES
-- 审批组管理按钮
(230, 23, '新增审批组', 3, NULL, 'workflow:group:add', 1, 1),
(231, 23, '编辑审批组', 3, NULL, 'workflow:group:edit', 2, 1),
(232, 23, '删除审批组', 3, NULL, 'workflow:group:delete', 3, 1),
(233, 23, '配置成员', 3, NULL, 'workflow:group:member', 4, 1),

-- 流程模型按钮
(240, 24, '新建模型', 3, NULL, 'workflow:model:add', 1, 1),
(241, 24, '编辑模型', 3, NULL, 'workflow:model:edit', 2, 1),
(242, 24, '删除模型', 3, NULL, 'workflow:model:delete', 3, 1),
(243, 24, '部署模型', 3, NULL, 'workflow:model:deploy', 4, 1),

-- 流程监控按钮
(250, 25, '查看监控', 3, NULL, 'workflow:monitor:view', 1, 1),
(251, 25, '导出报表', 3, NULL, 'workflow:monitor:export', 2, 1),

-- 数据大屏按钮
(260, 26, '查看大屏', 3, NULL, 'workflow:dashboard:view', 1, 1),

-- 发起流程按钮
(270, 27, '发起流程', 3, NULL, 'workflow:start:process', 1, 1),

-- 流程模拟按钮
(280, 28, '运行模拟', 3, NULL, 'workflow:simulation:run', 1, 1),

-- 实例详情按钮
(290, 29, '查看详情', 3, NULL, 'workflow:instance:detail', 1, 1),
(291, 29, '查看流程图', 3, NULL, 'workflow:instance:diagram', 2, 1),

-- 引擎健康按钮
(320, 32, '查看健康', 3, NULL, 'workflow:health:view', 1, 1),

-- 通知配置按钮
(330, 33, '配置通知', 3, NULL, 'workflow:notification:config', 1, 1),
(331, 33, '测试通知', 3, NULL, 'workflow:notification:test', 2, 1),

-- 版本对比按钮
(340, 34, '对比版本', 3, NULL, 'workflow:version:compare', 1, 1),

-- 微信公众号按钮
(440, 44, '配置账号', 3, NULL, 'wechat:account:config', 1, 1),
(450, 45, '新建图文', 3, NULL, 'wechat:article:add', 1, 1),
(451, 45, '编辑图文', 3, NULL, 'wechat:article:edit', 2, 1),
(452, 45, '删除图文', 3, NULL, 'wechat:article:delete', 3, 1),
(453, 45, '发布图文', 3, NULL, 'wechat:article:publish', 4, 1),
(460, 46, '配置回复', 3, NULL, 'wechat:autoreply:config', 1, 1),
(470, 47, '新增标签', 3, NULL, 'wechat:tag:add', 1, 1),
(471, 47, '删除标签', 3, NULL, 'wechat:tag:delete', 2, 1),
(480, 48, '查看数据', 3, NULL, 'wechat:dashboard:view', 1, 1),
(490, 49, '同步菜单', 3, NULL, 'wechat:menu:sync', 1, 1),
(491, 49, '发布菜单', 3, NULL, 'wechat:menu:publish', 2, 1);

-- 4. 更新超级管理员权限（自动包含新菜单）
-- 先清理旧的权限关联，再重新分配
DELETE FROM `sys_role_menu` WHERE `role_id` = 1;
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM `sys_menu` WHERE `delete_flag` = 0;

-- 5. 验证结果
SELECT '菜单统计' AS item, COUNT(*) AS count FROM sys_menu WHERE delete_flag = 0
UNION ALL
SELECT '目录', COUNT(*) FROM sys_menu WHERE type = 1 AND delete_flag = 0
UNION ALL
SELECT '菜单', COUNT(*) FROM sys_menu WHERE type = 2 AND delete_flag = 0
UNION ALL
SELECT '按钮', COUNT(*) FROM sys_menu WHERE type = 3 AND delete_flag = 0
UNION ALL
SELECT '超管权限', COUNT(*) FROM sys_role_menu WHERE role_id = 1;

-- 查看完整菜单树
SELECT 
    CONCAT(CASE 
        WHEN parent_id = 0 THEN '├─ '
        ELSE '│  └─ '
    END, name) AS menu_tree,
    type,
    path,
    component
FROM sys_menu 
WHERE type IN (1,2) AND delete_flag = 0 
ORDER BY parent_id, sort, id;
