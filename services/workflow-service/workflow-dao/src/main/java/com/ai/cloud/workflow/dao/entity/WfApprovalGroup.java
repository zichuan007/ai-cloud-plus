package com.ai.cloud.workflow.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 工作流审批组实体类 对应数据库表 wf_approval_groups，用于管理审批流程中的审批组
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_approval_groups")
public class WfApprovalGroup extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 审批组编码 */
    @TableField("group_code")
    private String groupCode;

    /** 审批组名称 */
    @TableField("group_name")
    private String groupName;

    /** 审批组类型：STATIC-静态组,DYNAMIC-动态组 */
    @TableField("group_type")
    private String groupType;

    /** 条件表达式 */
    @TableField("condition_expression")
    private String conditionExpression;

    /** 任务分配策略：ROUND_ROBIN-轮询,LOAD_BALANCE-负载均衡,PRIORITY-优先级,ALL-全部分配 */
    @TableField("assignment_strategy")
    private String assignmentStrategy;

    /** 最大审批人数 */
    @TableField("max_assignees")
    private Integer maxAssignees;

    /** 最小审批人数 */
    @TableField("min_assignees")
    private Integer minAssignees;

    /** 状态：0-禁用，1-启用 */
    @TableField("status")
    private Integer status;

    /** 描述 */
    @TableField("description")
    private String description;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
}
