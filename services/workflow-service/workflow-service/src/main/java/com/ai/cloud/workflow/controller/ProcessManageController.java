package com.ai.cloud.workflow.controller;

import java.io.InputStream;
import java.time.Duration;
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

import com.ai.cloud.common.cache.RedisUtil;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.limit.annotation.Idempotent;
import com.ai.cloud.common.limit.annotation.RateLimit;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.workflow.api.vo.ImportProcessDefinitionRequest;
import com.ai.cloud.workflow.service.WorkflowProcessService;
import com.ai.cloud.workflow.service.WorkflowQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 流程管理控制器 提供流程定义的导入、查询等管理功能 (已集成新通用组件)
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-03
 */
@Slf4j
@RestController
@RequestMapping("/workflow/definitions")
@RequiredArgsConstructor
public class ProcessManageController {

    private final WorkflowProcessService workflowProcessService;
    private final WorkflowQueryService workflowQueryService;

    private static final String PROCESS_DEF_CACHE_PREFIX = "workflow:def:";
    private static final Duration CACHE_DURATION = Duration.ofMinutes(30);

    /** 导入BPMN文件 (幂等性保护 + 操作日志) */
    @PostMapping("/import")
    @Idempotent(key = "#request.processDefinitionKey", expire = 10)
    @RateLimit(key = "workflow:import", limit = 10, period = 60)
    @OperationLog(
            module = "流程管理",
            type = OperationLog.OperationType.IMPORT,
            description = "导入BPMN文件",
            recordParams = true)
    public EnhancedResult<String> importBpmnFile(
            @RequestParam("file") MultipartFile file,
            @ModelAttribute @Valid ImportProcessDefinitionRequest request) {
        try {
            String bpmnContent = new String(file.getBytes(), "UTF-8");
            String processDefinitionId =
                    workflowProcessService.importBpmnFile(bpmnContent, request);

            String cacheKey = PROCESS_DEF_CACHE_PREFIX + processDefinitionId;
            RedisUtil.set(cacheKey, request.getProcessDefinitionName(), CACHE_DURATION);

            return EnhancedResult.success(processDefinitionId);
        } catch (Exception e) {
            log.error("导入BPMN文件失败", e);
            return EnhancedResult.error("导入BPMN文件失败: " + e.getMessage());
        }
    }

    /** 查询流程定义列表 (Redis 缓存) */
    @GetMapping
    @RateLimit(key = "workflow:list", limit = 100, period = 60)
    @OperationLog(
            module = "流程管理",
            type = OperationLog.OperationType.QUERY,
            description = "查询流程定义列表")
    public EnhancedResult<List<Map<String, Object>>> listProcessDefinitions() {
        String cacheKey = "workflow:def:list";
        List<Map<String, Object>> cachedList = RedisUtil.get(cacheKey, List.class);

        if (cachedList != null) {
            return EnhancedResult.success(cachedList);
        }

        List<Map<String, Object>> definitions =
                workflowProcessService.getAllProcessDefinitions().stream()
                        .map(
                                def -> {
                                    Map<String, Object> map = new java.util.HashMap<>();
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

        RedisUtil.set(cacheKey, definitions, CACHE_DURATION);
        return EnhancedResult.success(definitions);
    }

    /** 查询流程定义详情 (Redis 缓存) */
    @GetMapping("/{key}")
    @OperationLog(
            module = "流程管理",
            type = OperationLog.OperationType.QUERY,
            description = "查询流程定义详情")
    public EnhancedResult<Object> getProcessDefinition(@PathVariable String key) {
        String cacheKey = PROCESS_DEF_CACHE_PREFIX + key;
        Object cached = RedisUtil.get(cacheKey);

        if (cached != null) {
            return EnhancedResult.success(cached);
        }

        Object definition = workflowQueryService.getProcessDefinition(key, 1L);
        RedisUtil.set(cacheKey, definition, CACHE_DURATION);
        return EnhancedResult.success(definition);
    }

    /** 获取流程图 */
    @GetMapping("/{id}/diagram")
    public ResponseEntity<byte[]> getProcessDiagram(@PathVariable String id) {
        try {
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

    /** 更新流程定义状态 (操作日志) */
    @PutMapping("/{id}/status")
    @OperationLog(module = "流程管理", type = OperationLog.OperationType.UPDATE, description = "更新流程状态")
    public EnhancedResult<String> updateProcessDefinitionStatus(
            @PathVariable String id, @RequestBody Map<String, String> statusData) {
        try {
            String action = statusData.get("action");
            if ("activate".equals(action)) {
                workflowProcessService.activateProcessDefinition(id);
                RedisUtil.delete(PROCESS_DEF_CACHE_PREFIX + id);
                return EnhancedResult.success("流程已激活");
            } else if ("suspend".equals(action)) {
                workflowProcessService.suspendProcessDefinition(id);
                RedisUtil.delete(PROCESS_DEF_CACHE_PREFIX + id);
                return EnhancedResult.success("流程已挂起");
            } else {
                return EnhancedResult.error("无效的操作类型");
            }
        } catch (Exception e) {
            log.error("更新流程状态失败", e);
            return EnhancedResult.error("更新流程状态失败: " + e.getMessage());
        }
    }

    /** 删除流程定义 (操作日志 + 缓存清理) */
    @DeleteMapping("/{id}")
    @OperationLog(module = "流程管理", type = OperationLog.OperationType.DELETE, description = "删除流程定义")
    public EnhancedResult<String> deleteProcessDefinition(@PathVariable String id) {
        try {
            workflowProcessService.deleteProcessDefinition(id);
            RedisUtil.delete(PROCESS_DEF_CACHE_PREFIX + id);
            RedisUtil.delete("workflow:def:list");
            return EnhancedResult.success("删除流程定义成功");
        } catch (Exception e) {
            log.error("删除流程定义失败", e);
            return EnhancedResult.error("删除流程定义失败: " + e.getMessage());
        }
    }
}
