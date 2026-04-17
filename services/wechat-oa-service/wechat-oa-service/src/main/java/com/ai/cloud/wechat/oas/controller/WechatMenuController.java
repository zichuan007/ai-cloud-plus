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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.wechat.oas.api.constant.WechatOaConstants;
import com.ai.cloud.wechat.oas.api.dto.MenuDto;
import com.ai.cloud.wechat.oas.converter.MenuConverter;
import com.ai.cloud.wechat.oas.dao.entity.WechatMenu;
import com.ai.cloud.wechat.oas.service.IWechatMenuService;

import lombok.RequiredArgsConstructor;

/**
 * 自定义菜单控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@RestController
@RequestMapping("/wechat-oa/menus")
@RequiredArgsConstructor
public class WechatMenuController {

    private final IWechatMenuService menuService;
    private final MenuConverter menuConverter;

    /**
     * 获取菜单树
     *
     * @param accountId 公众号唯一标识ID
     * @return EnhancedResult<List<MenuDto>> 嵌套的菜单树数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/tree")
    public EnhancedResult<List<MenuDto>> getMenuTree(@RequestParam Long accountId) {
        List<WechatMenu> menus = menuService.getMenuTree(accountId);
        List<MenuDto> dtoList = menuConverter.toDTOList(menus);
        return EnhancedResult.success(dtoList);
    }

    /**
     * 保存菜单
     *
     * @param accountId 公众号唯一标识ID
     * @param menus 菜单列表
     * @return EnhancedResult<String> 保存结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/save")
    @OperationLog(
            module = "菜单管理",
            type = OperationLog.OperationType.CREATE,
            description = "保存菜单",
            recordParams = true)
    public EnhancedResult<String> saveMenus(
            @RequestParam Long accountId, @RequestBody List<WechatMenu> menus) {
        // 先删除旧菜单
        menuService.remove(new QueryWrapper<WechatMenu>().eq("account_id", accountId));

        // 保存新菜单
        for (WechatMenu menu : menus) {
            menu.setAccountId(accountId);
            menu.setStatus(WechatOaConstants.AccountStatus.DISABLED);
        }
        boolean result = menuService.saveBatch(menus);
        return result ? EnhancedResult.success("保存菜单成功") : EnhancedResult.error("保存菜单失败");
    }

    /**
     * 发布菜单到微信
     *
     * @param accountId 公众号唯一标识ID
     * @return EnhancedResult<String> 发布结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/{accountId}/publish")
    @OperationLog(
            module = "菜单管理",
            type = OperationLog.OperationType.UPDATE,
            description = "发布菜单到微信",
            recordParams = true)
    public EnhancedResult<String> publishMenu(@PathVariable Long accountId) {
        boolean result = menuService.publishMenu(accountId);
        return result ? EnhancedResult.success("发布菜单成功") : EnhancedResult.error("发布菜单失败");
    }

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     * @return EnhancedResult<String> 删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    @OperationLog(
            module = "菜单管理",
            type = OperationLog.OperationType.DELETE,
            description = "删除菜单",
            recordParams = true)
    public EnhancedResult<String> deleteMenu(@PathVariable Long id) {
        boolean result = menuService.removeById(id);
        return result ? EnhancedResult.success("删除菜单成功") : EnhancedResult.error("删除菜单失败");
    }

    /**
     * 批量删除菜单
     *
     * @param ids 菜单ID列表
     * @return EnhancedResult<String> 批量删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch-delete")
    @OperationLog(
            module = "菜单管理",
            type = OperationLog.OperationType.DELETE,
            description = "批量删除菜单")
    public EnhancedResult<String> batchDeleteMenu(@RequestBody List<Long> ids) {
        boolean result = menuService.removeByIds(ids);
        return result ? EnhancedResult.success("批量删除菜单成功") : EnhancedResult.error("批量删除菜单失败");
    }
}
