package com.ai.cloud.workflow.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.SingleResponse;
import com.ai.cloud.workflow.api.vo.ImportProcessDefinitionRequest;
import com.ai.cloud.workflow.service.WorkflowProcessService;
import com.ai.cloud.workflow.service.WorkflowQueryService;

import lombok.extern.slf4j.Slf4j;

/**
 * 流程管理控制器 提供流程定义的导入、查询等管理功能
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-03
 */
@Slf4j
@RestController
@RequestMapping("/workflow/definitions")
public class ProcessManageController extends BaseController {

    private final WorkflowProcessService workflowProcessService;
    private final WorkflowQueryService workflowQueryService;

    public ProcessManageController(
            WorkflowProcessService workflowProcessService,
            WorkflowQueryService workflowQueryService) {
        this.workflowProcessService = workflowProcessService;
        this.workflowQueryService = workflowQueryService;
    }

    /** 导入BPMN文件 支持导入.bpmn20.xml等合规的BPMN文件并部署流程定义 */
    @PostMapping("/import")
    public SingleResponse<String> importBpmnFile(
            @RequestParam("file") MultipartFile file,
            @RequestBody @Valid ImportProcessDefinitionRequest request) {
        try {
            String bpmnContent = new String(file.getBytes(), "UTF-8");
            String processDefinitionId =
                    workflowProcessService.importBpmnFile(bpmnContent, request);
            return SingleResponse.success(processDefinitionId);
        } catch (Exception e) {
            log.error("导入BPMN文件失败", e);
            return SingleResponse.success(null);
        }
    }

    /** 查询流程定义列表 获取所有已部署的流程定义 */
    @GetMapping
    public SingleResponse<List<Object>> listProcessDefinitions() {
        List<Object> definitions =
                workflowProcessService.getAllProcessDefinitions().stream()
                        .map(def -> (Object) def)
                        .collect(java.util.stream.Collectors.toList());
        return SingleResponse.success(definitions);
    }

    /** 查询流程定义详情 获取指定流程定义的详细信息 */
    @GetMapping("/{key}")
    public SingleResponse<Object> getProcessDefinition(@PathVariable String key) {
        Object definition = workflowQueryService.getProcessDefinition(key, 1L);
        return SingleResponse.success(definition);
    }
}
