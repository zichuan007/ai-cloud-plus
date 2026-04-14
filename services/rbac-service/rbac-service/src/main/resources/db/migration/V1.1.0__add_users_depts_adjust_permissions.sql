-- =====================================================
-- AI Cloud Plus - RBAC 增量数据脚本 v1.1.0
-- 版本: v1.1.0
-- 说明: 批量插入部门、人员数据，调整菜单权限
-- 执行前请确保已执行 V1.0.0 初始化脚本
-- =====================================================

-- =====================================================
-- 1. 批量插入部门数据
-- =====================================================

-- 技术研发部新增子部门
INSERT IGNORE INTO `sys_department` (`id`, `parent_id`, `name`, `sort`, `leader`, `phone`, `email`, `status`) VALUES
(10, 2, '运维组', 4, '郑十一', '13800000009', 'ops@aicloudplus.com', 1),
(11, 2, '架构组', 5, '陈十二', '13800000010', 'arch@aicloudplus.com', 1);

-- 产品运营部新增子部门
INSERT IGNORE INTO `sys_department` (`id`, `parent_id`, `name`, `sort`, `leader`, `phone`, `email`, `status`) VALUES
(12, 3, '数据分析组', 3, '冯十三', '13800000011', 'data@aicloudplus.com', 1);

-- 市场营销部新增子部门
INSERT IGNORE INTO `sys_department` (`id`, `parent_id`, `name`, `sort`, `leader`, `phone`, `email`, `status`) VALUES
(13, 4, '品牌推广组', 1, '卫十四', '13800000012', 'brand@aicloudplus.com', 1),
(14, 4, '渠道合作组', 2, '蒋十五', '13800000013', 'channel@aicloudplus.com', 1);

-- 新增一级部门
INSERT IGNORE INTO `sys_department` (`id`, `parent_id`, `name`, `sort`, `leader`, `phone`, `email`, `status`) VALUES
(15, 1, '人力资源部', 4, '沈十六', '13800000014', 'hr@aicloudplus.com', 1),
(16, 1, '财务部', 5, '韩十七', '13800000015', 'finance@aicloudplus.com', 1),
(17, 1, '行政部', 6, '杨十八', '13800000016', 'admin@aicloudplus.com', 1);

-- 人力资源部子部门
INSERT IGNORE INTO `sys_department` (`id`, `parent_id`, `name`, `sort`, `leader`, `phone`, `email`, `status`) VALUES
(18, 15, '招聘组', 1, '朱十九', '13800000017', 'recruit@aicloudplus.com', 1),
(19, 15, '培训组', 2, '秦二十', '13800000018', 'training@aicloudplus.com', 1);

-- =====================================================
-- 2. 批量插入用户数据 (密码均为 admin123)
-- =====================================================

-- 技术研发部用户
INSERT IGNORE INTO `sys_user` (`id`, `username`, `user_no`, `password`, `nickname`, `email`, `phone`, `gender`, `department_id`, `status`) VALUES
(7, 'sunba', 'EMP2026040007', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '孙八', 'sunba@aicloudplus.com', '13800000006', 1, 7, 1),
(8, 'zhengshiyi', 'EMP2026040008', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '郑十一', 'zhengshiyi@aicloudplus.com', '13800000009', 1, 10, 1),
(9, 'chenshier', 'EMP2026040009', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '陈十二', 'chenshier@aicloudplus.com', '13800000010', 1, 11, 1),
(10, 'dev01', 'EMP2026040010', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '刘开发', 'dev01@aicloudplus.com', '13800100001', 1, 5, 1),
(11, 'dev02', 'EMP2026040011', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '黄代码', 'dev02@aicloudplus.com', '13800100002', 2, 5, 1),
(12, 'dev03', 'EMP2026040012', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '林后端', 'dev03@aicloudplus.com', '13800100003', 1, 6, 1),
(13, 'dev04', 'EMP2026040013', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '何全栈', 'dev04@aicloudplus.com', '13800100004', 2, 6, 1),
(14, 'qa01', 'EMP2026040014', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '罗测试', 'qa01@aicloudplus.com', '13800100005', 1, 7, 1),
(15, 'qa02', 'EMP2026040015', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '高质检', 'qa02@aicloudplus.com', '13800100006', 2, 7, 1),
(16, 'ops01', 'EMP2026040016', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '马运维', 'ops01@aicloudplus.com', '13800100007', 1, 10, 1),
(17, 'arch01', 'EMP2026040017', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '宋架构', 'arch01@aicloudplus.com', '13800100008', 1, 11, 1);

