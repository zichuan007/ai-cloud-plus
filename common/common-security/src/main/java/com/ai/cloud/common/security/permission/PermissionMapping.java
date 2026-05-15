package com.ai.cloud.common.security.permission;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * URL → 权限标识映射条目
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Data
@AllArgsConstructor
public class PermissionMapping {

    /** Ant 风格 URL 模式 (如 /rbac/users/page) */
    private String urlPattern;

    /** HTTP 方法 (GET/POST/PUT/DELETE，* 表示任意) */
    private String httpMethod;

    /** 权限标识 (如 sys:user:list) */
    private String permission;
}
