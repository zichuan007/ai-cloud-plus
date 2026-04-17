package com.ai.cloud.workflow.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.common.core.annotation.DataScope;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;

/**
 * 流程实例视图Mapper接口 对应数据库表 wf_process_instances_view
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
@DataScope(deptAlias = "", userAlias = "")
public interface WfProcessInstancesViewMapper extends BaseMapper<WfProcessInstancesView> {
    // 继承BaseMapper，自动获得CRUD方法
}
