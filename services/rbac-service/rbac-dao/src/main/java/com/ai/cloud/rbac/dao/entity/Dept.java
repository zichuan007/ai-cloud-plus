package com.ai.cloud.rbac.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/** 部门实体类 对应数据库表 sys_department */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_department")
public class Dept extends BaseEntity {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 部门名称 */
    @TableField("name")
    private String name;

    /** 父级 ID */
    private Long parentId;

    /** 显示顺序 */
    private Integer sort;

    /** 状态 (0-停用 1-正常) */
    private Integer status;

    /** 负责人用户 ID */
    private Long leaderUserId;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 子部门列表 (非数据库字段，用于树形结构返回) */
    @TableField(exist = false)
    private java.util.List<Dept> children;
}
