-- =====================================================
-- 流程引擎 V1.0.2 更新脚本
-- 功能：支持连续相同审批人自动跳过
-- 日期: 2026-04-11
-- =====================================================

USE flowable;

-- 1. 审批记录表增加跳过标识
ALTER TABLE wf_process_approval_records 
ADD COLUMN is_auto_skip TINYINT(1) DEFAULT 0 COMMENT '是否自动跳过: 0-否 1-是',
ADD COLUMN source_task_id VARCHAR(64) DEFAULT NULL COMMENT '触发跳过的原任务ID';

-- 2. 插入测试流程定义 (可选，用于模拟测试)
-- 注意：实际项目中通常通过 BPMN 文件部署，此处仅为演示结构