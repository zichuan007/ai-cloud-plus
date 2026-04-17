package com.ai.cloud.wechat.oas.dao.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.wechat.oas.dao.entity.WechatMenu;

/**
 * 自定义菜单 Mapper
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Mapper
public interface WechatMenuMapper extends BaseMapper<WechatMenu> {}