-- 产品运营部用户
INSERT IGNORE INTO `sys_user` (`id`, `username`, `user_no`, `password`, `nickname`, `email`, `phone`, `gender`, `department_id`, `status`) VALUES
(18, 'zhoujiu', 'EMP2026040018', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '周九', 'zhoujiu@aicloudplus.com', '13800000007', 1, 8, 1),
(19, 'wushi', 'EMP2026040019', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '吴十', 'wushi@aicloudplus.com', '13800000008', 2, 9, 1),
(20, 'fengshisan', 'EMP2026040020', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '冯十三', 'fengshisan@aicloudplus.com', '13800000011', 1, 12, 1),
(21, 'pm01', 'EMP2026040021', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '丁产品', 'pm01@aicloudplus.com', '13800100009', 2, 8, 1),
(22, 'ops02', 'EMP2026040022', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '许运营', 'ops02@aicloudplus.com', '13800100010', 1, 9, 1),
(23, 'data01', 'EMP2026040023', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '曹数据', 'data01@aicloudplus.com', '13800100011', 1, 12, 1);

-- 市场营销部用户
INSERT IGNORE INTO `sys_user` (`id`, `username`, `user_no`, `password`, `nickname`, `email`, `phone`, `gender`, `department_id`, `status`) VALUES
(24, 'weishisi', 'EMP2026040024', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '卫十四', 'weishisi@aicloudplus.com', '13800000012', 1, 13, 1),
(25, 'jiangshiwu', 'EMP2026040025', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '蒋十五', 'jiangshiwu@aicloudplus.com', '13800000013', 2, 14, 1),
(26, 'mkt01', 'EMP2026040026', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '沈市场', 'mkt01@aicloudplus.com', '13800100012', 1, 13, 1),
(27, 'mkt02', 'EMP2026040027', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '韩推广', 'mkt02@aicloudplus.com', '13800100013', 2, 14, 1);

-- 人力资源部用户
INSERT IGNORE INTO `sys_user` (`id`, `username`, `user_no`, `password`, `nickname`, `email`, `phone`, `gender`, `department_id`, `status`) VALUES
(28, 'shenshiliu', 'EMP2026040028', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '沈十六', 'shenshiliu@aicloudplus.com', '13800000014', 1, 15, 1),
(29, 'zhushijiu', 'EMP2026040029', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '朱十九', 'zhushijiu@aicloudplus.com', '13800000017', 2, 18, 1),
(30, 'qinershi', 'EMP2026040030', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '秦二十', 'qinershi@aicloudplus.com', '13800000018', 1, 19, 1),
(31, 'hr01', 'EMP2026040031', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '尤人事', 'hr01@aicloudplus.com', '13800100014', 2, 18, 1),
(32, 'hr02', 'EMP2026040032', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '施培训', 'hr02@aicloudplus.com', '13800100015', 1, 19, 1);

