package com.ai.cloud.workflow.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.workflow.api.vo.UnifiedTaskVO;
import com.ai.cloud.workflow.common.exception.WorkflowException;
import com.ai.cloud.workflow.dao.entity.WfTask;
import com.ai.cloud.workflow.dao.entity.WfUnifiedTask;
import com.ai.cloud.workflow.dao.mapper.WfTaskMapper;
import com.ai.cloud.workflow.dao.mapper.WfUnifiedTaskMapper;
import com.ai.cloud.workflow.gateway.ProcessEngineGateway;
import com.ai.cloud.workflow.service.UnifiedTaskFacadeService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 统一待办门面服务实现类
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UnifiedTaskFacadeServiceImpl implements UnifiedTaskFacadeService {

    private final WfTaskMapper wfTaskMapper; // 内部任务表 (V2.0)
    private final WfUnifiedTaskMapper wfUnifiedTaskMapper; // 外部任务表 (V2.1)
    private final ProcessEngineGateway processEngineGateway; // Flowable 网关
    private final KafkaTemplate<String, Object> kafkaTemplate; // Kafka 消息发送器

    @Override
    public List<UnifiedTaskVO> queryUnifiedPendingTasks(
            String assigneeId, String appCode, int page, int size) {
        List<UnifiedTaskVO> allTasks = new ArrayList<>();

        // 1. 查询内部任务 (Flowable 同步的 wf_task)
        // 如果没有指定 appCode 或者指定为 INTERNAL，则查询内部任务
        if (appCode == null || "INTERNAL".equals(appCode)) {
            LambdaQueryWrapper<WfTask> internalQuery = new LambdaQueryWrapper<>();
            internalQuery
                    .eq(WfTask::getAssigneeId, assigneeId)
                    .eq(WfTask::getStatus, "PENDING")
                    .eq(WfTask::getDeleteFlag, 0)
                    .orderByDesc(WfTask::getCreateTime);

            // 注意：这里简单查询，实际生产环境建议分页查询以优化性能
            List<WfTask> internalTasks = wfTaskMapper.selectList(internalQuery);
            allTasks.addAll(
                    internalTasks.stream()
                            .map(this::convertInternalToVO)
                            .collect(Collectors.toList()));
        }

        // 2. 查询外部任务 (业务系统推送的 wf_unified_task)
        // 如果没有指定 appCode 或者指定不为 INTERNAL，则查询外部任务
        if (appCode == null || !"INTERNAL".equals(appCode)) {
            LambdaQueryWrapper<WfUnifiedTask> externalQuery = new LambdaQueryWrapper<>();
            externalQuery
                    .eq(WfUnifiedTask::getAssigneeId, assigneeId)
                    .eq(WfUnifiedTask::getStatus, "PENDING")
                    .eq(appCode != null, WfUnifiedTask::getAppCode, appCode)
                    .eq(WfUnifiedTask::getDeleteFlag, 0)
                    .orderByDesc(WfUnifiedTask::getCreateTime);

            List<WfUnifiedTask> externalTasks = wfUnifiedTaskMapper.selectList(externalQuery);
            allTasks.addAll(
                    externalTasks.stream()
                            .map(this::convertExternalToVO)
                            .collect(Collectors.toList()));
        }

        // 3. 内存排序 (优先级 > 截止时间 > 创建时间)
        // 注意：如果数据量极大，应在数据库层进行排序和分页
        return allTasks.stream()
                .sorted(
                        (t1, t2) -> {
                            // 优先级权重
                            int p1 = getPriorityWeight(t1.getPriority());
                            int p2 = getPriorityWeight(t2.getPriority());
                            if (p1 != p2) return p2 - p1; // 降序

                            // 截止时间
                            if (t1.getDueTime() != null && t2.getDueTime() != null) {
                                int cmp = t1.getDueTime().compareTo(t2.getDueTime());
                                if (cmp != 0) return cmp;
                            } else if (t1.getDueTime() != null) {
                                return -1;
                            } else if (t2.getDueTime() != null) {
                                return 1;
                            }

                            // 创建时间
                            return t1.getCreateTime().compareTo(t2.getCreateTime());
                        })
                .skip((long) (page - 1) * size)
                .limit(size)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unifiedApprove(
            String taskId,
            String sourceType,
            String appCode,
            String action,
            String comment,
            String operatorId) {
        if ("INTERNAL".equals(sourceType)) {
            // 内部任务：直接驱动 Flowable 引擎
            log.info("路由到内部引擎审批: taskId={}", taskId);
            Map<String, Object> variables = new HashMap<>();
            variables.put("result", action.toLowerCase());
            variables.put("approvalComment", comment);
            variables.put("approvalAction", action);
            processEngineGateway.completeTask(taskId, variables);
        } else {
            // 外部任务：更新聚合表状态 + 触发回调 (此处简化为直接更新，实际应走 MQ)
            log.info("路由到外部系统审批: taskId={}, appCode={}", taskId, appCode);
            if (appCode == null) {
                throw new WorkflowException("外部任务审批必须提供 appCode");
            }

            LambdaQueryWrapper<WfUnifiedTask> query = new LambdaQueryWrapper<>();
            query.eq(WfUnifiedTask::getAppCode, appCode)
                    .eq(WfUnifiedTask::getBizTaskId, taskId)
                    .eq(WfUnifiedTask::getDeleteFlag, 0);

            WfUnifiedTask task = wfUnifiedTaskMapper.selectOne(query);
            if (task == null) {
                throw new WorkflowException("外部任务不存在: " + taskId);
            }

            task.setStatus("COMPLETED");
            task.setFinishTime(LocalDateTime.now());
            task.setRemark(comment);
            wfUnifiedTaskMapper.updateById(task);

            // 事务提交后再发送 Kafka 消息，避免事务回滚但消息已发出
            String topic = "workflow.task.approved";
            String kafkaKey = appCode + ":" + taskId;
            Map<String, Object> message = new HashMap<>();
            message.put("bizTaskId", taskId);
            message.put("appCode", appCode);
            message.put("action", action);
            message.put("comment", comment);
            message.put("operatorId", operatorId);
            message.put("finishTime", LocalDateTime.now());

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            kafkaTemplate.send(topic, kafkaKey, message);
                            log.info("已投递审批完成 Kafka 消息: topic={}, key={}", topic, kafkaKey);
                        }
                    });
        }
    }

    private UnifiedTaskVO convertInternalToVO(WfTask task) {
        UnifiedTaskVO vo = new UnifiedTaskVO();
        vo.setTaskId(task.getTaskId());
        vo.setSourceType("INTERNAL");
        vo.setTitle(task.getNodeName());
        vo.setSummary("流程实例：" + task.getProcessInstanceId());
        vo.setAssigneeId(task.getAssigneeId());
        vo.setAssigneeName(task.getAssigneeName());
        vo.setStatus(task.getStatus());
        vo.setPriority("NORMAL"); // 内部任务默认优先级，可根据业务扩展
        vo.setDueTime(null);
        vo.setCreateTime(task.getCreateTime());
        // 内部任务详情链接通常由前端根据 processDefKey 动态生成
        vo.setBizDetailUrl("/workflow/instance-detail/" + task.getProcessInstanceId());
        return vo;
    }

    private UnifiedTaskVO convertExternalToVO(WfUnifiedTask task) {
        UnifiedTaskVO vo = new UnifiedTaskVO();
        vo.setTaskId(task.getBizTaskId());
        vo.setSourceType("EXTERNAL");
        vo.setAppCode(task.getAppCode());
        vo.setBizType(task.getBizType());
        vo.setTitle(task.getTitle());
        vo.setSummary(task.getSummary());
        vo.setAssigneeId(task.getAssigneeId());
        vo.setAssigneeName(task.getAssigneeName());
        vo.setStatus(task.getStatus());
        vo.setPriority(task.getPriority());
        vo.setBizDetailUrl(task.getBizDetailUrl());
        vo.setDueTime(task.getDueTime());
        vo.setCreateTime(task.getCreateTime());
        return vo;
    }

    private int getPriorityWeight(String priority) {
        if (priority == null) return 0;
        switch (priority.toUpperCase()) {
            case "URGENT":
                return 4;
            case "HIGH":
                return 3;
            case "NORMAL":
                return 2;
            case "LOW":
                return 1;
            default:
                return 0;
        }
    }
}
