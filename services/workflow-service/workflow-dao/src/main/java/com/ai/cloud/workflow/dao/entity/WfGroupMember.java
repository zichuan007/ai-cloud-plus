package com.ai.cloud.workflow.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 审批组成员实体类 对应数据库表 wf_group_member
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Data
@Accessors(chain = true)
@TableName("wf_group_member")
public class WfGroupMember {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("group_id")
    private Long groupId;

    /** 成员类型: USER/ROLE/DEPT */
    @TableField("member_type")
    private String memberType;

    @TableField("member_id")
    private Long memberId;

    @TableField("member_name")
    private String memberName;

    @TableField("priority")
    private Integer priority;

    @TableField("status")
    private Integer status;

    @TableField("tenant_id")
    private Long tenantId;
}
