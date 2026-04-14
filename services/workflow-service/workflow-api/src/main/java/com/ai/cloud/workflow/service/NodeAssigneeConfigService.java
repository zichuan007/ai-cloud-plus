package com.ai.cloud.workflow.service;

import java.util.List;

import com.ai.cloud.workflow.dao.entity.WfNodeAssigneeConfig;

/**
 * 节点审批人配置服务接口
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
public interface NodeAssigneeConfigService {

    /** 创建节点配置 */
    WfNodeAssigneeConfig create(WfNodeAssigneeConfig config);

    /** 更新节点配置 */
    WfNodeAssigneeConfig update(WfNodeAssigneeConfig config);

    /** 删除节点配置（逻辑删除） */
    void delete(Long id);

    /** 根据 ID 查询 */
    WfNodeAssigneeConfig getById(Long id);

    /** 根据流程定义 Key 和节点 ID 查询 */
    WfNodeAssigneeConfig getByProcessNode(String processDefKey, String nodeId);

    /** 根据流程定义 Key 查询所有节点配置 */
    List<WfNodeAssigneeConfig> listByProcessDefKey(String processDefKey);

    /** 批量保存节点配置（用于流程部署时） */
    void batchSave(String processDefKey, List<WfNodeAssigneeConfig> configs);
}
