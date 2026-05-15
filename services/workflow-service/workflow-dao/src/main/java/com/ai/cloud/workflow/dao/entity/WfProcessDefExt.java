package com.ai.cloud.workflow.dao.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;

import lombok.Data;

/**
 * 流程定义业务扩展表实体类 对应数据库表 wf_process_def_ext，补充 Flowable 原生表的业务属性
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Data
@TableName("wf_process_def_ext")
public class WfProcessDefExt implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** Flowable 流程定义 ID */
    @TableField("process_def_id")
    private String processDefId;

    /** 流程定义 Key */
    @TableField("process_def_key")
    private String processDefKey;

    /** 流程名称 */
    @TableField("process_name")
    private String processName;

    /** 业务分类 (人事/财务/行政) */
    @TableField("category")
    private String category;

    /** 业务表单 URL 或 Form Key */
    @TableField("form_url")
    private String formUrl;

    /** 流程图标 URL */
    @TableField("icon_url")
    private String iconUrl;

    /** 是否可见 (0-隐藏 1-可见) */
    @TableField("is_visible")
    private Integer isVisible;

    /** 排序权重 */
    @TableField("sort_order")
    private Integer sortOrder;

    /** 租户 ID */
    @TableField("tenant_id")
    private String tenantId;

    /** 创建人 ID */
    @TableField("create_user_id")
    private String createUserId;

    /** 创建人工号 */
    @TableField("create_user_no")
    private String createUserNo;

    /** 创建人姓名 */
    @TableField("create_user_name")
    private String createUserName;

    /** 创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;

    /** 更新人 ID */
    @TableField("update_user_id")
    private String updateUserId;

    /** 更新人工号 */
    @TableField("update_user_no")
    private String updateUserNo;

    /** 更新人姓名 */
    @TableField("update_user_name")
    private String updateUserName;

    /** 更新时间 */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /** 逻辑删除 (0/1) */
    @TableField("delete_flag")
    private Integer deleteFlag;

    /** 数据状态 (0/1) */
    @TableField("valid_status")
    private Integer validStatus;

    /** 链路追踪 ID */
    @TableField("trace_id")
    private String traceId;

    /** 备注 */
    @TableField("remark")
    private String remark;

    /** 乐观锁版本号 */
    @Version
    @TableField("data_version")
    private Integer dataVersion;
}
