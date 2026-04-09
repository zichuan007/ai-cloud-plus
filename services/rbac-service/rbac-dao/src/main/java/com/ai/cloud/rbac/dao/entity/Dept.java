package com.ai.cloud.rbac.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.ai.cloud.common.core.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门实体类 对应数据库表 sys_dept
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dept")
public class Dept extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 部门名称 */
    private String deptName;

    /** 父级ID */
    private Long parentId;

    /** 排序 */
    private Integer sort;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 描述 */
    private String description;

    /** 子部门列表 (非数据库字段，用于树形结构返回) */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<Dept> children;
}
