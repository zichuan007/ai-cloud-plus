package com.ai.cloud.wechat.oas.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Component;

import com.ai.cloud.common.security.permission.PermissionMapping;
import com.ai.cloud.common.security.permission.PermissionRegistry;

/**
 * 微信公众号服务权限注册表 集中声明本服务所有受保护接口的 URL→权限映射
 *
 * <p>未在此注册的接口默认放行（登录即可访问），如看板统计接口
 *
 * <p>/wechat-oa/callback/** 由微信签名校验保护，不走本注册表
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-15
 */
@Component
public class WechatOaPermissionRegistry implements PermissionRegistry {

    @Override
    public List<PermissionMapping> getMappings() {
        return Arrays.asList(
                // ==================== 公众号账号管理（管理员） ====================
                new PermissionMapping("/wechat-oa/accounts/page", "GET", "wechat:account:list"),
                new PermissionMapping("/wechat-oa/accounts/{id}", "GET", "wechat:account:list"),
                new PermissionMapping("/wechat-oa/accounts", "POST", "wechat:account:add"),
                new PermissionMapping("/wechat-oa/accounts/{id}", "PUT", "wechat:account:edit"),
                new PermissionMapping(
                        "/wechat-oa/accounts/{id}", "DELETE", "wechat:account:delete"),
                new PermissionMapping(
                        "/wechat-oa/accounts/batch-delete", "POST", "wechat:account:delete"),
                new PermissionMapping(
                        "/wechat-oa/accounts/{id}/refresh-token", "POST", "wechat:account:token"),

                // ==================== 粉丝管理（管理员） ====================
                new PermissionMapping("/wechat-oa/fans/page", "GET", "wechat:fans:list"),
                new PermissionMapping("/wechat-oa/fans/{id}", "GET", "wechat:fans:list"),
                new PermissionMapping("/wechat-oa/fans/sync", "POST", "wechat:fans:sync"),
                new PermissionMapping("/wechat-oa/fans/{id}", "DELETE", "wechat:fans:delete"),
                new PermissionMapping("/wechat-oa/fans/batch-delete", "POST", "wechat:fans:delete"),

                // ==================== 图文管理（运营） ====================
                new PermissionMapping("/wechat-oa/articles/page", "GET", "wechat:article:list"),
                new PermissionMapping("/wechat-oa/articles/{id}", "GET", "wechat:article:list"),
                new PermissionMapping("/wechat-oa/articles/draft", "POST", "wechat:article:add"),
                new PermissionMapping("/wechat-oa/articles", "POST", "wechat:article:add"),
                new PermissionMapping("/wechat-oa/articles/{id}", "PUT", "wechat:article:edit"),
                new PermissionMapping(
                        "/wechat-oa/articles/{id}/publish", "POST", "wechat:article:publish"),
                new PermissionMapping(
                        "/wechat-oa/articles/{id}", "DELETE", "wechat:article:delete"),
                new PermissionMapping(
                        "/wechat-oa/articles/batch-delete", "POST", "wechat:article:delete"),

                // ==================== 素材管理（运营） ====================
                new PermissionMapping("/wechat-oa/materials/page", "GET", "wechat:material:list"),
                new PermissionMapping("/wechat-oa/materials/{id}", "GET", "wechat:material:list"),
                new PermissionMapping(
                        "/wechat-oa/materials/upload", "POST", "wechat:material:upload"),
                new PermissionMapping(
                        "/wechat-oa/materials/{id}/upload-to-wechat",
                        "POST",
                        "wechat:material:upload"),
                new PermissionMapping(
                        "/wechat-oa/materials/{id}", "DELETE", "wechat:material:delete"),
                new PermissionMapping(
                        "/wechat-oa/materials/batch-delete", "POST", "wechat:material:delete"),

                // ==================== 菜单管理（运营） ====================
                new PermissionMapping("/wechat-oa/menus/tree", "GET", "wechat:menu:list"),
                new PermissionMapping("/wechat-oa/menus/save", "POST", "wechat:menu:save"),
                new PermissionMapping(
                        "/wechat-oa/menus/{accountId}/publish", "POST", "wechat:menu:publish"),
                new PermissionMapping("/wechat-oa/menus/{id}", "DELETE", "wechat:menu:delete"),
                new PermissionMapping(
                        "/wechat-oa/menus/batch-delete", "POST", "wechat:menu:delete"),

                // ==================== 自动回复（运营） ====================
                new PermissionMapping(
                        "/wechat-oa/auto-reply-rules/page", "GET", "wechat:autoreply:list"),
                new PermissionMapping(
                        "/wechat-oa/auto-reply-rules/{id}", "GET", "wechat:autoreply:list"),
                new PermissionMapping(
                        "/wechat-oa/auto-reply-rules", "POST", "wechat:autoreply:add"),
                new PermissionMapping(
                        "/wechat-oa/auto-reply-rules/{id}", "PUT", "wechat:autoreply:edit"),
                new PermissionMapping(
                        "/wechat-oa/auto-reply-rules/{id}/toggle", "PUT", "wechat:autoreply:edit"),
                new PermissionMapping(
                        "/wechat-oa/auto-reply-rules/{id}", "DELETE", "wechat:autoreply:delete"),
                new PermissionMapping(
                        "/wechat-oa/auto-reply-rules/batch-delete",
                        "POST",
                        "wechat:autoreply:delete"),

                // ==================== 标签管理（运营） ====================
                new PermissionMapping("/wechat-oa/tags/list", "GET", "wechat:tag:list"),
                new PermissionMapping("/wechat-oa/tags/{id}", "GET", "wechat:tag:list"),
                new PermissionMapping("/wechat-oa/tags", "POST", "wechat:tag:add"),
                new PermissionMapping("/wechat-oa/tags/{id}", "PUT", "wechat:tag:edit"),
                new PermissionMapping("/wechat-oa/tags/{id}", "DELETE", "wechat:tag:delete"),
                new PermissionMapping("/wechat-oa/tags/batch-delete", "POST", "wechat:tag:delete"),
                new PermissionMapping("/wechat-oa/tags/sync", "POST", "wechat:tag:sync"));
        // /wechat-oa/dashboard/** — 看板数据，登录即可，不注册
        // /wechat-oa/callback/** — 由微信签名校验保护，不走 PermissionRegistry
    }
}
