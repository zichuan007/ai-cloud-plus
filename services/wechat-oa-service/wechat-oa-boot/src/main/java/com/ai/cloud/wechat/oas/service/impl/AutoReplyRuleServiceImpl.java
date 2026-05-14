package com.ai.cloud.wechat.oas.service.impl;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.wechat.oas.dao.entity.AutoReplyRule;
import com.ai.cloud.wechat.oas.dao.mapper.AutoReplyRuleMapper;
import com.ai.cloud.wechat.oas.service.IAutoReplyRuleService;

/**
 * 自动回复规则 Service 实现类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Service
public class AutoReplyRuleServiceImpl extends ServiceImpl<AutoReplyRuleMapper, AutoReplyRule>
        implements IAutoReplyRuleService {}
