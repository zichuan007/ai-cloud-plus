package com.ai.cloud.wechat.oas.api.constant;

/**
 * 微信公众号平台常量定义
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
public final class WechatOaConstants {

    private WechatOaConstants() {}

    /** API 响应成功码. */
    public static final int SUCCESS_CODE = 0;

    /** 账号类型 */
    public static final class AccountType {
        /** 订阅号 */
        public static final int SUBSCRIPTION = 1;

        /** 服务号 */
        public static final int SERVICE = 2;

        private AccountType() {}
    }

    /** 账号状态 */
    public static final class AccountStatus {
        /** 禁用 */
        public static final int DISABLED = 0;

        /** 正常 */
        public static final int NORMAL = 1;

        /** 授权过期 */
        public static final int AUTH_EXPIRED = 2;

        private AccountStatus() {}
    }

    /** 自动回复规则类型 */
    public static final class ReplyRuleType {
        /** 关注回复 */
        public static final int FOLLOW = 1;

        /** 关键词回复 */
        public static final int KEYWORD = 2;

        /** 收到消息回复 */
        public static final int MESSAGE = 3;

        private ReplyRuleType() {}
    }

    /** 匹配模式 */
    public static final class MatchMode {
        /** 全匹配 */
        public static final int EXACT = 1;

        /** 半匹配（包含） */
        public static final int CONTAIN = 2;

        private MatchMode() {}
    }

    /** 回复类型 */
    public static final class ReplyType {
        /** 文本 */
        public static final int TEXT = 1;

        /** 图文 */
        public static final int NEWS = 2;

        /** 图片 */
        public static final int IMAGE = 3;

        /** 视频 */
        public static final int VIDEO = 4;

        /** 音乐 */
        public static final int MUSIC = 5;

        private ReplyType() {}
    }

    /** 素材类型 */
    public static final class MaterialType {
        /** 图片 */
        public static final int IMAGE = 1;

        /** 语音 */
        public static final int VOICE = 2;

        /** 视频 */
        public static final int VIDEO = 3;

        /** 缩略图 */
        public static final int THUMB = 4;

        private MaterialType() {}
    }

    /** 标签类型 */
    public static final class TagType {
        /** 手动标签 */
        public static final int MANUAL = 1;

        /** 规则标签 */
        public static final int RULE = 2;

        private TagType() {}
    }

    /** 文章状态 */
    public static final class ArticleStatus {
        /** 草稿 */
        public static final int DRAFT = 0;

        /** 已发布 */
        public static final int PUBLISHED = 1;

        /** 已删除 */
        public static final int DELETED = 2;

        private ArticleStatus() {}
    }

    /** 菜单动作类型 */
    public static final class MenuActionType {
        /** 跳转网页 */
        public static final String VIEW = "view";

        /** 点击推事件 */
        public static final String CLICK = "click";

        /** 跳转小程序 */
        public static final String MINIPROGRAM = "miniprogram";

        /** 扫码推事件 */
        public static final String SCANCODE_PUSH = "scancode_push";

        /** 扫码推事件且弹出"消息接收中"提示框 */
        public static final String SCANCODE_WAITMSG = "scancode_waitmsg";

        private MenuActionType() {}
    }

    /** Redis Key 前缀 */
    public static final class RedisKey {
        /** access_token 前缀 */
        public static final String ACCESS_TOKEN = "wechat:oa:token:";

        /** 微信回调消息前缀 */
        public static final String CALLBACK_MSG = "wechat:oa:callback:";

        /** 素材上传临时文件前缀 */
        public static final String TEMP_MATERIAL = "wechat:oa:material:temp:";

        private RedisKey() {}
    }

    /** 微信 API 地址 */
    public static final class WechatApi {
        /** 获取 access_token */
        public static final String GET_TOKEN = "https://api.weixin.qq.com/cgi-bin/token";

        /** 获取微信服务器 IP */
        public static final String GET_CALLBACK_IP =
                "https://api.weixin.qq.com/cgi-bin/getcallbackip";

        /** 发送客服消息 */
        public static final String SEND_CUSTOM_MSG =
                "https://api.weixin.qq.com/cgi-bin/message/custom/send";

        /** 获取用户列表 */
        public static final String GET_USER_LIST = "https://api.weixin.qq.com/cgi-bin/user/get";

        /** 获取用户基本信息 */
        public static final String GET_USER_INFO = "https://api.weixin.qq.com/cgi-bin/user/info";

        /** 创建菜单 */
        public static final String CREATE_MENU = "https://api.weixin.qq.com/cgi-bin/menu/create";

        /** 查询菜单 */
        public static final String GET_MENU = "https://api.weixin.qq.com/cgi-bin/menu/get";

        /** 删除菜单 */
        public static final String DELETE_MENU = "https://api.weixin.qq.com/cgi-bin/menu/delete";

        /** 上传素材 */
        public static final String UPLOAD_MATERIAL =
                "https://api.weixin.qq.com/cgi-bin/material/add_material";

        /** 获取素材列表 */
        public static final String GET_MATERIAL_LIST =
                "https://api.weixin.qq.com/cgi-bin/material/batchget_material";

        /** 用户分析数据 */
        public static final String GET_USER_SUMMARY =
                "https://api.weixin.qq.com/datacube/getusersummary";

        /** 图文分析数据 */
        public static final String GET_ARTICLE_SUMMARY =
                "https://api.weixin.qq.com/datacube/getarticlesummary";

        /** 获取标签列表 */
        public static final String GET_TAGS = "https://api.weixin.qq.com/cgi-bin/tags/get";

        /** 批量获取用户信息 */
        public static final String BATCH_GET_USER_INFO =
                "https://api.weixin.qq.com/cgi-bin/user/info/batchget";

        /** 群发消息 */
        public static final String MASS_SEND_ALL =
                "https://api.weixin.qq.com/cgi-bin/message/mass/sendall";

        private WechatApi() {}
    }
}
