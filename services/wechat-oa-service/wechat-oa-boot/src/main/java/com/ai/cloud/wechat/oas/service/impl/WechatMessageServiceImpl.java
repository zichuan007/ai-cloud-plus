package com.ai.cloud.wechat.oas.service.impl;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.wechat.oas.api.constant.WechatOaConstants;
import com.ai.cloud.wechat.oas.dao.entity.AutoReplyRule;
import com.ai.cloud.wechat.oas.dao.entity.FanUser;
import com.ai.cloud.wechat.oas.service.IAutoReplyRuleService;
import com.ai.cloud.wechat.oas.service.IFanUserService;
import com.ai.cloud.wechat.oas.service.IWechatMessageService;
import com.ai.cloud.wechat.oas.util.WechatXmlParser;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 微信消息处理服务实现
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatMessageServiceImpl implements IWechatMessageService {

    private final IFanUserService fanUserService;
    private final IAutoReplyRuleService autoReplyRuleService;

    @Override
    public String processMessage(Map<String, String> messageMap) {
        String msgType = messageMap.get("MsgType");

        if ("event".equalsIgnoreCase(msgType)) {
            return handleEvent(messageMap);
        }

        if ("text".equalsIgnoreCase(msgType)) {
            return handleTextMessage(messageMap);
        }

        log.info("未处理的消息类型: msgType={}", msgType);
        return "success";
    }

    private String handleEvent(Map<String, String> messageMap) {
        String event = messageMap.get("Event");
        String fromUser = messageMap.get("FromUserName");

        switch (event != null ? event.toLowerCase() : "") {
            case "subscribe":
                return handleSubscribeEvent(messageMap);
            case "unsubscribe":
                return handleUnsubscribeEvent(messageMap);
            case "click":
                return handleClickEvent(messageMap);
            case "view":
                log.info(
                        "用户点击菜单跳转: fromUser={}, eventKey={}", fromUser, messageMap.get("EventKey"));
                break;
            default:
                log.info("未处理的事件类型: event={}", event);
        }

        return "success";
    }

    private String handleSubscribeEvent(Map<String, String> messageMap) {
        String fromUser = messageMap.get("FromUserName");
        log.info("用户关注公众号: openId={}", fromUser);
        updateFanSubscribeStatus(fromUser, true);
        return getAutoReplyByRuleType(WechatOaConstants.ReplyRuleType.FOLLOW, messageMap);
    }

    private String handleUnsubscribeEvent(Map<String, String> messageMap) {
        String fromUser = messageMap.get("FromUserName");
        log.info("用户取消关注公众号: openId={}", fromUser);
        updateFanSubscribeStatus(fromUser, false);
        return "success";
    }

    private String handleClickEvent(Map<String, String> messageMap) {
        String eventKey = messageMap.get("EventKey");
        log.info("用户点击菜单: eventKey={}", eventKey);
        if (eventKey != null) {
            messageMap.put("Content", eventKey);
        }
        return getAutoReplyByRuleType(WechatOaConstants.ReplyRuleType.KEYWORD, messageMap);
    }

    private String handleTextMessage(Map<String, String> messageMap) {
        String content = messageMap.get("Content");
        log.info("收到文本消息: content={}", content);
        return getAutoReplyByRuleType(WechatOaConstants.ReplyRuleType.KEYWORD, messageMap);
    }

    private String getAutoReplyByRuleType(int ruleType, Map<String, String> messageMap) {
        String fromUser = messageMap.get("FromUserName");
        String toUser = messageMap.get("ToUserName");
        String content = messageMap.get("Content");

        LambdaQueryWrapper<AutoReplyRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AutoReplyRule::getRuleType, ruleType)
                .eq(AutoReplyRule::getEnabled, 1)
                .orderByAsc(AutoReplyRule::getPriority);

        if (ruleType == WechatOaConstants.ReplyRuleType.KEYWORD && content != null) {
            wrapper.like(AutoReplyRule::getKeywords, content);
        }

        AutoReplyRule rule = autoReplyRuleService.getOne(wrapper, false);
        if (rule != null) {
            return WechatXmlParser.buildTextReplyXml(fromUser, toUser, rule.getReplyContent());
        }

        return "success";
    }

    private void updateFanSubscribeStatus(String openId, boolean subscribed) {
        try {
            LambdaQueryWrapper<FanUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FanUser::getOpenId, openId);
            FanUser fan = fanUserService.getOne(wrapper, false);

            if (fan != null) {
                fan.setSubscribeStatus(subscribed ? 1 : 0);
                if (subscribed) {
                    fan.setSubscribeTime(LocalDateTime.now());
                } else {
                    fan.setUnsubscribeTime(LocalDateTime.now());
                }
                fan.setUpdateTime(LocalDateTime.now());
                fanUserService.updateById(fan);
            }
        } catch (Exception e) {
            log.error("更新粉丝关注状态失败, openId={}", openId, e);
        }
    }
}
