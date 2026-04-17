package com.ai.cloud.workflow.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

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

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.workflow.api.vo.ProcessModelCreateRequest;
import com.ai.cloud.workflow.service.ProcessModelService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 流程模型控制器 基于 Flowable 原表 ACT_RE_MODEL 实现流程模型的在线设计与管理
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@RestController
@RequestMapping("/workflow/models")
@RequiredArgsConstructor
@Slf4j
public class ProcessModelController {

    private final ProcessModelService processModelService;

    /**
     * 创建流程模型
     *
     * @param request 模型创建请求
     */
    @PostMapping
    @OperationLog(module = "流程模型", type = OperationLog.OperationType.CREATE, description = "创建流程模型")
    public EnhancedResult<String> createModel(
            @Valid @RequestBody ProcessModelCreateRequest request) {

        try {
            String modelId =
                    processModelService.createModel(
                            request.getName(),
                            request.getKey(),
                            request.getCategory(),
                            request.getDescription());
            return EnhancedResult.success(modelId);
        } catch (Exception e) {
            log.error("创建流程模型失败", e);
            return EnhancedResult.error("创建流程模型失败");
        }
    }

    /**
     * 更新流程模型
     *
     * @param modelId 模型ID
     * @param request 包含名称和描述的更新请求
     * @return EnhancedResult<String> 更新结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{modelId}")
    @OperationLog(module = "流程模型", type = OperationLog.OperationType.UPDATE, description = "更新流程模型")
    public EnhancedResult<String> updateModel(
            @PathVariable String modelId, @RequestBody Map<String, String> request) {

        try {
            String name = request.get("name");
            String description = request.get("description");

            processModelService.updateModel(modelId, name, description);
            return EnhancedResult.success("更新成功");
        } catch (Exception e) {
            log.error("更新流程模型失败: id={}", modelId, e);
            return EnhancedResult.error("更新流程模型失败");
        }
    }

    /**
     * 保存模型 XML
     *
     * @param modelId 模型ID
     * @param request 包含XML内容的请求体
     * @return EnhancedResult<String> 保存结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{modelId}/xml")
    @OperationLog(
            module = "流程模型",
            type = OperationLog.OperationType.UPDATE,
            description = "保存模型 XML")
    public EnhancedResult<String> saveModelXml(
            @PathVariable String modelId, @RequestBody Map<String, String> request) {

        try {
            String xml = request.get("xml");
            if (xml == null) {
                return EnhancedResult.error("XML 内容不能为空");
            }

            processModelService.saveModelXml(modelId, xml);
            return EnhancedResult.success("保存成功");
        } catch (Exception e) {
            log.error("保存模型 XML 失败: id={}", modelId, e);
            return EnhancedResult.error("保存模型 XML 失败");
        }
    }

    /**
     * 获取模型列表
     *
     * @return EnhancedResult<List<Map<String, Object>>> 流程模型列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping
    @OperationLog(module = "流程模型", type = OperationLog.OperationType.QUERY, description = "获取模型列表")
    public EnhancedResult<List<Map<String, Object>>> getModelList() {

        try {
            List<Map<String, Object>> models = processModelService.getModelList();
            return EnhancedResult.success(models);
        } catch (Exception e) {
            log.error("获取模型列表失败", e);
            return EnhancedResult.error("获取模型列表失败");
        }
    }

    /**
     * 获取模型详情
     *
     * @param modelId 模型ID
     * @return EnhancedResult<Map<String, Object>> 模型详情数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{modelId}")
    @OperationLog(module = "流程模型", type = OperationLog.OperationType.QUERY, description = "获取模型详情")
    public EnhancedResult<Map<String, Object>> getModelDetail(@PathVariable String modelId) {

        try {
            Map<String, Object> detail = processModelService.getModelDetail(modelId);
            return EnhancedResult.success(detail);
        } catch (Exception e) {
            log.error("获取模型详情失败: id={}", modelId, e);
            return EnhancedResult.error("获取模型详情失败");
        }
    }

    /**
     * 获取模型 XML
     *
     * @param modelId 模型ID
     * @return EnhancedResult<String> 模型XML内容
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{modelId}/xml")
    public EnhancedResult<String> getModelXml(@PathVariable String modelId) {

        try {
            String xml = processModelService.getModelXml(modelId);
            return EnhancedResult.success(xml);
        } catch (Exception e) {
            log.error("获取模型 XML 失败: id={}", modelId, e);
            return EnhancedResult.error("获取模型 XML 失败");
        }
    }

    /**
     * 删除模型
     *
     * @param modelId 模型ID
     * @return EnhancedResult<String> 删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{modelId}")
    @OperationLog(module = "流程模型", type = OperationLog.OperationType.DELETE, description = "删除流程模型")
    public EnhancedResult<String> deleteModel(@PathVariable String modelId) {

        try {
            processModelService.deleteModel(modelId);
            return EnhancedResult.success("删除成功");
        } catch (Exception e) {
            log.error("删除流程模型失败: id={}", modelId, e);
            return EnhancedResult.error("删除流程模型失败");
        }
    }

    /**
     * 导入流程模型
     *
     * @param file BPMN文件
     * @return EnhancedResult<String> 导入成功后的模型ID
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/import")
    @OperationLog(
            module = "流程模型",
            type = OperationLog.OperationType.IMPORT,
            description = "导入流程模型 XML")
    public EnhancedResult<String> importModel(@RequestParam("file") MultipartFile file) {

        try {
            String modelId = processModelService.importModel(file);
            return EnhancedResult.success(modelId);
        } catch (Exception e) {
            log.error("导入流程模型失败", e);
            return EnhancedResult.error("导入流程模型失败");
        }
    }

    /**
     * 部署模型
     *
     * @param modelId 模型ID
     * @return EnhancedResult<String> 部署成功后的流程定义ID
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/{modelId}/deploy")
    @OperationLog(module = "流程模型", type = OperationLog.OperationType.IMPORT, description = "部署流程模型")
    public EnhancedResult<String> deployModel(@PathVariable String modelId) {

        try {
            String processDefinitionId = processModelService.deployModel(modelId);
            return EnhancedResult.success("部署成功", processDefinitionId);
        } catch (Exception e) {
            log.error("部署流程模型失败: id={}", modelId, e);
            return EnhancedResult.error("部署流程模型失败");
        }
    }
}
