package com.ai.cloud.workflow.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.workflow.dao.entity.WfGroupMembers;

/**
 * 审批组成员 Mapper 接口 对应数据库表 wf_group_members
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface WfGroupMembersMapper extends BaseMapper<WfGroupMembers> {

    /** 根据审批组 ID 查询成员 */
    @Select(
            "SELECT * FROM wf_group_members WHERE group_id = #{groupId} AND delete_flag = 0 ORDER"
                    + " BY priority ASC")
    List<WfGroupMembers> selectByGroupId(@Param("groupId") Long groupId);

    /** 根据审批组 ID 删除成员 */
    @Delete("DELETE FROM wf_group_members WHERE group_id = #{groupId}")
    int deleteByGroupId(@Param("groupId") Long groupId);
}
