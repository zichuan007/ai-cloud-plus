package com.ai.cloud.workflow.api.vo;

import java.util.Date;

import lombok.Data;

/**
 * 任务视图对象 - 用于工作流模块中展示任务信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@Data
public class TaskVO {
    /** 任务唯一标识ID */
    private String id;

    /** 任务名称 */
    private String name;

    /** 任务处理人 */
    private String assignee;

    /** 任务创建时间 */
    private Date createTime;

    /** 是否为组候选任务（未签收） */
    private Boolean isGroupTask;
}
