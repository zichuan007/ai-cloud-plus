package com.ai.cloud.rbac.dao.mapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.rbac.dao.entity.User;

/**
 * 用户 Mapper 接口 对应数据库表 sys_user
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户信息
     *
     * @param username 用户名
     * @return 用户信息
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 根据用户ID查询角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询角色ID列表
     *
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询权限列表
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    List<String> selectPermissionsByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询用户ID列表
     *
     * @param roleId 角色ID
     * @return 用户ID列表
     */
    List<Long> selectUserIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据多个角色ID批量查询用户列表
     *
     * @param roleIds 角色ID列表
     * @return 用户列表
     */
    List<User> selectUsersByRoleIds(@Param("roleIds") List<Long> roleIds);

    /**
     * 查询指定用户的部门主管
     *
     * @param userId 用户ID
     * @return 部门主管用户
     */
    User selectDeptLeaderByUserId(@Param("userId") Long userId);

    /**
     * 按日期范围统计用户注册数量
     *
     * @param startDate 开始日期（含）
     * @param endDate 结束日期（不含）
     * @return 每日统计列表 (date, count)
     */
    List<Map<String, Object>> selectUserCountByDateRange(
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
