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
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.wechat.oas.api.dto.FanUserDto;
import com.ai.cloud.wechat.oas.converter.FanUserConverter;
import com.ai.cloud.wechat.oas.dao.entity.FanUser;
import com.ai.cloud.wechat.oas.service.IFanUserService;

import lombok.RequiredArgsConstructor;

/**
 * 粉丝用户控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@RestController
@RequestMapping("/wechat-oa/fans")
@RequiredArgsConstructor
public class FanUserController {

    private final IFanUserService fanUserService;
    private final FanUserConverter fanUserConverter;

    /**
     * 分页查询粉丝列表
     *
     * @param page 页码
     * @param pageSize 每页条数
     * @param accountId 公众号ID
     * @param nickname 昵称（可选）
     * @param subscribeStatus 订阅状态（可选）
     * @return EnhancedResult<List<FanUserDto>> 粉丝分页列表
     * @author libin
     * @date 2026-04-17 00:00
     */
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
                fanUserConverter.toDTOList(fanPage.getRecords());

        return EnhancedResult.successPage(
                dtoList, fanPage.getTotal(), (int) fanPage.getSize(), (int) fanPage.getCurrent());
    }

    /**
     * 查询粉丝详情
     *
     * @param id 粉丝ID
     * @return EnhancedResult<FanUserDto> 粉丝详情
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}")
    @OperationLog(module = "粉丝管理", type = OperationLog.OperationType.QUERY, description = "查询粉丝详情")
    public EnhancedResult<FanUserDto> getFanById(@PathVariable Long id) {
        FanUser fan = fanUserService.getById(id);
        if (fan == null) {
            return EnhancedResult.notFound("粉丝不存在");
        }
        return EnhancedResult.success(fanUserConverter.toDTO(fan));
    }

    /**
     * 同步粉丝列表
     *
     * @param accountId 公众号ID
     * @return EnhancedResult<String> 同步结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/sync")
    @OperationLog(
            module = "粉丝管理",
            type = OperationLog.OperationType.UPDATE,
            description = "同步粉丝列表",
            recordParams = true)
    public EnhancedResult<String> syncFans(@RequestParam Long accountId) {
        boolean result = fanUserService.syncFansFromWechat(accountId);
        return result ? EnhancedResult.success("同步粉丝成功") : EnhancedResult.error("同步粉丝失败");
    }

    /**
     * 删除粉丝
     *
     * @param id 粉丝ID
     * @return EnhancedResult<String> 删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    @OperationLog(
            module = "粉丝管理",
            type = OperationLog.OperationType.DELETE,
            description = "删除粉丝")
    public EnhancedResult<String> deleteFan(@PathVariable Long id) {
        boolean result = fanUserService.removeById(id);
        return result ? EnhancedResult.success("删除粉丝成功") : EnhancedResult.error("删除粉丝失败");
    }

    /**
     * 批量删除粉丝
     *
     * @param ids 粉丝ID列表
     * @return EnhancedResult<String> 批量删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch-delete")
    @OperationLog(
            module = "粉丝管理",
            type = OperationLog.OperationType.DELETE,
            description = "批量删除粉丝")
    public EnhancedResult<String> batchDeleteFan(@RequestBody List<Long> ids) {
        boolean result = fanUserService.removeByIds(ids);
        return result ? EnhancedResult.success("批量删除粉丝成功") : EnhancedResult.error("批量删除粉丝失败");
    }
}
