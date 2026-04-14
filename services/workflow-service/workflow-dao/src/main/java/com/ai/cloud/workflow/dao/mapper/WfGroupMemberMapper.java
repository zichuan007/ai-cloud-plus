package com.ai.cloud.workflow.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.workflow.dao.entity.WfGroupMember;

/**
 * 审批组成员 Mapper 对应数据库表 wf_group_member
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Mapper
public interface WfGroupMemberMapper extends BaseMapper<WfGroupMember> {

    /** 根据审批组 ID 查询成员 */
    @Select(
            "SELECT * FROM wf_group_member WHERE group_id = #{groupId} AND status = 1 ORDER BY"
                    + " priority DESC")
    List<WfGroupMember> selectByGroupId(@Param("groupId") Long groupId);

    /** 根据审批组 ID 删除成员 */
    @Delete("DELETE FROM wf_group_member WHERE group_id = #{groupId}")
    int deleteByGroupId(@Param("groupId") Long groupId);
}
