package com.ai.cloud.workflow;

import javax.sql.DataSource;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.jdbc.core.JdbcTemplate;

import com.ai.cloud.rbac.api.client.IUserClient;
import com.ai.cloud.workflow.api.client.IRbacUserClient;
import com.ai.cloud.workflow.api.client.IWorkflowClient;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流服务启动类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@SpringBootApplication(scanBasePackages = "com.ai.cloud")
@MapperScan("com.ai.cloud.workflow.dao.mapper")
@EnableDiscoveryClient
@EnableFeignClients(clients = {IWorkflowClient.class, IUserClient.class, IRbacUserClient.class})
@RequiredArgsConstructor
public class WorkflowServiceApplication {

    private final DataSource dataSource;

    public static void main(String[] args) {

        SpringApplication.run(WorkflowServiceApplication.class, args);
    }

    @PostConstruct
    public void initDatabase() {
        try {
            JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
            // 先删除旧表（确保重新创建带注释的表）
            jdbcTemplate.execute("DROP TABLE IF EXISTS wf_process_instances_view");
            log.info("已删除旧的 wf_process_instances_view 表（如果存在）");

            // 创建带完整注释的新表
            jdbcTemplate.execute(
                    "CREATE TABLE wf_process_instances_view (id BIGINT NOT NULL AUTO_INCREMENT"
                        + " PRIMARY KEY COMMENT '主键ID',process_instance_id VARCHAR(64) COMMENT"
                        + " '流程实例ID',process_definition_key VARCHAR(64) COMMENT"
                        + " '流程定义KEY',process_definition_name VARCHAR(128) COMMENT"
                        + " '流程定义名称',initiator_id BIGINT COMMENT '发起人ID',initiator_name VARCHAR(64)"
                        + " COMMENT '发起人名称',business_key VARCHAR(64) COMMENT"
                        + " '业务KEY',business_data_summary TEXT COMMENT '业务数据摘要',current_task_id"
                        + " VARCHAR(64) COMMENT '当前任务ID',current_task_name VARCHAR(128) COMMENT"
                        + " '当前任务名称',current_assignee_ids VARCHAR(255) COMMENT"
                        + " '当前处理人ID列表（逗号分隔）',current_assignee_names VARCHAR(255) COMMENT"
                        + " '当前处理人名称列表（逗号分隔）',status VARCHAR(32) COMMENT"
                        + " '流程状态：RUNNING-运行中,COMPLETED-已完成,SUSPENDED-已挂起,TERMINATED-已终止',start_time"
                        + " DATETIME COMMENT '开始时间',end_time DATETIME COMMENT"
                        + " '结束时间',duration_seconds INT COMMENT '流程时长（秒）',priority VARCHAR(32)"
                        + " COMMENT '优先级：LOW-低,MEDIUM-中,HIGH-高,URGENT-紧急',progress_percentage"
                        + " DECIMAL(5,2) COMMENT '进度百分比（0-100）',variables_snapshot TEXT COMMENT"
                        + " '流程变量快照（JSON格式）',tenant_id BIGINT DEFAULT 1 COMMENT '租户ID',trace_id"
                        + " VARCHAR(255) COMMENT '调用链追踪ID',create_user_id VARCHAR(64) COMMENT"
                        + " '创建用户ID',create_user_no VARCHAR(64) COMMENT '创建用户工号',create_user_name"
                        + " VARCHAR(64) COMMENT '创建用户姓名',create_time TIMESTAMP DEFAULT"
                        + " CURRENT_TIMESTAMP COMMENT '创建时间',update_user_id VARCHAR(64) COMMENT"
                        + " '更新用户ID',update_user_no VARCHAR(64) COMMENT '更新用户工号',update_user_name"
                        + " VARCHAR(64) COMMENT '更新用户姓名',update_time TIMESTAMP DEFAULT"
                        + " CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT"
                        + " '更新时间',delete_flag INT DEFAULT 0 COMMENT"
                        + " '逻辑删除：0-未删除,1-已删除',valid_status INT DEFAULT 1 COMMENT"
                        + " '数据状态：0-无效,1-有效',remark VARCHAR(255) COMMENT '备注',data_version INT"
                        + " DEFAULT 0 COMMENT '数据版本号（乐观锁）') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                        + " COMMENT='流程实例视图表'");
            log.info("wf_process_instances_view 表创建成功（带完整注释）");
        } catch (Exception e) {
            log.error("创建 wf_process_instances_view 表失败", e);
        }
    }
}
