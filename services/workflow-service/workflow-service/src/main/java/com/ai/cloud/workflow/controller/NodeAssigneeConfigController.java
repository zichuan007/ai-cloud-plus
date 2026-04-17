package com.ai.cloud.workflow.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.dao.entity.WfNodeAssigneeConfig;
import com.ai.cloud.workflow.service.NodeAssigneeConfigService;

import lombok.RequiredArgsConstructor;

/**
 * 节点审批人配置控制器
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@RestController
@RequestMapping("/workflow/node-configs")
@RequiredArgsConstructor
public class NodeAssigneeConfigController {
    private final NodeAssigneeConfigService nodeAssigneeConfigService;

    /**
     * 创建节点配置
     *
     * @param config 节点审批人配置信息
     * @return EnhancedResult<WfNodeAssigneeConfig> 创建后的配置对象
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping
    public EnhancedResult<WfNodeAssigneeConfig> create(@RequestBody WfNodeAssigneeConfig config) {
        return EnhancedResult.success(nodeAssigneeConfigService.create(config));
    }

    /**
     * 更新节点配置
     *
     * @param id 节点配置ID
     * @param config 节点审批人配置信息
     * @return EnhancedResult<WfNodeAssigneeConfig> 更新后的配置对象
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}")
    public EnhancedResult<WfNodeAssigneeConfig> update(
            @PathVariable Long id, @RequestBody WfNodeAssigneeConfig config) {
        config.setId(id);
        return EnhancedResult.success(nodeAssigneeConfigService.update(config));
    }

    /**
     * 删除节点配置
     *
     * @param id 节点配置ID
     * @return EnhancedResult<Void> 删除结果
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    public EnhancedResult<Void> delete(@PathVariable Long id) {
        nodeAssigneeConfigService.delete(id);
        return EnhancedResult.success();
    }

    /**
     * 查询节点配置详情
     *
     * @param id 节点配置ID
     * @return EnhancedResult<WfNodeAssigneeConfig> 节点配置详情
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}")
    public EnhancedResult<WfNodeAssigneeConfig> getById(@PathVariable Long id) {
        return EnhancedResult.success(nodeAssigneeConfigService.getById(id));
    }

    /**
     * 根据流程定义 Key 和节点 ID 查询
     *
     * @param processDefKey 流程定义KEY
     * @param nodeId 节点ID
     * @return EnhancedResult<WfNodeAssigneeConfig> 节点配置详情
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/process/{processDefKey}/node/{nodeId}")
    public EnhancedResult<WfNodeAssigneeConfig> getByProcessNode(
            @PathVariable String processDefKey, @PathVariable String nodeId) {
        return EnhancedResult.success(
                nodeAssigneeConfigService.getByProcessNode(processDefKey, nodeId));
    }

    /**
     * 根据流程定义 Key 查询所有节点配置
     *
     * @param processDefKey 流程定义KEY
     * @return EnhancedResult<List<WfNodeAssigneeConfig>> 节点配置列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/process/{processDefKey}")
    public EnhancedResult<List<WfNodeAssigneeConfig>> listByProcessDefKey(
            @PathVariable String processDefKey) {
        return EnhancedResult.success(nodeAssigneeConfigService.listByProcessDefKey(processDefKey));
    }

    /**
     * 批量保存节点配置
     *
     * @param processDefKey 流程定义KEY
     * @param configs 节点配置列表
     * @return EnhancedResult<Void> 保存结果
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch/{processDefKey}")
    public EnhancedResult<Void> batchSave(
            @PathVariable String processDefKey, @RequestBody List<WfNodeAssigneeConfig> configs) {
        nodeAssigneeConfigService.batchSave(processDefKey, configs);
        return EnhancedResult.success();
    }
}
