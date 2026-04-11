package com.ai.cloud.wechat.oas.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.wechat.oas.api.dto.MenuDto;
import com.ai.cloud.wechat.oas.dao.entity.WechatMenu;
import com.ai.cloud.wechat.oas.service.IWechatMenuService;

import lombok.RequiredArgsConstructor;

/**
 * 自定义菜单控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@RestController
@RequestMapping("/wechat-oa/menus")
@RequiredArgsConstructor
public class WechatMenuController {

    private final IWechatMenuService menuService;

    /** 获取菜单树 */
    @GetMapping("/tree")
    public EnhancedResult<List<MenuDto>> getMenuTree(@RequestParam Long accountId) {
        List<WechatMenu> menus = menuService.getMenuTree(accountId);
        List<MenuDto> dtoList =
                menus.stream()
                        .map(this::convertToDto)
                        .collect(java.util.stream.Collectors.toList());
        return EnhancedResult.success(dtoList);
    }

    /** 保存菜单 */
    @PostMapping("/save")
    @OperationLog(
            module = "菜单管理",
            type = OperationLog.OperationType.CREATE,
            description = "保存菜单",
            recordParams = true)
    public EnhancedResult<String> saveMenus(
            @RequestParam Long accountId, @RequestBody List<WechatMenu> menus) {
        // 先删除旧菜单
        menuService.remove(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<WechatMenu>()
                        .eq("account_id", accountId));

        // 保存新菜单
        for (WechatMenu menu : menus) {
            menu.setAccountId(accountId);
            menu.setStatus(0);
        }
        boolean result = menuService.saveBatch(menus);
        return result ? EnhancedResult.success("保存菜单成功") : EnhancedResult.error("保存菜单失败");
    }

    /** 发布菜单到微信 */
    @PostMapping("/{accountId}/publish")
    @OperationLog(
            module = "菜单管理",
            type = OperationLog.OperationType.UPDATE,
            description = "发布菜单到微信")
    public EnhancedResult<String> publishMenu(@PathVariable Long accountId) {
        boolean result = menuService.publishMenu(accountId);
        return result ? EnhancedResult.success("发布菜单成功") : EnhancedResult.error("发布菜单失败");
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    @OperationLog(module = "菜单管理", type = OperationLog.OperationType.DELETE, description = "删除菜单")
    public EnhancedResult<String> deleteMenu(@PathVariable Long id) {
        boolean result = menuService.removeById(id);
        return result ? EnhancedResult.success("删除菜单成功") : EnhancedResult.error("删除菜单失败");
    }

    /** 将实体转换为 DTO */
    private MenuDto convertToDto(WechatMenu menu) {
        if (menu == null) {
            return null;
        }
        MenuDto dto = new MenuDto();
        dto.setId(menu.getId());
        dto.setAccountId(menu.getAccountId());
        dto.setName(menu.getName());
        dto.setParentId(menu.getParentId());
        dto.setMenuType(menu.getMenuType());
        dto.setActionType(menu.getActionType());
        dto.setUrl(menu.getUrl());
        dto.setMiniProgramAppId(menu.getMiniProgramAppId());
        dto.setMiniProgramPagePath(menu.getMiniProgramPagePath());
        dto.setMenuKey(menu.getMenuKey());
        dto.setSort(menu.getSort());
        dto.setStatus(menu.getStatus());
        dto.setCreateTime(menu.getCreateTime());
        dto.setUpdateTime(menu.getUpdateTime());
        return dto;
    }
}
