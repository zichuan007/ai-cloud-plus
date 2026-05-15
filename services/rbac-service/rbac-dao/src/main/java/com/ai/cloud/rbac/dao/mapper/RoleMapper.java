package com.ai.cloud.rbac.dao.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.rbac.dao.entity.Role;

/**
 * 角色 Mapper 接口 对应数据库表 sys_role
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    /**
     * 查询用户的最大数据权限范围（取角色中 dataScope 最小的值）
     *
     * @param userId 用户 ID
     * @return 数据权限范围 (1=全部, 2=本部门, 3=本部门及下级, 4=仅本人, 5=自定义)
     */
    Integer selectMaxDataScopeByUserId(@Param("userId") Long userId);
}
