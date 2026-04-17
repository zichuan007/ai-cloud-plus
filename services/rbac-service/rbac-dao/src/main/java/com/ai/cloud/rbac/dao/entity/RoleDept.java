package com.ai.cloud.rbac.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色 - 部门关联实体类 对应数据库表 sys_role_dept
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role_dept")
public class RoleDept extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 角色 ID */
    @TableField("role_id")
    private Long roleId;

    /** 部门 ID */
    @TableField("dept_id")
    private Long deptId;

    /** 租户 ID */
    @TableField("tenant_id")
    private Long tenantId;
}
