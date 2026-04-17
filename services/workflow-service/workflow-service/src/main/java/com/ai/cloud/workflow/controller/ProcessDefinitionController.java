package com.ai.cloud.workflow.controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;

import com.ai.cloud.common.cache.RedisUtil;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.idempotent.annotation.Idempotent;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.workflow.api.vo.ImportProcessDefinitionRequest;
import com.ai.cloud.workflow.service.ProcessDefinitionService;
import com.ai.cloud.workflow.service.ProcessModelService;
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
@RestController
@RequestMapping("/workflow/definitions")
@RequiredArgsConstructor
@Slf4j
public class ProcessDefinitionController {
    private final ProcessModelService processModelService;
    private final ProcessDefinitionService processDefinitionService;
    private final WorkflowQueryService workflowQueryService;

    private static final String PROCESS_DEF_CACHE_PREFIX = "workflow:def:";
    private static final Duration CACHE_DURATION = Duration.ofMinutes(30);

    /**
     * 导入BPMN文件 (幂等性保护 + 操作日志 + Sentinel 限流)
     * 从BPMN文件中自动解析流程信息，无需用户填写表单
     *
     * @param file BPMN文件
     * @return EnhancedResult<String> 导入成功后的流程定义ID
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/import")
    @Idempotent(expire = 10)
    @SentinelResource(value = "workflow_import", blockHandler = "importBlockHandler")
    @OperationLog(
            module = "流程管理",
            type = OperationLog.OperationType.IMPORT,
            description = "导入BPMN文件",
            recordParams = true)
    public EnhancedResult<String> importBpmnFile(@RequestParam("file") MultipartFile file) {
        try {
            String bpmnContent = new String(file.getBytes(), "UTF-8");

            // 从BPMN文件自动解析流程信息
            ImportProcessDefinitionRequest request = new ImportProcessDefinitionRequest();
            request.setTenantId(1L);

            String processDefinitionId = processModelService.importModel(file);

            String cacheKey = PROCESS_DEF_CACHE_PREFIX + processDefinitionId;
            RedisUtil.set(
                    cacheKey,
                    request.getProcessDefinitionName() != null
                            ? request.getProcessDefinitionName()
                            : processDefinitionId,
                    CACHE_DURATION);

            return EnhancedResult.success(processDefinitionId);
        } catch (Exception e) {
            log.error("导入BPMN文件失败", e);
            return EnhancedResult.error("导入BPMN文件失败");
        }
    }

    /**
     * 查询流程定义列表 (Redis 缓存 + Sentinel 限流)
     *
     * @return EnhancedResult<List<Map<String, Object>>> 流程定义列表，包含ID、名称、KEY、版本、分类和描述
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping
    @SentinelResource(value = "workflow_list", blockHandler = "listBlockHandler")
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
                processDefinitionService.getAllProcessDefinitions().stream()
                        .map(
                                def -> {
                                    Map<String, Object> map = new HashMap<>();
                                    map.put("id", def.getId());
                                    map.put("name", def.getName());
                                    map.put("key", def.getKey());
                                    map.put("version", def.getVersion());
                                    map.put("category", def.getCategory());
                                    map.put("description", def.getDescription());
                                    return map;
                                })
                        .collect(Collectors.toList());

        RedisUtil.set(cacheKey, definitions, CACHE_DURATION);
        return EnhancedResult.success(definitions);
    }

    /**
     * 查询流程定义详情 (Redis 缓存)
     *
     * @param key 流程定义KEY
     * @return EnhancedResult<Object> 流程定义详情
     * @author libin
     * @date 2026-04-17 00:00
     */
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

    /**
     * 获取流程图
     *
     * @param id 流程定义ID
     * @return ResponseEntity<byte[]> 流程图PNG图片字节流
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}/diagram")
    public ResponseEntity<byte[]> getProcessDiagram(@PathVariable String id) {
        InputStream diagramStream = null;
        try {
            // 1. 获取流
            diagramStream = processDefinitionService.getProcessDiagram(id);

            // 2. 判空处理
            if (diagramStream == null) {
                log.warn("流程图不存在，processDefinitionId={}", id);
                return ResponseEntity.notFound().build();
            }

            // 3. 读取字节 (兼容 Java 8 写法)
            byte[] diagramBytes = readAllBytes(diagramStream);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE)
                    .body(diagramBytes);
        } catch (Exception e) {
            log.error("获取流程图失败, processDefinitionId={}", id, e);
            return ResponseEntity.status(500).build();
        } finally {
            // 4. 确保流被关闭
            if (diagramStream != null) {
                try {
                    diagramStream.close();
                } catch (Exception e) {
                    log.debug("关闭流失败", e);
                }
            }
        }
    }

    // 辅助方法：兼容 Java 8 读取流
    private byte[] readAllBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[4096];
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }

    /**
     * 更新流程定义状态 (操作日志)
     *
     * @param id 流程定义ID
     * @param statusData 包含操作类型(activate/suspend)的状态数据
     * @return EnhancedResult<String> 操作结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}/status")
    @OperationLog(module = "流程管理", type = OperationLog.OperationType.UPDATE, description = "更新流程状态")
    public EnhancedResult<String> updateProcessDefinitionStatus(
            @PathVariable String id, @RequestBody Map<String, String> statusData) {
        try {
            String action = statusData.get("action");
            if ("activate".equals(action)) {
                processDefinitionService.activateProcessDefinition(id);
                RedisUtil.delete(PROCESS_DEF_CACHE_PREFIX + id);
                return EnhancedResult.success("流程已激活");
            } else if ("suspend".equals(action)) {
                processDefinitionService.suspendProcessDefinition(id);
                RedisUtil.delete(PROCESS_DEF_CACHE_PREFIX + id);
                return EnhancedResult.success("流程已挂起");
            } else {
                return EnhancedResult.error("无效的操作类型");
            }
        } catch (Exception e) {
            log.error("更新流程状态失败", e);
            return EnhancedResult.error("更新流程状态失败");
        }
    }

    /**
     * 删除流程定义 (操作日志 + 缓存清理)
     *
     * @param id 流程定义ID
     * @return EnhancedResult<String> 删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    @OperationLog(module = "流程管理", type = OperationLog.OperationType.DELETE, description = "删除流程定义")
    public EnhancedResult<String> deleteProcessDefinition(@PathVariable String id) {
        try {
            processDefinitionService.deleteProcessDefinition(id);
            RedisUtil.delete(PROCESS_DEF_CACHE_PREFIX + id);
            RedisUtil.delete("workflow:def:list");
            return EnhancedResult.success("删除流程定义成功");
        } catch (Exception e) {
            log.error("删除流程定义失败", e);
            return EnhancedResult.error("删除流程定义失败");
        }
    }

    /** Sentinel 导入接口降级方法 */
    public EnhancedResult<String> importBlockHandler(
            MultipartFile file, ImportProcessDefinitionRequest request, BlockException ex) {
        return EnhancedResult.error(429, "导入过于频繁，请稍后再试");
    }

    /** Sentinel 列表接口降级方法 */
    public EnhancedResult<List<Map<String, Object>>> listBlockHandler(BlockException ex) {
        return EnhancedResult.error(429, "查询过于频繁，请稍后再试");
    }
}