-- 财务部用户
INSERT IGNORE INTO `sys_user` (`id`, `username`, `user_no`, `password`, `nickname`, `email`, `phone`, `gender`, `department_id`, `status`) VALUES
(33, 'hanshiqi', 'EMP2026040033', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '韩十七', 'hanshiqi@aicloudplus.com', '13800000015', 1, 16, 1),
(34, 'fin01', 'EMP2026040034', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张财务', 'fin01@aicloudplus.com', '13800100016', 2, 16, 1),
(35, 'fin02', 'EMP2026040035', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '孔会计', 'fin02@aicloudplus.com', '13800100017', 1, 16, 1);

-- 行政部用户
INSERT IGNORE INTO `sys_user` (`id`, `username`, `user_no`, `password`, `nickname`, `email`, `phone`, `gender`, `department_id`, `status`) VALUES
(36, 'yangshiba', 'EMP2026040036', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '杨十八', 'yangshiba@aicloudplus.com', '13800000016', 2, 17, 1),
(37, 'admin01', 'EMP2026040037', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '严行政', 'admin01@aicloudplus.com', '13800100018', 1, 17, 1);

-- =====================================================
-- 3. 添加微信公众号菜单
-- =====================================================

-- 微信公众号一级菜单
INSERT IGNORE INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `icon`, `path`, `component`, `permission`, `sort`, `visible`, `keep_alive`, `status`) VALUES
(5, 0, '微信公众号', 1, 'ChatDotRound', 'wechat-oa', NULL, NULL, 4, 1, 1, 1);

-- 微信公众号子菜单
INSERT IGNORE INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `icon`, `path`, `component`, `permission`, `sort`, `visible`, `keep_alive`, `status`) VALUES
(40, 5, '素材管理', 2, 'Picture', 'materials', 'wechat-oa/materials/index', 'wechat:material:list', 1, 1, 1, 1),
(41, 5, '消息管理', 2, 'Message', 'messages', 'wechat-oa/messages/index', 'wechat:message:list', 2, 1, 1, 1),
(42, 5, '用户管理', 2, 'User', 'fans', 'wechat-oa/fans/index', 'wechat:fans:list', 3, 1, 1, 1),
(43, 5, '菜单配置', 2, 'Menu', 'menu-config', 'wechat-oa/menu-config/index', 'wechat:menu:config', 4, 1, 1, 1);

-- 微信公众号按钮权限
INSERT IGNORE INTO `sys_menu` (`id`, `parent_id`, `name`, `type`, `path`, `permission`, `sort`, `status`) VALUES
(400, 40, '上传素材', 3, NULL, 'wechat:material:upload', 1, 1),
(401, 40, '删除素材', 3, NULL, 'wechat:material:delete', 2, 1),
(410, 41, '发送消息', 3, NULL, 'wechat:message:send', 1, 1),
(411, 41, '查看消息', 3, NULL, 'wechat:message:view', 2, 1),
(420, 42, '同步粉丝', 3, NULL, 'wechat:fans:sync', 1, 1),
(430, 43, '保存菜单', 3, NULL, 'wechat:menu:save', 1, 1),
(431, 43, '发布菜单', 3, NULL, 'wechat:menu:publish', 2, 1);

-- =====================================================
-- 4. 新增用户角色关联
-- =====================================================

-- 技术研发部角色分配
INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(7, 4),   -- 孙八 -> 普通员工
(8, 3),   -- 郑十一 -> 部门经理
(9, 3),   -- 陈十二 -> 部门经理
(10, 4),  -- 刘开发 -> 普通员工
(11, 4),  -- 黄代码 -> 普通员工
(12, 4),  -- 林后端 -> 普通员工
(13, 4),  -- 何全栈 -> 普通员工
(14, 4),  -- 罗测试 -> 普通员工
(15, 4),  -- 高质检 -> 普通员工
(16, 4),  -- 马运维 -> 普通员工
(17, 5);  -- 宋架构 -> 流程审批人

-- 产品运营部角色分配
INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(18, 3),  -- 周九 -> 部门经理
(19, 3),  -- 吴十 -> 部门经理
(20, 3),  -- 冯十三 -> 部门经理
(21, 4),  -- 丁产品 -> 普通员工
(22, 4),  -- 许运营 -> 普通员工
(23, 5);  -- 曹数据 -> 流程审批人

