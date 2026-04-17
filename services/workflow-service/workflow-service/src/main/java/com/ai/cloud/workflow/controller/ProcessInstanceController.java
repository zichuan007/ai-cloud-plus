package com.ai.cloud.workflow.controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;

import javax.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.workflow.api.vo.FlowNodeRecordVO;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.JumpProcessRequest;
import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;
import com.ai.cloud.workflow.api.vo.RecallProcessRequest;
import com.ai.cloud.workflow.api.vo.RollbackProcessRequest;
import com.ai.cloud.workflow.api.vo.TerminateProcessRequest;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;
import com.ai.cloud.workflow.service.ProcessDefinitionService;
import com.ai.cloud.workflow.service.WorkflowCoreService;
import com.ai.cloud.workflow.service.WorkflowProcessService;
import com.ai.cloud.workflow.service.WorkflowQueryService;

import lombok.extern.slf4j.Slf4j;

/**
 * 流程实例控制器 提供流程实例的统一入口，通过processDefinitionKey区分不同模型
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-03
 */
@Slf4j
@RestController
@RequestMapping("/workflow/instances")
public class ProcessInstanceController extends BaseController {

    private final WorkflowCoreService workflowCoreService;
    private final WorkflowProcessService workflowProcessService;
    private final WorkflowQueryService workflowQueryService;
    private final ProcessDefinitionService processDefinitionService;

    public ProcessInstanceController(
            WorkflowCoreService workflowCoreService,
            WorkflowProcessService workflowProcessService,
            WorkflowQueryService workflowQueryService,
            ProcessDefinitionService processDefinitionService) {

        this.workflowCoreService = workflowCoreService;
        this.workflowProcessService = workflowProcessService;
        this.workflowQueryService = workflowQueryService;
        this.processDefinitionService = processDefinitionService;
    }

    /**
     * 启动流程实例
     *
     * @param request 启动请求
     */
    @PostMapping
    public EnhancedResult<String> initiateProcess(
            @RequestBody @Valid InitiateProcessRequest request) {
        // 设置发起人信息
        request.setInitiatorId(UserContextHolder.getCurrentUserId());
        request.setInitiatorName(UserContextHolder.getCurrentUsername());

        // 使用统一流程启动入口
        String processInstanceId =
                workflowProcessService.startProcess(request.getProcessDefinitionKey(), request);
        return EnhancedResult.success(processInstanceId);
    }

    /**
     * 查询流程实例列表
     *
     * @param processDefinitionKey 流程定义KEY（可选）
     * @param status 流程状态（RUNNING/COMPLETED）
     * @param initiatorId 发起人ID（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param businessKey 业务键（可选）
     * @param tenantId 租户ID
     * @param pageNum 页码
     * @param pageSize 每页条数
     */
    @GetMapping
    public EnhancedResult<List<ProcessInstanceVO>> listProcessInstances(
            @RequestParam(required = false) String processDefinitionKey,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long initiatorId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
                    LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
                    LocalDateTime endTime,
            @RequestParam(required = false) String businessKey,
            @RequestParam(defaultValue = "1") Long tenantId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        List<ProcessInstanceVO> processInstances =
                workflowQueryService.queryProcessInstances(
                        processDefinitionKey,
                        status,
                        initiatorId,
                        startTime,
                        endTime,
                        businessKey,
                        tenantId);

        return EnhancedResult.successPage(
                processInstances, (long) processInstances.size(), pageNum, pageSize);
    }

