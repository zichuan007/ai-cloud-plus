package com.ai.cloud.workflow.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.workflow.dao.entity.WfNodeAssigneeConfig;

/** 节点审批人配置 Mapper */
@Mapper
public interface WfNodeAssigneeConfigMapper extends BaseMapper<WfNodeAssigneeConfig> {

    /** 根据流程定义 Key 和节点 ID 查询配置 */
    @Select(
            "SELECT * FROM wf_node_assignee_config WHERE process_def_key = #{processDefKey} AND"
                    + " node_id = #{nodeId} AND delete_flag = 0")
    WfNodeAssigneeConfig selectByProcessNode(
            @Param("processDefKey") String processDefKey, @Param("nodeId") String nodeId);

    /** 根据流程定义 Key 查询所有节点配置 */
    @Select(
            "SELECT * FROM wf_node_assignee_config WHERE process_def_key = #{processDefKey} AND"
                    + " delete_flag = 0 ORDER BY node_id")
    List<WfNodeAssigneeConfig> selectByProcessDefKey(@Param("processDefKey") String processDefKey);
}
