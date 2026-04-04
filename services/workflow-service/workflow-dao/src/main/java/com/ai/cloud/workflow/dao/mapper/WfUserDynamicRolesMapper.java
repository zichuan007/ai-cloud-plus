package com.ai.cloud.workflow.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.workflow.dao.entity.WfUserDynamicRoles;

/**
 * 用户动态角色Mapper接口 对应数据库表 wf_user_dynamic_roles
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface WfUserDynamicRolesMapper extends BaseMapper<WfUserDynamicRoles> {
    // 继承BaseMapper，自动获得CRUD方法
}
