package com.ai.cloud.rbac.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 角色 - 部门关联 Mapper
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Mapper
public interface RoleDeptMapper {

    /** 根据角色 ID 查询部门 ID 列表 */
    List<Long> selectDeptIdsByRoleId(@Param("roleId") Long roleId);

    /** 根据角色 ID 删除关联 */
    int deleteByRoleId(@Param("roleId") Long roleId);

    /** 批量插入角色 - 部门关联 */
    int insertBatch(
            @Param("roleId") Long roleId,
            @Param("deptIds") List<Long> deptIds,
            @Param("createUserId") String createUserId);
}
