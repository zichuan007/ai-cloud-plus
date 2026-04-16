-- =============================================
-- 工作流测试数据初始化脚本
-- 执行方式: 
--   1. 先执行 init-test-users.sql 创建用户数据
--   2. 再通过 API 启动流程实例
-- =============================================

USE rbac_system;

-- =============================================
-- 1. RBAC 基础数据 (用户、部门、角色)
-- =============================================

-- 部门
INSERT INTO sys_department (id, name, parent_id, level, sort, status, create_time, update_time, delete_flag, valid_status) VALUES
(1, '总公司', 0, 1, 1, 1, NOW(), NOW(), 0, 1),
(2, '技术研发部', 1, 2, 1, 1, NOW(), NOW(), 0, 1),
(3, '产品设计部', 1, 2, 2, 1, NOW(), NOW(), 0, 1),
(4, '市场运营部', 1, 2, 3, 1, NOW(), NOW(), 0, 1),
(5, '财务部', 1, 2, 4, 1, NOW(), NOW(), 0, 1),
(6, '人力资源部', 1, 2, 5, 1, NOW(), NOW(), 0, 1),
(7, '研发一组', 2, 3, 1, 1, NOW(), NOW(), 0, 1),
(8, '研发二组', 2, 3, 2, 1, NOW(), NOW(), 0, 1)
ON DUPLICATE KEY UPDATE name=name;

-- 角色
INSERT INTO sys_role (id, role_name, role_code, data_scope, sort, status, create_time, update_time, delete_flag, valid_status) VALUES
(1, '管理员', 'admin', 1, 1, 1, NOW(), NOW(), 0, 1),
(2, '部门经理', 'manager', 2, 2, 1, NOW(), NOW(), 0, 1),
(3, '普通员工', 'employee', 4, 3, 1, NOW(), NOW(), 0, 1),
(4, '财务审批', 'finance', 4, 4, 1, NOW(), NOW(), 0, 1),
(5, 'HR审批', 'hr', 4, 5, 1, NOW(), NOW(), 0, 1)
ON DUPLICATE KEY UPDATE role_name=role_name;

-- 用户 (密码: admin123)
INSERT INTO sys_user (id, username, password, nickname, mobile, email, department_id, status, create_time, update_time, delete_flag, valid_status, data_version) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', '13800000001', 'admin@company.com', 1, 1, NOW(), NOW(), 0, 1, 0),
(2, 'zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '张三', '13800000002', 'zhangsan@company.com', 2, 1, NOW(), NOW(), 0, 1, 0),
(3, 'lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '李四', '13800000003', 'lisi@company.com', 3, 1, NOW(), NOW(), 0, 1, 0),
(4, 'wangwu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '王五', '13800000004', 'wangwu@company.com', 4, 1, NOW(), NOW(), 0, 1, 0),
(5, 'zhaoliu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '赵六', '13800000005', 'zhaoliu@company.com', 5, 1, NOW(), NOW(), 0, 1, 0),
(6, 'sunqi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '孙七', '13800000006', 'sunqi@company.com', 6, 1, NOW(), NOW(), 0, 1, 0),
(7, 'zhouba', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '周八', '13800000007', 'zhouba@company.com', 7, 1, NOW(), NOW(), 0, 1, 0),
(8, 'wujiu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '吴九', '13800000008', 'wujiu@company.com', 8, 1, NOW(), NOW(), 0, 1, 0)
ON DUPLICATE KEY UPDATE nickname=nickname;

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id, create_time, update_time, delete_flag, valid_status) VALUES
(1, 1, NOW(), NOW(), 0, 1),  -- admin -> 管理员
(2, 2, NOW(), NOW(), 0, 1),  -- zhangsan -> 部门经理
(3, 3, NOW(), NOW(), 0, 1),  -- lisi -> 普通员工
(4, 3, NOW(), NOW(), 0, 1),  -- wangwu -> 普通员工  
(5, 4, NOW(), NOW(), 0, 1),  -- zhaoliu -> 财务审批
(6, 5, NOW(), NOW(), 0, 1),  -- sunqi -> HR审批
(7, 3, NOW(), NOW(), 0, 1),  -- zhouba -> 普通员工
(8, 3, NOW(), NOW(), 0, 1)   -- wujiu -> 普通员工
ON DUPLICATE KEY UPDATE role_id=role_id;

-- =============================================
-- 2. 查看已部署的流程定义
-- =============================================
-- 需要在 Flowable 数据库中查询:
-- SELECT ID_, KEY_, NAME_, VERSION_, CATEGORY_ FROM act_re_procdef ORDER BY VERSION_ DESC;

-- =============================================
-- 3. 流程启动示例 (通过 API)
-- =============================================
-- 
-- 登录获取 Token:
-- POST /auth/login
-- Body: {"username": "admin", "password": "admin123", "captcha": "xxxx", "captchaKey": "xxx"}
--
-- 启动流程 (替换 processDefinitionKey 和 initiatorId):
-- POST /workflow/instances
-- Headers: Authorization: Bearer {token}
-- Body: {
--   "processDefinitionKey": "leave",  -- 替换为实际的流程 key
--   "businessKey": "LEAVE-20260415-001",
--   "initiatorId": 2,
--   "initiatorName": "张三",
--   "variables": {
--     "leaveType": "年假",
--     "days": 3,
--     "reason": "家中有事"
--   }
-- }
--
-- 审批任务:
-- POST /workflow/tasks/{taskId}/approve
-- Body: {"taskId": "xxx", "comment": "同意", "tenantId": 1}
--
-- 驳回任务:
-- POST /workflow/tasks/{taskId}/reject
-- Body: {"taskId": "xxx", "comment": "不符合条件", "tenantId": 1}

-- =============================================
-- 4. 验证查询
-- =============================================
SELECT '=== 部门 ===' AS info;
SELECT id, name, parent_id FROM sys_department ORDER BY id;

SELECT '=== 用户 ===' AS info;
SELECT id, username, nickname, department_id FROM sys_user ORDER BY id;

SELECT '=== 用户角色 ===' AS info;
SELECT ur.user_id, u.nickname, r.role_name 
FROM sys_user_role ur 
JOIN sys_user u ON ur.user_id = u.id 
JOIN sys_role r ON ur.role_id = r.id
ORDER BY ur.user_id;

SELECT '=== 执行完成 ===' AS info;