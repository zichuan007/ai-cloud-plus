package com.ai.cloud.workflow.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.service.WorkflowProcessService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流流程部署服务 在应用启动时自动部署XML流程定义文件 部署两个核心流程： 1. 项目等级评定 (fwoBuildingLevel) - 复杂的审批流程，包含品管和开发多级审批 2.
 * 合同预审 (preApproval) - 合同预审流程，包含多级审批和特殊条件审批
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkflowProcessDeployer implements CommandLineRunner {

    private final WorkflowProcessService workflowProcessService;

    /**
     * 应用启动时执行流程定义部署
     *
     * @param args 启动参数
     * @throws Exception 部署过程中的异常
     */
    @Override
    public void run(String... args) throws Exception {

        log.info("开始部署工作流流程定义...");

        // 部署项目等级评定流程
        deployBuildingLevelEvaluationProcess();

        // 部署合同预审流程
        deployContractPreApprovalProcess();

        log.info("工作流流程定义部署完成");
    }

    /**
     * 部署项目等级评定流程 流程特点： - 首先判断是否为32城优质楼宇 - 如果是，则进入品管信息审批（多人） - 如果不是，则根据配置进入开发一级、二级、三级、四级审批 -
     * 包含多个审批网关和条件分支
     */
    private void deployBuildingLevelEvaluationProcess() {

        String processDefinitionKey = "fwoBuildingLevel";

        try {
            if (!workflowProcessService.isProcessDefinitionDeployed(processDefinitionKey)) {
                log.info("部署项目等级评定流程定义: {}", processDefinitionKey);
                workflowProcessService.deployProcessDefinition(processDefinitionKey);
                log.info("项目等级评定流程定义部署成功: {}", processDefinitionKey);
            } else {
                log.info("项目等级评定流程定义已存在，跳过部署: {}", processDefinitionKey);
            }
        } catch (Exception e) {
            log.error("部署项目等级评定流程定义失败: {}", processDefinitionKey, e);
        }
    }

    /** 部署合同预审流程 流程特点： - 首先判断是否为32城优质楼宇 - 非优质楼宇则根据配置进入开发多级审批 - 包含主力位判断、价格超标审批等复杂逻辑 */
    private void deployContractPreApprovalProcess() {

        String processDefinitionKey = "preApproval";

        try {
            if (!workflowProcessService.isProcessDefinitionDeployed(processDefinitionKey)) {
                log.info("部署合同预审流程定义: {}", processDefinitionKey);
                workflowProcessService.deployProcessDefinition(processDefinitionKey);
                log.info("合同预审流程定义部署成功: {}", processDefinitionKey);
            } else {
                log.info("合同预审流程定义已存在，跳过部署: {}", processDefinitionKey);
            }
        } catch (Exception e) {
            log.error("部署合同预审流程定义失败: {}", processDefinitionKey, e);
        }
    }
}
