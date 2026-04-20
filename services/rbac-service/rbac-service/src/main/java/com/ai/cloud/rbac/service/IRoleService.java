package com.ai.cloud.rbac.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.rbac.api.dto.RoleDataScopeDTO;
import com.ai.cloud.rbac.dao.entity.Role;

/**
 * 角色服务接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
public interface IRoleService extends IService<Role> {

    /**
     * 获取角色的自定义部门 ID 列表
     *
     * @param roleId 角色ID
     * @return 部门 ID 列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    List<Long> getRoleDeptIds(Long roleId);

    /**
     * 更新角色数据权限范围
     *
     * @param dto 数据权限范围 DTO
     * @author libin
     * @date 2026-04-17 00:00
     */
    void updateRoleDataScope(RoleDataScopeDTO dto);

    /**
     * 查询用户的最大数据权限范围（取所有角色中 dataScope 最小的值，即权限最大值）
     *
     * @param userId 用户 ID
     * @return 数据权限范围 (1=全部, 2=本部门及下级, 3=本部门, 4=仅本人, 5=自定义)，无角色时返回 4
     * @author libin
     * @date 2026-04-19 00:00
     */
    Integer getUserMaxDataScope(Long userId);

    /**
     * 查询用户数据权限关联的部门 ID 列表
     * - dataScope=3 时：返回本部门及所有下级部门 ID
     * - dataScope=5 时：返回角色自定义关联的部门 ID
     * - 其他情况：返回 null
     *
     * @param userId 用户 ID
     * @param dataScope 数据权限范围
     * @return 部门 ID 列表
     * @author libin
     * @date 2026-04-19 00:00
     */
    List<Long> getUserDataScopeDeptIds(Long userId, Integer dataScope);
}
