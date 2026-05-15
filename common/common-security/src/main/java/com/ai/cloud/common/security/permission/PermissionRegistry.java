package com.ai.cloud.common.security.permission;

import java.util.List;

/**
 * 权限注册表接口 各服务实现此接口，集中声明本服务的 URL→权限映射
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
public interface PermissionRegistry {

    /**
     * 返回本服务的 URL→权限映射列表
     *
     * @return 映射列表
     */
    List<PermissionMapping> getMappings();
}
