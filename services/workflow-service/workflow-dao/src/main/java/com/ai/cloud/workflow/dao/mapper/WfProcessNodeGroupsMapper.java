package com.ai.cloud.workflow.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.workflow.dao.entity.WfProcessNodeGroups;

/**
 * 流程节点审批组关联Mapper接口 对应数据库表 wf_process_node_groups
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface WfProcessNodeGroupsMapper extends BaseMapper<WfProcessNodeGroups> {

    /** 根据流程定义和节点ID查询节点配置 */
    List<WfProcessNodeGroups> selectByProcessNode(
            @Param("processDefinitionKey") String processDefinitionKey,
            @Param("nodeId") String nodeId);

    /** 根据流程定义查询所有节点配置 */
    List<WfProcessNodeGroups> selectByProcessDefinition(
            @Param("processDefinitionKey") String processDefinitionKey);

    /** 根据流程定义、节点ID和审批组ID查询配置 */
    WfProcessNodeGroups selectByNodeAndGroup(
            @Param("processDefinitionKey") String processDefinitionKey,
            @Param("nodeId") String nodeId,
            @Param("approvalGroupId") Long approvalGroupId);

    /** 根据流程定义、节点ID和审批组ID删除配置 */
    int deleteByNodeAndGroup(
            @Param("processDefinitionKey") String processDefinitionKey,
            @Param("nodeId") String nodeId,
            @Param("approvalGroupId") Long approvalGroupId);
}
