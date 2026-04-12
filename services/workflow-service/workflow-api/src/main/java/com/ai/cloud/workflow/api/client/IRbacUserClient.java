package com.ai.cloud.workflow.api.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.api.dto.RbacUserDto;

/**
 * RBAC 服务 Feign 客户端 用于工作流服务调用 RBAC 服务获取用户信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@FeignClient(name = "rbac-service", path = "/users", contextId = "rbacUserClient")
public interface IRbacUserClient {

    /** 根据 ID 查询用户 */
    @GetMapping("/{id}")
    EnhancedResult<RbacUserDto> getUserById(@PathVariable("id") Long id);

    /** 根据用户名查询用户 */
    @GetMapping("/username/{username}")
    EnhancedResult<RbacUserDto> getUserByUsername(@PathVariable("username") String username);

    /** 批量查询用户（通过 POST 请求传入 ID 列表） 注意：RBAC 服务当前没有批量查询 API，这里先定义，后续可在 RBAC 服务补充 */
    @PostMapping("/batch-query")
    EnhancedResult<List<RbacUserDto>> batchGetUsers(@RequestBody List<Long> userIds);
}
