package com.ai.cloud.workflow.dao.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.workflow.dao.entity.WfApprovalGroup;

/**
 * 审批组Mapper接口 对应数据库表 wf_approval_group
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface WfApprovalGroupMapper extends BaseMapper<WfApprovalGroup> {

    /** 根据审批组编码查询 */
    @Select("SELECT * FROM wf_approval_groups WHERE group_code = #{groupCode} AND delete_flag = 0")
    WfApprovalGroup selectByGroupCode(@Param("groupCode") String groupCode);
}
