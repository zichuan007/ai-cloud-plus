package com.ai.cloud.workflow.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.workflow.dao.entity.WfGroupMembers;

/**
 * 审批组成员Mapper接口 对应数据库表 wf_group_members
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface WfGroupMembersMapper extends BaseMapper<WfGroupMembers> {

    /** 根据审批组ID查询成员 */
    List<WfGroupMembers> selectByGroupId(@Param("groupId") Long groupId);

    /** 根據审批组ID删除成员 */
    int deleteByGroupId(@Param("groupId") Long groupId);
}
