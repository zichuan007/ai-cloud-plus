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
 * @since 2026-04-02 01:20
 */
public interface IRoleService extends IService<Role> {

    /** 获取角色的自定义部门 ID 列表 */
    List<Long> getRoleDeptIds(Long roleId);

    /** 更新角色数据权限范围 */
    void updateRoleDataScope(RoleDataScopeDTO dto);
}
