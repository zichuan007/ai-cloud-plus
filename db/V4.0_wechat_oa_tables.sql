-- ============================================================
-- V4.0 WeChat OA 业务表初始化脚本
-- 包含 7 张 wechat_oa_* 业务表
-- 执行环境: MySQL 5.7+ / 8.0+
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- -----------------------------------------------------------
-- 1. wechat_oa_account  公众号账号
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wechat_oa_account`;
CREATE TABLE `wechat_oa_account` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `app_id` varchar(64) DEFAULT NULL COMMENT '微信 AppID',
  `app_secret` varchar(255) DEFAULT NULL COMMENT '微信 AppSecret (加密存储)',
  `name` varchar(100) DEFAULT NULL COMMENT '公众号名称',
  `avatar` varchar(500) DEFAULT NULL COMMENT '公众号头像 URL',
  `account_type` int(11) DEFAULT NULL COMMENT '账号类型: 1-订阅号 2-服务号',
  `certification_type` int(11) DEFAULT NULL COMMENT '认证类型: 0-未认证 1-已认证',
  `original_id` varchar(64) DEFAULT NULL COMMENT '原始 ID',
  `principal_name` varchar(100) DEFAULT NULL COMMENT '主体名称',
  `qr_code_url` varchar(500) DEFAULT NULL COMMENT '二维码 URL',
  `access_token` varchar(512) DEFAULT NULL COMMENT 'access_token (加密存储)',
  `token_expire_time` datetime DEFAULT NULL COMMENT 'access_token 过期时间',
  `status` int(11) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-正常 2-授权过期',
  `auth_expire_time` datetime DEFAULT NULL COMMENT '授权到期时间',
  `remaining_quota` int(11) DEFAULT NULL COMMENT '剩余群发次数',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_app_id` (`app_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公众号账号';

-- -----------------------------------------------------------
-- 2. wechat_oa_fan_user  粉丝用户
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wechat_oa_fan_user`;
CREATE TABLE `wechat_oa_fan_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `account_id` bigint(20) NOT NULL COMMENT '公众号 ID',
  `open_id` varchar(64) NOT NULL COMMENT '微信 OpenID',
  `union_id` varchar(64) DEFAULT NULL COMMENT '微信 UnionID',
  `nickname` varchar(100) DEFAULT NULL COMMENT '昵称',
  `head_img_url` varchar(500) DEFAULT NULL COMMENT '头像 URL',
  `sex` int(11) DEFAULT NULL COMMENT '性别: 0-未知 1-男 2-女',
  `country` varchar(50) DEFAULT NULL COMMENT '国家',
  `province` varchar(50) DEFAULT NULL COMMENT '省份',
  `city` varchar(50) DEFAULT NULL COMMENT '城市',
  `language` varchar(20) DEFAULT NULL COMMENT '语言',
  `subscribe_status` int(11) DEFAULT NULL COMMENT '关注状态: 0-已取消关注 1-已关注',
  `subscribe_time` datetime DEFAULT NULL COMMENT '关注时间',
  `unsubscribe_time` datetime DEFAULT NULL COMMENT '取消关注时间',
  `tag_ids` varchar(500) DEFAULT NULL COMMENT '标签 ID 列表 (JSON 数组)',
  `blacklist` int(11) DEFAULT 0 COMMENT '是否黑名单: 0-否 1-是',
  `last_interact_time` datetime DEFAULT NULL COMMENT '最后互动时间',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_account_openid` (`account_id`, `open_id`),
  INDEX `idx_account_id` (`account_id`),
  INDEX `idx_subscribe_status` (`subscribe_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='粉丝用户';

-- -----------------------------------------------------------
-- 3. wechat_oa_article  图文文章
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wechat_oa_article`;
CREATE TABLE `wechat_oa_article` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `account_id` bigint(20) NOT NULL COMMENT '公众号 ID',
  `title` varchar(200) DEFAULT NULL COMMENT '标题',
  `author` varchar(64) DEFAULT NULL COMMENT '作者',
  `cover_image` varchar(500) DEFAULT NULL COMMENT '封面图 URL',
  `summary` varchar(500) DEFAULT NULL COMMENT '摘要',
  `content` text COMMENT '正文内容 (HTML)',
  `read_more_url` varchar(500) DEFAULT NULL COMMENT '阅读原文链接',
  `status` int(11) NOT NULL DEFAULT 0 COMMENT '状态: 0-草稿 1-已发布 2-已删除',
  `media_id` varchar(100) DEFAULT NULL COMMENT '微信素材 media_id',
  `comment_flag` int(11) DEFAULT 0 COMMENT '是否打开评论: 0-关闭 1-打开',
  `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
  `read_count` int(11) DEFAULT 0 COMMENT '阅读量',
  `share_count` int(11) DEFAULT 0 COMMENT '分享量',
  `fav_count` int(11) DEFAULT 0 COMMENT '收藏量',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  INDEX `idx_account_id` (`account_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图文文章';

-- -----------------------------------------------------------
-- 4. wechat_oa_auto_reply_rule  自动回复规则
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wechat_oa_auto_reply_rule`;
CREATE TABLE `wechat_oa_auto_reply_rule` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `account_id` bigint(20) NOT NULL COMMENT '公众号 ID',
  `rule_type` int(11) NOT NULL COMMENT '规则类型: 1-关注回复 2-关键词回复 3-收到消息回复',
  `rule_name` varchar(100) DEFAULT NULL COMMENT '规则名称',
  `match_mode` int(11) DEFAULT NULL COMMENT '匹配模式: 1-全匹配 2-半匹配',
  `keywords` text COMMENT '关键词 (JSON 数组)',
  `reply_type` int(11) DEFAULT NULL COMMENT '回复类型: 1-文本 2-图文 3-图片 4-视频 5-音乐',
  `reply_content` text COMMENT '回复内容 (JSON 格式)',
  `priority` int(11) DEFAULT 0 COMMENT '优先级 (数字越小优先级越高)',
  `enabled` int(11) NOT NULL DEFAULT 1 COMMENT '是否启用: 0-禁用 1-启用',
  `effective_time` datetime DEFAULT NULL COMMENT '生效时间',
  `expire_time` datetime DEFAULT NULL COMMENT '失效时间',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  INDEX `idx_account_rule_type` (`account_id`, `rule_type`),
  INDEX `idx_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自动回复规则';

-- -----------------------------------------------------------
-- 5. wechat_oa_material  素材
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wechat_oa_material`;
CREATE TABLE `wechat_oa_material` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `account_id` bigint(20) NOT NULL COMMENT '公众号 ID',
  `type` int(11) DEFAULT NULL COMMENT '素材类型: 1-图片 2-语音 3-视频 4-缩略图',
  `name` varchar(200) DEFAULT NULL COMMENT '素材名称',
  `file_url` varchar(500) DEFAULT NULL COMMENT '文件 URL (本地存储)',
  `media_id` varchar(100) DEFAULT NULL COMMENT '微信 media_id',
  `wechat_url` varchar(500) DEFAULT NULL COMMENT '微信 URL',
  `file_size` bigint(20) DEFAULT NULL COMMENT '文件大小 (字节)',
  `content_type` varchar(100) DEFAULT NULL COMMENT '文件类型 (MIME)',
  `is_permanent` int(11) DEFAULT 0 COMMENT '是否永久素材: 0-临时 1-永久',
  `category` varchar(50) DEFAULT NULL COMMENT '分类/文件夹',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  INDEX `idx_account_id` (`account_id`),
  INDEX `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='素材';

-- -----------------------------------------------------------
-- 6. wechat_oa_menu  自定义菜单
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wechat_oa_menu`;
CREATE TABLE `wechat_oa_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `account_id` bigint(20) NOT NULL COMMENT '公众号 ID',
  `name` varchar(100) DEFAULT NULL COMMENT '菜单名称',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父菜单 ID (0 表示一级菜单)',
  `menu_type` int(11) DEFAULT NULL COMMENT '菜单类型: 1-一级菜单 2-二级菜单',
  `action_type` varchar(30) DEFAULT NULL COMMENT '动作类型: view/click/miniprogram/scancode_push/scancode_waitmsg',
  `url` varchar(500) DEFAULT NULL COMMENT '网页链接 (view/miniprogram 类型)',
  `mini_program_app_id` varchar(64) DEFAULT NULL COMMENT '小程序 AppID',
  `mini_program_page_path` varchar(200) DEFAULT NULL COMMENT '小程序页面路径',
  `menu_key` varchar(100) DEFAULT NULL COMMENT '菜单 KEY (click 类型)',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `status` int(11) NOT NULL DEFAULT 0 COMMENT '状态: 0-草稿 1-已发布',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  INDEX `idx_account_id` (`account_id`),
  INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自定义菜单';

-- -----------------------------------------------------------
-- 7. wechat_oa_user_tag  用户标签
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `wechat_oa_user_tag`;
CREATE TABLE `wechat_oa_user_tag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `account_id` bigint(20) NOT NULL COMMENT '公众号 ID',
  `tag_type` int(11) DEFAULT NULL COMMENT '标签类型: 1-手动标签 2-规则标签',
  `name` varchar(100) DEFAULT NULL COMMENT '标签名称',
  `rule_expression` varchar(500) DEFAULT NULL COMMENT '规则表达式 (规则标签)',
  `wechat_tag_id` bigint(20) DEFAULT NULL COMMENT '微信标签 ID',
  `user_count` int(11) DEFAULT 0 COMMENT '用户数量',
  `create_user_id` varchar(64) DEFAULT NULL COMMENT '创建人 ID',
  `create_user_no` varchar(64) DEFAULT NULL COMMENT '创建人工号',
  `create_user_name` varchar(64) DEFAULT NULL COMMENT '创建人姓名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user_id` varchar(64) DEFAULT NULL COMMENT '更新人 ID',
  `update_user_no` varchar(64) DEFAULT NULL COMMENT '更新人工号',
  `update_user_name` varchar(64) DEFAULT NULL COMMENT '更新人姓名',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` int(11) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-正常 1-删除',
  `valid_status` int(11) NOT NULL DEFAULT 1 COMMENT '数据状态 0-无效 1-有效',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪 ID',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `data_version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  INDEX `idx_account_id` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户标签';

SET FOREIGN_KEY_CHECKS = 1;
