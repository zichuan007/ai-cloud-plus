package com.ai.cloud.workflow.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 可发起流程控制器 提供用户可发起的流程列表查询
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@RestController
@RequestMapping("/workflow/processes")
@RequiredArgsConstructor
@Slf4j
public class StartableProcessController {
    private final RepositoryService repositoryService;

    /**
     * 获取可发起的流程列表
     * 查询所有已激活的流程定义
     *
     * @return EnhancedResult<List<Map<String, Object>>> 可发起的流程列表，包含KEY、名称、版本、描述、分类和部署ID
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/startable")
    @OperationLog(
            module = "流程引擎",
            type = OperationLog.OperationType.QUERY,
            description = "获取可发起的流程列表")
    public EnhancedResult<List<Map<String, Object>>> getStartableProcesses() {
        try {
            List<ProcessDefinition> definitions =
                    repositoryService
                            .createProcessDefinitionQuery()
                            .active()
                            .latestVersion()
                            .orderByProcessDefinitionName()
                            .asc()
                            .list();

            List<Map<String, Object>> result = new ArrayList<>();
            for (ProcessDefinition def : definitions) {
                Map<String, Object> map = new HashMap<>();
                map.put("key", def.getKey());
                map.put("name", def.getName());
                map.put("version", def.getVersion());
                map.put("description", def.getDescription());
                map.put("category", def.getCategory());
                map.put("deploymentId", def.getDeploymentId());

                result.add(map);
            }

            return EnhancedResult.success(result);
        } catch (Exception e) {
            log.error("获取可发起流程列表失败", e);
            return EnhancedResult.error("获取可发起流程列表失败: " + e.getMessage());
        }
    }
}
