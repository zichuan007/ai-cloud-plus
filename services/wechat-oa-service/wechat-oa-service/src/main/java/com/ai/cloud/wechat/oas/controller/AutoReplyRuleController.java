package com.ai.cloud.wechat.oas.controller;

import java.util.List;
import java.util.stream.Collectors;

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
import com.ai.cloud.wechat.oas.dao.entity.AutoReplyRule;
import com.ai.cloud.wechat.oas.service.IAutoReplyRuleService;

import lombok.RequiredArgsConstructor;

/**
 * 自动回复规则控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@RestController
@RequestMapping("/wechat-oa/auto-reply-rules")
@RequiredArgsConstructor
public class AutoReplyRuleController {

    private final IAutoReplyRuleService ruleService;

    /** 分页查询自动回复规则列表 */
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
                rulePage.getRecords().stream().map(this::convertToDto).collect(Collectors.toList());

        return EnhancedResult.successPage(
                dtoList,
                rulePage.getTotal(),
                (int) rulePage.getSize(),
                (int) rulePage.getCurrent());
    }

    /** 查询自动回复规则详情 */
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
        return EnhancedResult.success(convertToDto(rule));
    }

    /** 新增自动回复规则 */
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

    /** 修改自动回复规则 */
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

    /** 删除自动回复规则 */
    @DeleteMapping("/{id}")
    @OperationLog(
            module = "自动回复",
            type = OperationLog.OperationType.DELETE,
            description = "删除自动回复规则")
    public EnhancedResult<String> deleteRule(@PathVariable Long id) {
        boolean result = ruleService.removeById(id);
        return result ? EnhancedResult.success("删除规则成功") : EnhancedResult.error("删除规则失败");
    }

    /** 启用/禁用规则 */
    @PutMapping("/{id}/toggle")
    @OperationLog(
            module = "自动回复",
            type = OperationLog.OperationType.UPDATE,
            description = "启用/禁用规则")
    public EnhancedResult<String> toggleRule(@PathVariable Long id, @RequestParam Integer enabled) {
        AutoReplyRule rule = ruleService.getById(id);
        if (rule == null) {
            return EnhancedResult.notFound("规则不存在");
        }
        rule.setEnabled(enabled);
        boolean result = ruleService.updateById(rule);
        return result ? EnhancedResult.success("操作成功") : EnhancedResult.error("操作失败");
    }

    /** 将实体转换为 DTO */
    private AutoReplyRuleDto convertToDto(AutoReplyRule rule) {
        if (rule == null) {
            return null;
        }
        AutoReplyRuleDto dto = new AutoReplyRuleDto();
        dto.setId(rule.getId());
        dto.setAccountId(rule.getAccountId());
        dto.setRuleType(rule.getRuleType());
        dto.setRuleName(rule.getRuleName());
        dto.setMatchMode(rule.getMatchMode());
        dto.setKeywords(rule.getKeywords());
        dto.setReplyType(rule.getReplyType());
        dto.setReplyContent(rule.getReplyContent());
        dto.setPriority(rule.getPriority());
        dto.setEnabled(rule.getEnabled());
        dto.setEffectiveTime(rule.getEffectiveTime());
        dto.setExpireTime(rule.getExpireTime());
        dto.setCreateTime(rule.getCreateTime());
        dto.setUpdateTime(rule.getUpdateTime());
        return dto;
    }
}