-- 市场营销部角色分配
INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(24, 3),  -- 卫十四 -> 部门经理
(25, 3),  -- 蒋十五 -> 部门经理
(26, 4),  -- 沈市场 -> 普通员工
(27, 4);  -- 韩推广 -> 普通员工

-- 人力资源部角色分配
INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(28, 3),  -- 沈十六 -> 部门经理
(29, 3),  -- 朱十九 -> 部门经理
(30, 3),  -- 秦二十 -> 部门经理
(31, 4),  -- 尤人事 -> 普通员工
(32, 4);  -- 施培训 -> 普通员工

-- 财务部角色分配
INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(33, 3),  -- 韩十七 -> 部门经理
(34, 4),  -- 张财务 -> 普通员工
(35, 5);  -- 孔会计 -> 流程审批人

-- 行政部角色分配
INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(36, 3),  -- 杨十八 -> 部门经理
(37, 4);  -- 严行政 -> 普通员工

-- =====================================================
-- 5. 调整角色菜单权限
-- =====================================================

-- 5.1 清空所有角色的菜单权限（为了重新分配，避免冲突）
DELETE FROM `sys_role_menu`;

-- 5.2 重新分配菜单权限

-- 超级管理员 (role_id=1): 拥有所有菜单权限（包含微信公众号）
INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM `sys_menu` WHERE `delete_flag` = 0;

-- 系统管理员/部门经理/普通员工/流程审批人 (role_id=2,3,4,5): 只能看到流程引擎
-- 流程引擎目录: 3
-- 流程引擎子菜单: 20, 21, 22
-- 我的任务子菜单: 220, 221, 222
-- 流程引擎按钮: 200, 201, 202, 203, 210, 211, 2200, 2201, 2202

-- 首页 (所有角色都可见)
INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 1), (3, 1), (4, 1), (5, 1);

-- 流程引擎目录
INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 3), (3, 3), (4, 3), (5, 3);

-- 流程定义及按钮
INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 20), (3, 20), (4, 20), (5, 20),
(2, 200), (3, 200), (4, 200), (5, 200),
(2, 201), (3, 201), (4, 201), (5, 201),
(2, 202), (3, 202), (4, 202), (5, 202),
(2, 203), (3, 203), (4, 203), (5, 203);

-- 流程实例及按钮
INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 21), (3, 21), (4, 21), (5, 21),
(2, 210), (3, 210), (4, 210), (5, 210),
(2, 211), (3, 211), (4, 211), (5, 211);

-- 我的任务及子菜单
INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 22), (3, 22), (4, 22), (5, 22),
(2, 220), (3, 220), (4, 220), (5, 220),
(2, 221), (3, 221), (4, 221), (5, 221),
(2, 222), (3, 222), (4, 222), (5, 222);

-- 任务操作按钮
INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 2200), (3, 2200), (4, 2200), (5, 2200),
(2, 2201), (3, 2201), (4, 2201), (5, 2201),
(2, 2202), (3, 2202), (4, 2202), (5, 2202);

-- =====================================================
-- 验证数据
-- =====================================================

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

-- 查看用户分布
SELECT 
    d.name AS department_name,
    COUNT(u.id) AS user_count
FROM sys_department d
LEFT JOIN sys_user u ON d.id = u.department_id AND u.delete_flag = 0
WHERE d.delete_flag = 0
GROUP BY d.id, d.name
ORDER BY d.id;

-- 查看角色菜单权限对比
SELECT 
    r.role_name,
    COUNT(rm.menu_id) AS menu_count,
    GROUP_CONCAT(m.name ORDER BY m.id SEPARATOR ' -> ') AS menus
FROM sys_role r
LEFT JOIN sys_role_menu rm ON r.id = rm.role_id
LEFT JOIN sys_menu m ON rm.menu_id = m.id AND m.type = 2  -- 只看菜单类型
WHERE r.delete_flag = 0
GROUP BY r.id, r.role_name
ORDER BY r.id;
