package com.ai.cloud.workflow.api.vo;

import java.util.Date;

import lombok.Data;

/** 任务视图对象 */
@Data
public class TaskVO {
    private String id;
    private String name;
    private String assignee;
    private Date createTime;

    /** 是否为组候选任务（未签收） */
    private Boolean isGroupTask;
}
