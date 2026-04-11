-- =====================================================
-- 流程引擎审批组初始化数据
-- 数据库: flowable
-- 创建日期: 2026-04-11
-- =====================================================

USE flowable;

-- =====================================================
-- 1. 初始化审批组
-- =====================================================

-- 品管信息审批组
INSERT INTO wf_approval_groups (id, group_code, group_name, group_type, assignment_strategy, max_assignees, min_assignees, status, tenant_id, description, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES (1, 'QA_GROUP_1', '品管信息审批组', 'STATIC', 'ALL', 5, 1, 1, 1, '负责项目品管信息审核', NOW(), NOW(), 0, 1, '初始数据', 0);

-- 开发一级审批组
INSERT INTO wf_approval_groups (id, group_code, group_name, group_type, assignment_strategy, max_assignees, min_assignees, status, tenant_id, description, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES (2, 'DP_GROUP_1', '开发一级审批组', 'STATIC', 'ALL', 3, 1, 1, 1, '负责项目开发一级审批', NOW(), NOW(), 0, 1, '初始数据', 0);

-- 开发二级审批组
INSERT INTO wf_approval_groups (id, group_code, group_name, group_type, assignment_strategy, max_assignees, min_assignees, status, tenant_id, description, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES (3, 'DP_GROUP_2', '开发二级审批组', 'STATIC', 'ALL', 3, 1, 1, 1, '负责项目开发二级审批', NOW(), NOW(), 0, 1, '初始数据', 0);

-- 开发三级审批组
INSERT INTO wf_approval_groups (id, group_code, group_name, group_type, assignment_strategy, max_assignees, min_assignees, status, tenant_id, description, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES (4, 'DP_GROUP_3', '开发三级审批组', 'STATIC', 'ALL', 3, 1, 1, 1, '负责项目开发三级审批', NOW(), NOW(), 0, 1, '初始数据', 0);

-- 终审人审批组
INSERT INTO wf_approval_groups (id, group_code, group_name, group_type, assignment_strategy, max_assignees, min_assignees, status, tenant_id, description, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES (5, 'DP_GROUP_4', '终审人审批组', 'STATIC', 'ALL', 1, 1, 1, 1, '负责项目终审', NOW(), NOW(), 0, 1, '初始数据', 0);

-- 品管终审审批组
INSERT INTO wf_approval_groups (id, group_code, group_name, group_type, assignment_strategy, max_assignees, min_assignees, status, tenant_id, description, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES (6, 'QA_GROUP_3', '品管终审审批组', 'STATIC', 'ALL', 1, 1, 1, 1, '负责项目品管终审', NOW(), NOW(), 0, 1, '初始数据', 0);

-- 开发特批审批组
INSERT INTO wf_approval_groups (id, group_code, group_name, group_type, assignment_strategy, max_assignees, min_assignees, status, tenant_id, description, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES (7, 'DP_GROUP_5', '开发特批审批组', 'STATIC', 'ALL', 2, 1, 1, 1, '负责项目特批', NOW(), NOW(), 0, 1, '初始数据', 0);

-- 合同预审-品管审批组
INSERT INTO wf_approval_groups (id, group_code, group_name, group_type, assignment_strategy, max_assignees, min_assignees, status, tenant_id, description, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES (8, 'CONTRACT_QA', '合同预审品管组', 'STATIC', 'ALL', 3, 1, 1, 1, '负责合同预审品管审批', NOW(), NOW(), 0, 1, '初始数据', 0);

-- 合同预审-开发审批组
INSERT INTO wf_approval_groups (id, group_code, group_name, group_type, assignment_strategy, max_assignees, min_assignees, status, tenant_id, description, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES (9, 'CONTRACT_DP', '合同预审开发组', 'STATIC', 'ALL', 5, 1, 1, 1, '负责合同预审开发审批', NOW(), NOW(), 0, 1, '初始数据', 0);

-- =====================================================
-- 2. 初始化审批组成员（使用 rbac_system 中的用户 ID）
-- =====================================================

-- 品管信息审批组成员 (group_id=1)
INSERT INTO wf_group_members (id, group_id, member_type, member_id, member_name, priority, status, tenant_id, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES 
(1, 1, 'USER', 1, 'admin', 1, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(2, 1, 'USER', 2, 'test_user', 2, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0);

-- 开发一级审批组成员 (group_id=2)
INSERT INTO wf_group_members (id, group_id, member_type, member_id, member_name, priority, status, tenant_id, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES 
(3, 2, 'USER', 1, 'admin', 1, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(4, 2, 'USER', 2, 'test_user', 2, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0);

-- 开发二级审批组成员 (group_id=3)
INSERT INTO wf_group_members (id, group_id, member_type, member_id, member_name, priority, status, tenant_id, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES 
(5, 3, 'USER', 1, 'admin', 1, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0);

-- 开发三级审批组成员 (group_id=4)
INSERT INTO wf_group_members (id, group_id, member_type, member_id, member_name, priority, status, tenant_id, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES 
(6, 4, 'USER', 1, 'admin', 1, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0);

-- 终审人审批组成员 (group_id=5)
INSERT INTO wf_group_members (id, group_id, member_type, member_id, member_name, priority, status, tenant_id, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES 
(7, 5, 'USER', 1, 'admin', 1, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0);

-- 品管终审审批组成员 (group_id=6)
INSERT INTO wf_group_members (id, group_id, member_type, member_id, member_name, priority, status, tenant_id, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES 
(8, 6, 'USER', 1, 'admin', 1, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0);

-- 开发特批审批组成员 (group_id=7)
INSERT INTO wf_group_members (id, group_id, member_type, member_id, member_name, priority, status, tenant_id, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES 
(9, 7, 'USER', 1, 'admin', 1, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0);

-- 合同预审品管组成员 (group_id=8)
INSERT INTO wf_group_members (id, group_id, member_type, member_id, member_name, priority, status, tenant_id, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES 
(10, 8, 'USER', 1, 'admin', 1, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(11, 8, 'USER', 2, 'test_user', 2, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0);

-- 合同预审开发组成员 (group_id=9)
INSERT INTO wf_group_members (id, group_id, member_type, member_id, member_name, priority, status, tenant_id, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES 
(12, 9, 'USER', 1, 'admin', 1, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(13, 9, 'USER', 2, 'test_user', 2, 1, 1, NOW(), NOW(), 0, 1, '初始数据', 0);

-- =====================================================
-- 3. 初始化流程节点审批组关联
-- =====================================================

-- 项目等级评定流程节点关联
INSERT INTO wf_process_node_groups (id, process_definition_key, node_id, node_name, group_id, group_type, tenant_id, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES 
(1, 'fwoBuildingLevel', 'qa_group1', '品管信息审批', 1, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(2, 'fwoBuildingLevel', 'dp_group1', '开发一级审批', 2, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(3, 'fwoBuildingLevel', 'dp_group2', '开发二级审批', 3, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(4, 'fwoBuildingLevel', 'dp_group3', '开发三级审批', 4, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(5, 'fwoBuildingLevel', 'dp_group4', '终审人', 5, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(6, 'fwoBuildingLevel', 'qa_group3', '品管终审', 6, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0);

-- 合同预审流程节点关联
INSERT INTO wf_process_node_groups (id, process_definition_key, node_id, node_name, group_id, group_type, tenant_id, create_time, update_time, delete_flag, valid_status, remark, data_version)
VALUES 
(7, 'preApproval', 'qa_group1', '品管信息审批', 8, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(8, 'preApproval', 'dp_group1', '开发一级审批', 9, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(9, 'preApproval', 'dp_group2', '开发二级审批', 9, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(10, 'preApproval', 'dp_group3', '开发三级审批', 9, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(11, 'preApproval', 'dp_group4', '终审人', 9, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0),
(12, 'preApproval', 'qa_group3', '品管终审', 8, 'APPROVER', 1, NOW(), NOW(), 0, 1, '初始数据', 0);

SELECT '审批组初始化数据插入完成' AS result;
