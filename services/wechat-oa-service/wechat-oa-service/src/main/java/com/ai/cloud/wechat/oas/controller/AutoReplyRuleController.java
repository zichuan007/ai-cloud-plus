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
import com.ai.cloud.wechat.oas.api.dto.AutoReplyRuleCreateDto;
import com.ai.cloud.wechat.oas.api.dto.AutoReplyRuleDto;
import com.ai.cloud.wechat.oas.converter.AutoReplyRuleConverter;
import com.ai.cloud.wechat.oas.dao.entity.AutoReplyRule;
import com.ai.cloud.wechat.oas.service.IAutoReplyRuleService;

import lombok.RequiredArgsConstructor;

/**
 * 自动回复规则控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@RestController
@RequestMapping("/wechat-oa/auto-reply-rules")
@RequiredArgsConstructor
public class AutoReplyRuleController {

    private final IAutoReplyRuleService ruleService;
    private final AutoReplyRuleConverter autoReplyRuleConverter;

    /**
     * 分页查询自动回复规则列表
     *
     * @param page 页码
     * @param pageSize 每页条数
     * @param accountId 公众号ID
     * @param ruleType 规则类型（可选）
     * @return EnhancedResult<List<AutoReplyRuleDto>> 自动回复规则分页列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/page")
    public EnhancedResult<List<AutoReplyRuleDto>> getRuleList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long accountId,
            @RequestParam(required = false) Integer ruleType) {

        Page<AutoReplyRule> pageObj = new Page<>(page, pageSize);

        QueryWrapper<AutoReplyRule> wrapper = new QueryWrapper<>();
        wrapper.eq("account_id", accountId);
        if (ruleType != null) {
            wrapper.eq("rule_type", ruleType);
        }
        wrapper.orderByAsc("priority");

        IPage<AutoReplyRule> rulePage = ruleService.page(pageObj, wrapper);

        List<AutoReplyRuleDto> dtoList =
                autoReplyRuleConverter.toDTOList(rulePage.getRecords());

        return EnhancedResult.successPage(
                dtoList,
                rulePage.getTotal(),
                (int) rulePage.getSize(),
                (int) rulePage.getCurrent());
    }

    /**
     * 查询自动回复规则详情
     *
     * @param id 规则ID
     * @return EnhancedResult<AutoReplyRuleDto> 自动回复规则详情
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}")
    @OperationLog(
            module = "自动回复",
            type = OperationLog.OperationType.QUERY,
            description = "查询自动回复规则详情")
    public EnhancedResult<AutoReplyRuleDto> getRuleById(@PathVariable Long id) {
        AutoReplyRule rule = ruleService.getById(id);
        if (rule == null) {
            return EnhancedResult.notFound("规则不存在");
        }
        return EnhancedResult.success(autoReplyRuleConverter.toDTO(rule));
    }

    /**
     * 新增自动回复规则
     *
     * @param dto 自动回复规则创建信息
     * @return EnhancedResult<String> 新增结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping
    @OperationLog(
            module = "自动回复",
            type = OperationLog.OperationType.CREATE,
            description = "新增自动回复规则",
            recordParams = true)
    public EnhancedResult<String> addRule(@Valid @RequestBody AutoReplyRuleCreateDto dto) {
        AutoReplyRule rule = new AutoReplyRule();
        rule.setAccountId(dto.getAccountId());
        rule.setRuleType(dto.getRuleType());
        rule.setRuleName(dto.getRuleName());
        rule.setMatchMode(dto.getMatchMode());
        rule.setKeywords(dto.getKeywords());
        rule.setReplyType(dto.getReplyType());
        rule.setReplyContent(dto.getReplyContent());
        rule.setPriority(dto.getPriority());
        rule.setEnabled(dto.getEnabled());
        rule.setRemark(dto.getRemark());

        boolean result = ruleService.save(rule);
        return result ? EnhancedResult.success("新增规则成功") : EnhancedResult.error("新增规则失败");
    }

    /**
     * 修改自动回复规则
     *
     * @param id 规则ID
     * @param dto 自动回复规则更新信息
     * @return EnhancedResult<String> 修改结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}")
    @OperationLog(
            module = "自动回复",
            type = OperationLog.OperationType.UPDATE,
            description = "修改自动回复规则",
            recordParams = true)
    public EnhancedResult<String> updateRule(
            @PathVariable Long id, @RequestBody AutoReplyRuleCreateDto dto) {
        AutoReplyRule rule = ruleService.getById(id);
        if (rule == null) {
            return EnhancedResult.notFound("规则不存在");
        }

        rule.setRuleName(dto.getRuleName());
        rule.setMatchMode(dto.getMatchMode());
        rule.setKeywords(dto.getKeywords());
        rule.setReplyType(dto.getReplyType());
        rule.setReplyContent(dto.getReplyContent());
        rule.setPriority(dto.getPriority());
        rule.setEnabled(dto.getEnabled());
        rule.setRemark(dto.getRemark());

        boolean result = ruleService.updateById(rule);
        return result ? EnhancedResult.success("修改规则成功") : EnhancedResult.error("修改规则失败");
    }

    /**
     * 删除自动回复规则
     *
     * @param id 规则ID
     * @return EnhancedResult<String> 删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    @OperationLog(
            module = "自动回复",
            type = OperationLog.OperationType.DELETE,
            description = "删除自动回复规则",
            recordParams = true)
    public EnhancedResult<String> deleteRule(@PathVariable Long id) {
        boolean result = ruleService.removeById(id);
        return result ? EnhancedResult.success("删除规则成功") : EnhancedResult.error("删除规则失败");
    }

    /**
     * 批量删除自动回复规则
     *
     * @param ids 规则ID列表
     * @return EnhancedResult<String> 批量删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch-delete")
    @OperationLog(
            module = "自动回复",
            type = OperationLog.OperationType.DELETE,
            description = "批量删除自动回复规则")
    public EnhancedResult<String> batchDeleteRule(@RequestBody List<Long> ids) {
        boolean result = ruleService.removeByIds(ids);
        return result ? EnhancedResult.success("批量删除规则成功") : EnhancedResult.error("批量删除规则失败");
    }

    /**
     * 启用/禁用规则
     *
     * @param id 规则ID
     * @param enabled 启用状态（1启用/0禁用）
     * @return EnhancedResult<String> 操作结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}/toggle")
    @OperationLog(
            module = "自动回复",
            type = OperationLog.OperationType.UPDATE,
            description = "启用/禁用规则",
            recordParams = true)
    public EnhancedResult<String> toggleRule(@PathVariable Long id, @RequestParam Integer enabled) {
        AutoReplyRule rule = ruleService.getById(id);
        if (rule == null) {
            return EnhancedResult.notFound("规则不存在");
        }
        rule.setEnabled(enabled);
        boolean result = ruleService.updateById(rule);
        return result ? EnhancedResult.success("操作成功") : EnhancedResult.error("操作失败");
    }
}
