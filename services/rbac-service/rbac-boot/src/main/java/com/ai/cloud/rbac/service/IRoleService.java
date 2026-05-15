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
     * 查询用户数据权限关联的部门 ID 列表 - dataScope=3 时：返回本部门及所有下级部门 ID - dataScope=5 时：返回角色自定义关联的部门 ID - 其他情况：返回
     * null
     *
     * @param userId 用户 ID
     * @param dataScope 数据权限范围
     * @return 部门 ID 列表
     * @author libin
     * @date 2026-04-19 00:00
     */
    List<Long> getUserDataScopeDeptIds(Long userId, Integer dataScope);

    /**
     * 分配角色权限（事务保护，删旧关联 + 批量插入）
     *
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     * @author libin
     * @date 2026-05-14 00:00
     */
    void assignPermissions(Long roleId, List<Long> menuIds);

    /**
     * 判断用户是否拥有管理员角色
     *
     * @param userId 用户 ID
     * @return 是否管理员
     * @author libin
     * @date 2026-05-14 00:00
     */
    boolean isUserAdmin(Long userId);

    /**
     * 删除角色及其关联数据（事务保护）
     *
     * @param id 角色 ID
     * @return 是否删除成功
     */
    boolean deleteRoleWithCascade(Long id);

    /**
     * 批量删除角色及其关联数据（事务保护）
     *
     * @param ids 角色 ID 列表
     * @return 是否删除成功
     */
    boolean batchDeleteRolesWithCascade(List<Long> ids);

    /**
     * 分配角色用户（事务保护，先去重再批量插入）
     *
     * @param roleId 角色 ID
     * @param userIds 用户 ID 列表
     */
    void assignUsers(Long roleId, List<Long> userIds);
}
