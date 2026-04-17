package com.ai.cloud.wechat.oas.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.wechat.oas.api.constant.WechatOaConstants;
import com.ai.cloud.wechat.oas.api.dto.WechatAccountCreateDto;
import com.ai.cloud.wechat.oas.api.dto.WechatAccountDto;
import com.ai.cloud.wechat.oas.api.dto.WechatAccountUpdateDto;
import com.ai.cloud.wechat.oas.converter.WechatAccountConverter;
import com.ai.cloud.wechat.oas.dao.entity.WechatAccount;
import com.ai.cloud.wechat.oas.service.IWechatAccountService;

import lombok.RequiredArgsConstructor;

/**
 * 微信公众号账号控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@RestController
@RequestMapping("/wechat-oa/accounts")
@RequiredArgsConstructor
public class WechatAccountController {

    private final IWechatAccountService accountService;
    private final WechatAccountConverter wechatAccountConverter;

    /**
     * 分页查询公众号列表
     *
     * @param page 页码
     * @param pageSize 每页条数
     * @param name 公众号名称（可选）
     * @param status 状态（可选）
     * @return EnhancedResult<List<WechatAccountDto>> 公众号分页列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/page")
    public EnhancedResult<List<WechatAccountDto>> getAccountList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {

        Page<WechatAccount> pageObj = new Page<>(page, pageSize);

        QueryWrapper<WechatAccount> wrapper = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }

        IPage<WechatAccount> accountPage = accountService.page(pageObj, wrapper);

        List<WechatAccountDto> dtoList =
                wechatAccountConverter.toDTOList(accountPage.getRecords());

        return EnhancedResult.successPage(
                dtoList,
                accountPage.getTotal(),
                (int) accountPage.getSize(),
                (int) accountPage.getCurrent());
    }

    /**
     * 查询公众号详情
     *
     * @param id 公众号ID
     * @return EnhancedResult<WechatAccountDto> 公众号详情
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}")
    @OperationLog(
            module = "公众号管理",
            type = OperationLog.OperationType.QUERY,
            description = "查询公众号详情")
    public EnhancedResult<WechatAccountDto> getAccountById(@PathVariable Long id) {
        WechatAccount account = accountService.getById(id);
        if (account == null) {
            return EnhancedResult.notFound("公众号不存在");
        }
        return EnhancedResult.success(wechatAccountConverter.toDTO(account));
    }

    /**
     * 新增公众号
     *
     * @param dto 公众号创建信息
     * @return EnhancedResult<String> 新增结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping
    @OperationLog(
            module = "公众号管理",
            type = OperationLog.OperationType.CREATE,
            description = "新增公众号",
            recordParams = true)
    public EnhancedResult<String> addAccount(@Valid @RequestBody WechatAccountCreateDto dto) {
        WechatAccount account = new WechatAccount();
        account.setAppId(dto.getAppId());
        account.setAppSecret(dto.getAppSecret());
        account.setName(dto.getName());
        account.setAccountType(dto.getAccountType());
        account.setRemark(dto.getRemark());
        account.setStatus(WechatOaConstants.AccountStatus.NORMAL);

        boolean result = accountService.save(account);
        return result ? EnhancedResult.success("新增公众号成功") : EnhancedResult.error("新增公众号失败");
    }

    /**
     * 修改公众号
     *
     * @param id 公众号ID
     * @param dto 公众号更新信息
     * @return EnhancedResult<String> 修改结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}")
    @OperationLog(
            module = "公众号管理",
            type = OperationLog.OperationType.UPDATE,
            description = "修改公众号",
            recordParams = true)
    public EnhancedResult<String> updateAccount(
            @PathVariable Long id, @RequestBody WechatAccountUpdateDto dto) {
        WechatAccount account = accountService.getById(id);
        if (account == null) {
            return EnhancedResult.notFound("公众号不存在");
        }

        if (dto.getName() != null) {
            account.setName(dto.getName());
        }
        if (dto.getAccountType() != null) {
            account.setAccountType(dto.getAccountType());
        }
        if (dto.getStatus() != null) {
            account.setStatus(dto.getStatus());
        }
        if (dto.getRemark() != null) {
            account.setRemark(dto.getRemark());
        }

        boolean result = accountService.updateById(account);
        return result ? EnhancedResult.success("修改公众号成功") : EnhancedResult.error("修改公众号失败");
    }

    /**
     * 删除公众号
     *
     * @param id 公众号ID
     * @return EnhancedResult<String> 删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    @OperationLog(
            module = "公众号管理",
            type = OperationLog.OperationType.DELETE,
            description = "删除公众号",
            recordParams = true)
    public EnhancedResult<String> deleteAccount(@PathVariable Long id) {
        boolean result = accountService.removeById(id);
        return result ? EnhancedResult.success("删除公众号成功") : EnhancedResult.error("删除公众号失败");
    }

    /**
     * 批量删除公众号
     *
     * @param ids 公众号ID列表
     * @return EnhancedResult<String> 批量删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch-delete")
    @OperationLog(
            module = "公众号管理",
            type = OperationLog.OperationType.DELETE,
            description = "批量删除公众号")
    public EnhancedResult<String> batchDeleteAccount(@RequestBody List<Long> ids) {
        boolean result = accountService.removeByIds(ids);
        return result ? EnhancedResult.success("批量删除公众号成功") : EnhancedResult.error("批量删除公众号失败");
    }

    /**
     * 刷新 access_token
     *
     * @param id 公众号ID
     * @return EnhancedResult<String> 刷新结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/{id}/refresh-token")
    @OperationLog(
            module = "公众号管理",
            type = OperationLog.OperationType.UPDATE,
            description = "刷新Token",
            recordParams = true)
    public EnhancedResult<String> refreshToken(@PathVariable Long id) {
        boolean result = accountService.refreshAccessToken(id);
        return result ? EnhancedResult.success("刷新Token成功") : EnhancedResult.error("刷新Token失败");
    }
}
