package com.ai.cloud.wechat.oas.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.wechat.oas.dao.entity.WechatAccount;

/**
 * 微信公众号账号 Mapper
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Mapper
public interface WechatAccountMapper extends BaseMapper<WechatAccount> {}
