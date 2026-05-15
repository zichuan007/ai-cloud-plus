package com.ai.cloud.workflow.api.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.api.dto.RbacUserDto;

/**
 * RBAC 服务 Feign 客户端 (V2.0 扩展版) 用于工作流服务调用 RBAC 服务获取用户信息
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@FeignClient(
        name = "rbac-service",
        path = "/rbac/users",
        contextId = "rbacUserClient",
        fallbackFactory = RbacUserClientFallbackFactory.class)
public interface IRbacUserClient {

    /** 根据 ID 查询用户 */
    @GetMapping("/{id}")
    EnhancedResult<RbacUserDto> getUserById(@PathVariable("id") Long id);

    /** 根据用户名查询用户 */
    @GetMapping("/username/{username}")
    EnhancedResult<RbacUserDto> getUserByUsername(@PathVariable("username") String username);

    /** 批量查询用户 */
    @PostMapping("/batch-query")
    EnhancedResult<List<RbacUserDto>> batchGetUsers(@RequestBody List<Long> userIds);

    /** 根据角色 ID 列表查询用户 用于 ROLE 审批策略 */
    @PostMapping("/by-roles")
    EnhancedResult<List<RbacUserDto>> getUsersByRoleIds(@RequestBody List<Long> roleIds);

    /**
     * 获取指定用户的部门主管 用于 DEPT_LEADER 审批策略
     *
     * @param userId 用户 ID
     * @param level 主管层级（1=直接主管，2=上上级）
     */
    @GetMapping("/{userId}/dept-leader")
    EnhancedResult<RbacUserDto> getDeptLeader(
            @PathVariable("userId") Long userId, @RequestParam("level") int level);
}