    /**
     * 查询流程实例详情
     *
     * @param id 流程实例ID
     * @return EnhancedResult<WfProcessInstancesView> 流程实例详情数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}")
    public EnhancedResult<WfProcessInstancesView> getProcessInstanceDetail(
            @PathVariable String id) {

        WfProcessInstancesView detail = workflowCoreService.getProcessInstanceDetail(id);
        return EnhancedResult.success(detail);
    }

    /**
     * 获取流程实例高亮运行图
     * 路径：GET /api/workflow/instances/{id}/diagram
     *
     * @param id 流程实例ID
     * @return ResponseEntity<byte[]> 高亮流程图PNG图片字节流
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}/diagram")
    public ResponseEntity<byte[]> getProcessInstanceDiagram(@PathVariable String id) {
        InputStream diagramStream = null;
        try {
            // 调用 Service 获取高亮流
            diagramStream = processDefinitionService.getProcessInstanceDiagram(id);

            if (diagramStream == null) {
                return ResponseEntity.badRequest()
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE)
                        .body("无法生成流程图：XML 中可能缺少图形坐标信息 (BPMNDiagram)".getBytes());
            }

            // 读取字节
            byte[] diagramBytes = readAllBytes(diagramStream);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE)
                    .body(diagramBytes);
        } catch (Exception e) {
            log.error("获取实例高亮图失败, instanceId={}", id, e);
            return ResponseEntity.status(500).build();
        } finally {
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
     * 终止流程实例
     *
     * @param id 流程实例ID
     * @param request 终止请求
     */
    @PostMapping("/{id}/terminate")
    public EnhancedResult<Void> terminateProcess(
            @PathVariable String id, @RequestBody @Valid TerminateProcessRequest request) {

        request.setProcessInstanceId(id);
        request.setOperatorId(UserContextHolder.getCurrentUserId());
        request.setOperatorName(UserContextHolder.getCurrentUsername());

        workflowProcessService.terminateProcess(null, request);
        return EnhancedResult.success(null);
    }

    /**
     * 回退流程实例
     *
     * @param id 流程实例ID
     * @param request 回退请求
     */
    @PostMapping("/{id}/rollback")
    public EnhancedResult<Void> rollbackProcess(
            @PathVariable String id, @RequestBody @Valid RollbackProcessRequest request) {

        request.setProcessInstanceId(id);
        request.setOperatorId(UserContextHolder.getCurrentUserId());
        request.setOperatorName(UserContextHolder.getCurrentUsername());

        workflowProcessService.rollbackProcess(null, request);
        return EnhancedResult.success(null);
    }

    /**
     * 撤回流程
     *
     * @param id 流程实例ID
     * @param reason 撤回原因
     */
    @PostMapping("/{id}/recall")
    public EnhancedResult<Void> recallProcess(
            @PathVariable String id, @RequestParam(required = false) String reason) {

        RecallProcessRequest request = new RecallProcessRequest();
        request.setProcessInstanceId(id);
        request.setInitiatorId(UserContextHolder.getCurrentUserId());
        request.setReason(reason);

        workflowCoreService.recallProcess(request);
        return EnhancedResult.success(null);
    }

    /**
     * 自由跳转
     *
     * @param id 流程实例ID
     * @param request 跳转请求
     */
    @PostMapping("/{id}/jump")
    public EnhancedResult<Void> jumpProcess(
            @PathVariable String id, @RequestBody @Valid JumpProcessRequest request) {

        request.setProcessInstanceId(id);
        workflowCoreService.jumpProcess(request);
        return EnhancedResult.success(null);
    }

    /**
     * 挂起流程实例
     *
     * @param id 流程实例ID
     * @param reason 挂起原因
     */
    @PostMapping("/{id}/suspend")
    public EnhancedResult<Void> suspendProcess(
            @PathVariable String id, @RequestParam(required = false) String reason) {

        workflowCoreService.suspendProcessInstance(id, reason);
        return EnhancedResult.success(null);
    }

    /**
     * 激活流程实例
     *
     * @param id 流程实例ID
     */
    @PostMapping("/{id}/activate")
    public EnhancedResult<Void> activateProcess(@PathVariable String id) {

        workflowCoreService.activateProcessInstance(id);
        return EnhancedResult.success(null);
    }

    /**
     * 获取流程流转时间轴 (统一列表，时间倒序)
     * GET /api/workflow/instances/{id}/timeline
     *
     * @param id 流程实例ID
     * @return EnhancedResult<List<FlowNodeRecordVO>> 流程节点流转记录列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}/timeline")
    public EnhancedResult<List<FlowNodeRecordVO>> getProcessTimeline(@PathVariable String id) {

        return EnhancedResult.success(workflowQueryService.getProcessTimeline(id));
    }
}
