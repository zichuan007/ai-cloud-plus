package com.ai.cloud.workflow.dao.entity;

import com.baomidou.mybatisplus.annotation.*;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 工作流流程节点审批组关联实体类 对应数据库表 wf_process_node_groups，用于关联流程定义中的节点与审批组
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_process_node_groups")
public class WfProcessNodeGroups extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 流程定义KEY */
    @TableField("process_definition_key")
    private String processDefinitionKey;

    /** 节点ID */
    @TableField("node_id")
    private String nodeId;

    /** 节点名称 */
    @TableField("node_name")
    private String nodeName;

    /** 审批组ID */
    @TableField("group_id")
    private Long groupId;

    /** 组类型：APPROVER-审批人, CC-抄送 */
    @TableField("group_type")
    private String groupType;

    /** 条件表达式 */
    @TableField("condition_expression")
    private String conditionExpression;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
}
