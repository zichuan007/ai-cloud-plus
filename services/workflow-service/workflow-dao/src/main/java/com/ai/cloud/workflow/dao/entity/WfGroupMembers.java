package com.ai.cloud.workflow.dao.entity;

import com.baomidou.mybatisplus.annotation.*;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 工作流审批组成员实体类 对应数据库表 wf_group_members，用于存储审批组中的成员信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_group_members")
public class WfGroupMembers extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 审批组ID */
    @TableField("group_id")
    private Long groupId;

    /** 成员类型：USER-用户,ROLE-角色,DEPT-部门,POSITION-职位 */
    @TableField("member_type")
    private String memberType;

    /** 成员ID */
    @TableField("member_id")
    private Long memberId;

    /** 成员名称 */
    @TableField("member_name")
    private String memberName;

    /** 优先级（数值越大越优先） */
    @TableField("priority")
    private Integer priority;

    /** 状态：0-禁用，1-启用 */
    @TableField("status")
    private Integer status;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
}
