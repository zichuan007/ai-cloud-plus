package com.ai.cloud.wechat.oas.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.wechat.oas.api.dto.FanUserDto;
import com.ai.cloud.wechat.oas.dao.entity.FanUser;
import com.ai.cloud.wechat.oas.service.IFanUserService;

import lombok.RequiredArgsConstructor;

/**
 * 粉丝用户控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@RestController
@RequestMapping("/wechat-oa/fans")
@RequiredArgsConstructor
public class FanUserController {

    private final IFanUserService fanUserService;

    /** 分页查询粉丝列表 */
    @GetMapping("/page")
    public EnhancedResult<List<FanUserDto>> getFanList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long accountId,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) Integer subscribeStatus) {

        Page<FanUser> pageObj = new Page<>(page, pageSize);

        QueryWrapper<FanUser> wrapper = new QueryWrapper<>();
        wrapper.eq("account_id", accountId);
        if (nickname != null && !nickname.isEmpty()) {
            wrapper.like("nickname", nickname);
        }
        if (subscribeStatus != null) {
            wrapper.eq("subscribe_status", subscribeStatus);
        }
        wrapper.orderByDesc("subscribe_time");

        IPage<FanUser> fanPage = fanUserService.page(pageObj, wrapper);

        List<FanUserDto> dtoList =
                fanPage.getRecords().stream().map(this::convertToDto).collect(Collectors.toList());

        return EnhancedResult.successPage(
                dtoList, fanPage.getTotal(), (int) fanPage.getSize(), (int) fanPage.getCurrent());
    }

    /** 查询粉丝详情 */
    @GetMapping("/{id}")
    @OperationLog(module = "粉丝管理", type = OperationLog.OperationType.QUERY, description = "查询粉丝详情")
    public EnhancedResult<FanUserDto> getFanById(@PathVariable Long id) {
        FanUser fan = fanUserService.getById(id);
        if (fan == null) {
            return EnhancedResult.notFound("粉丝不存在");
        }
        return EnhancedResult.success(convertToDto(fan));
    }

    /** 同步粉丝列表 */
    @PostMapping("/sync")
    @OperationLog(module = "粉丝管理", type = OperationLog.OperationType.UPDATE, description = "同步粉丝列表")
    public EnhancedResult<String> syncFans(@RequestParam Long accountId) {
        boolean result = fanUserService.syncFansFromWechat(accountId);
        return result ? EnhancedResult.success("同步粉丝成功") : EnhancedResult.error("同步粉丝失败");
    }

    /** 将实体转换为 DTO */
    private FanUserDto convertToDto(FanUser fan) {
        if (fan == null) {
            return null;
        }
        FanUserDto dto = new FanUserDto();
        dto.setId(fan.getId());
        dto.setAccountId(fan.getAccountId());
        dto.setOpenId(fan.getOpenId());
        dto.setUnionId(fan.getUnionId());
        dto.setNickname(fan.getNickname());
        dto.setHeadImgUrl(fan.getHeadImgUrl());
        dto.setSex(fan.getSex());
        dto.setCountry(fan.getCountry());
        dto.setProvince(fan.getProvince());
        dto.setCity(fan.getCity());
        dto.setSubscribeStatus(fan.getSubscribeStatus());
        dto.setSubscribeTime(fan.getSubscribeTime());
        dto.setUnsubscribeTime(fan.getUnsubscribeTime());
        dto.setTagIds(fan.getTagIds());
        dto.setBlacklist(fan.getBlacklist());
        dto.setLastInteractTime(fan.getLastInteractTime());
        dto.setCreateTime(fan.getCreateTime());
        dto.setUpdateTime(fan.getUpdateTime());
        return dto;
    }
}
