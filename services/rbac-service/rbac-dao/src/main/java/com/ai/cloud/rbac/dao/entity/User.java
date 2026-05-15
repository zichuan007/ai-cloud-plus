package com.ai.cloud.rbac.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;

import com.ai.cloud.common.core.annotation.Sensitive;
import com.ai.cloud.common.core.entity.BaseEntity;
import com.ai.cloud.common.core.enums.DesensitizedType;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户实体类. 对应数据库表 sys_user，存储系统用户基本信息.
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class User extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 工号（自动生成：EMP+年月+4位序号，如EMP2026040001） */
    private String userNo;

    /** 用户名 */
    private String username;

    /** 密码 */
    @JsonIgnore private String password;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    @Sensitive(type = DesensitizedType.EMAIL)
    private String email;

    /** 手机号 */
    @Sensitive(type = DesensitizedType.PHONE)
    private String phone;

    /** 飞书 Open ID */
    private String feishuOpenId;

    /** 钉钉 User ID */
    private String dingtalkUserid;

    /** 头像 */
    private String avatar;

    /** 性别：0-未知，1-男，2-女 */
    private Integer gender;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 部门ID */
    private Long departmentId;

    /** 最后登录IP */
    private String loginIp;

    /** 最后登录时间 */
    private java.time.LocalDateTime loginDate;

    /** 角色ID（逗号分隔多个角色，非数据库字段） */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String roleIds;
}
