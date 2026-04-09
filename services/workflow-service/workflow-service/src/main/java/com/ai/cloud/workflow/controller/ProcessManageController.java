package com.ai.cloud.workflow.controller;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.EnhancedResult;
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

    /** 导入BPMN文件 */
    @PostMapping("/import")
    public EnhancedResult<String> importBpmnFile(
            @RequestParam("file") MultipartFile file,
            @ModelAttribute @Valid ImportProcessDefinitionRequest request) {
        try {
            String bpmnContent = new String(file.getBytes(), "UTF-8");
            String processDefinitionId =
                    workflowProcessService.importBpmnFile(bpmnContent, request);
            return EnhancedResult.success(processDefinitionId);
        } catch (Exception e) {
            log.error("导入BPMN文件失败", e);
            return EnhancedResult.error("导入BPMN文件失败: " + e.getMessage());
        }
    }

    /** 查询流程定义列表 */
    @GetMapping
    public EnhancedResult<List<Map<String, Object>>> listProcessDefinitions() {
        List<Map<String, Object>> definitions =
                workflowProcessService.getAllProcessDefinitions().stream()
                        .map(
                                def -> {
                                    Map<String, Object> map = new java.util.HashMap<>();
                                    // 使用反射或 getter 安全获取属性，避免 NPE
                                    try {
                                        map.put(
                                                "id",
                                                def.getClass().getMethod("getId").invoke(def));
                                        map.put(
                                                "name",
                                                def.getClass().getMethod("getName").invoke(def));
                                        map.put(
                                                "key",
                                                def.getClass().getMethod("getKey").invoke(def));
                                        map.put(
                                                "version",
                                                def.getClass().getMethod("getVersion").invoke(def));
                                        map.put(
                                                "category",
                                                def.getClass()
                                                        .getMethod("getCategory")
                                                        .invoke(def));
                                        map.put(
                                                "description",
                                                def.getClass()
                                                        .getMethod("getDescription")
                                                        .invoke(def));
                                    } catch (Exception e) {
                                        log.error("转换流程定义失败", e);
                                    }
                                    return map;
                                })
                        .collect(java.util.stream.Collectors.toList());
        return EnhancedResult.success(definitions);
    }

    /** 查询流程定义详情 */
    @GetMapping("/{key}")
    public EnhancedResult<Object> getProcessDefinition(@PathVariable String key) {
        Object definition = workflowQueryService.getProcessDefinition(key, 1L);
        return EnhancedResult.success(definition);
    }

    /** 获取流程图 */
    @GetMapping("/{id}/diagram")
    public ResponseEntity<byte[]> getProcessDiagram(@PathVariable String id) {
        try {
            // 从 Flowable 获取流程图
            InputStream diagramStream = workflowProcessService.getProcessDiagram(id);
            byte[] diagramBytes = diagramStream.readAllBytes();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE)
                    .body(diagramBytes);
        } catch (Exception e) {
            log.error("获取流程图失败", e);
            return ResponseEntity.notFound().build();
        }
    }

    /** 更新流程定义状态（激活/挂起） */
    @PutMapping("/{id}/status")
    public EnhancedResult<String> updateProcessDefinitionStatus(
            @PathVariable String id, @RequestBody Map<String, String> statusData) {
        try {
            String action = statusData.get("action"); // "activate" or "suspend"
            if ("activate".equals(action)) {
                workflowProcessService.activateProcessDefinition(id);
                return EnhancedResult.success("流程已激活");
            } else if ("suspend".equals(action)) {
                workflowProcessService.suspendProcessDefinition(id);
                return EnhancedResult.success("流程已挂起");
            } else {
                return EnhancedResult.error("无效的操作类型");
            }
        } catch (Exception e) {
            log.error("更新流程状态失败", e);
            return EnhancedResult.error("更新流程状态失败: " + e.getMessage());
        }
    }

    /** 删除流程定义 */
    @DeleteMapping("/{id}")
    public EnhancedResult<String> deleteProcessDefinition(@PathVariable String id) {
        try {
            workflowProcessService.deleteProcessDefinition(id);
            return EnhancedResult.success("删除流程定义成功");
        } catch (Exception e) {
            log.error("删除流程定义失败", e);
            return EnhancedResult.error("删除流程定义失败: " + e.getMessage());
        }
    }
}
