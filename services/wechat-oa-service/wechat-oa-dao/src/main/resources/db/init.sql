-- =====================================================
-- 微信公众号后台管理系统 - 数据库初始化脚本
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- 创建日期: 2026-04-11
-- =====================================================

CREATE DATABASE IF NOT EXISTS `wechat_oa` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `wechat_oa`;

-- =====================================================
-- 1. 微信公众号账号表
-- =====================================================
DROP TABLE IF EXISTS `wechat_oa_account`;
CREATE TABLE `wechat_oa_account` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `app_id` VARCHAR(64) NOT NULL COMMENT '微信 AppID',
    `app_secret` VARCHAR(128) NOT NULL COMMENT '微信 AppSecret（加密存储）',
    `name` VARCHAR(64) NOT NULL COMMENT '公众号名称',
    `avatar` VARCHAR(512) DEFAULT NULL COMMENT '公众号头像 URL',
    `account_type` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '账号类型：1-订阅号，2-服务号',
    `certification_type` TINYINT(4) DEFAULT 0 COMMENT '认证类型：0-未认证，1-已认证',
    `original_id` VARCHAR(64) DEFAULT NULL COMMENT '原始ID',
    `principal_name` VARCHAR(128) DEFAULT NULL COMMENT '主体名称',
    `qr_code_url` VARCHAR(512) DEFAULT NULL COMMENT '二维码 URL',
    `access_token` VARCHAR(512) DEFAULT NULL COMMENT 'access_token（加密存储）',
    `token_expire_time` DATETIME DEFAULT NULL COMMENT 'access_token 过期时间',
    `status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常，2-授权过期',
    `auth_expire_time` DATETIME DEFAULT NULL COMMENT '授权到期时间',
    `remaining_quota` INT(11) DEFAULT 4 COMMENT '剩余群发次数',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '调用链追踪ID',
    `create_user_id` VARCHAR(64) DEFAULT NULL COMMENT '创建用户ID',
    `create_user_no` VARCHAR(64) DEFAULT NULL COMMENT '创建用户工号',
    `create_user_name` VARCHAR(64) DEFAULT NULL COMMENT '创建用户姓名',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_user_id` VARCHAR(64) DEFAULT NULL COMMENT '更新用户ID',
    `update_user_no` VARCHAR(64) DEFAULT NULL COMMENT '更新用户工号',
    `update_user_name` VARCHAR(64) DEFAULT NULL COMMENT '更新用户姓名',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `delete_flag` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    `valid_status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `data_version` INT(11) NOT NULL DEFAULT 0 COMMENT '数据版本号（乐观锁）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_app_id` (`app_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='微信公众号账号表';

-- =====================================================
-- 2. 自动回复规则表
-- =====================================================
DROP TABLE IF EXISTS `wechat_oa_auto_reply_rule`;
CREATE TABLE `wechat_oa_auto_reply_rule` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `account_id` BIGINT(20) NOT NULL COMMENT '公众号ID',
    `rule_type` TINYINT(4) NOT NULL COMMENT '规则类型：1-关注回复，2-关键词回复，3-收到消息回复',
    `rule_name` VARCHAR(64) NOT NULL COMMENT '规则名称',
    `match_mode` TINYINT(4) DEFAULT 1 COMMENT '匹配模式：1-全匹配，2-半匹配',
    `keywords` TEXT DEFAULT NULL COMMENT '关键词（JSON数组）',
    `reply_type` TINYINT(4) NOT NULL COMMENT '回复类型：1-文本，2-图文，3-图片，4-视频，5-音乐',
    `reply_content` TEXT NOT NULL COMMENT '回复内容（JSON格式）',
    `priority` INT(11) NOT NULL DEFAULT 0 COMMENT '优先级（数字越小优先级越高）',
    `enabled` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    `effective_time` DATETIME DEFAULT NULL COMMENT '生效时间',
    `expire_time` DATETIME DEFAULT NULL COMMENT '失效时间',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '调用链追踪ID',
    `create_user_id` VARCHAR(64) DEFAULT NULL COMMENT '创建用户ID',
    `create_user_no` VARCHAR(64) DEFAULT NULL COMMENT '创建用户工号',
    `create_user_name` VARCHAR(64) DEFAULT NULL COMMENT '创建用户姓名',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_user_id` VARCHAR(64) DEFAULT NULL COMMENT '更新用户ID',
    `update_user_no` VARCHAR(64) DEFAULT NULL COMMENT '更新用户工号',
    `update_user_name` VARCHAR(64) DEFAULT NULL COMMENT '更新用户姓名',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `delete_flag` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    `valid_status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `data_version` INT(11) NOT NULL DEFAULT 0 COMMENT '数据版本号（乐观锁）',
    PRIMARY KEY (`id`),
    KEY `idx_account_id` (`account_id`),
    KEY `idx_rule_type` (`rule_type`),
    KEY `idx_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='自动回复规则表';

-- =====================================================
-- 3. 粉丝用户表
-- =====================================================
DROP TABLE IF EXISTS `wechat_oa_fan_user`;
CREATE TABLE `wechat_oa_fan_user` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `account_id` BIGINT(20) NOT NULL COMMENT '公众号ID',
    `open_id` VARCHAR(64) NOT NULL COMMENT '微信 OpenID',
    `union_id` VARCHAR(64) DEFAULT NULL COMMENT '微信 UnionID',
    `nickname` VARCHAR(128) DEFAULT NULL COMMENT '昵称',
    `head_img_url` VARCHAR(512) DEFAULT NULL COMMENT '头像 URL',
    `sex` TINYINT(4) DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    `country` VARCHAR(64) DEFAULT NULL COMMENT '国家',
    `province` VARCHAR(64) DEFAULT NULL COMMENT '省份',
    `city` VARCHAR(64) DEFAULT NULL COMMENT '城市',
    `language` VARCHAR(32) DEFAULT NULL COMMENT '语言',
    `subscribe_status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '关注状态：0-已取消关注，1-已关注',
    `subscribe_time` DATETIME DEFAULT NULL COMMENT '关注时间',
    `unsubscribe_time` DATETIME DEFAULT NULL COMMENT '取消关注时间',
    `tag_ids` VARCHAR(512) DEFAULT NULL COMMENT '标签ID列表（逗号分隔）',
    `blacklist` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '是否黑名单：0-否，1-是',
    `last_interact_time` DATETIME DEFAULT NULL COMMENT '最后互动时间',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '调用链追踪ID',
    `create_user_id` VARCHAR(64) DEFAULT NULL COMMENT '创建用户ID',
    `create_user_no` VARCHAR(64) DEFAULT NULL COMMENT '创建用户工号',
    `create_user_name` VARCHAR(64) DEFAULT NULL COMMENT '创建用户姓名',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_user_id` VARCHAR(64) DEFAULT NULL COMMENT '更新用户ID',
    `update_user_no` VARCHAR(64) DEFAULT NULL COMMENT '更新用户工号',
    `update_user_name` VARCHAR(64) DEFAULT NULL COMMENT '更新用户姓名',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `delete_flag` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    `valid_status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `data_version` INT(11) NOT NULL DEFAULT 0 COMMENT '数据版本号（乐观锁）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_account_openid` (`account_id`, `open_id`),
    KEY `idx_subscribe_status` (`subscribe_status`),
    KEY `idx_subscribe_time` (`subscribe_time`),
    KEY `idx_blacklist` (`blacklist`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='粉丝用户表';

-- =====================================================
-- 4. 用户标签表
-- =====================================================
DROP TABLE IF EXISTS `wechat_oa_user_tag`;
CREATE TABLE `wechat_oa_user_tag` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `account_id` BIGINT(20) NOT NULL COMMENT '公众号ID',
    `tag_type` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '标签类型：1-手动标签，2-规则标签',
    `name` VARCHAR(64) NOT NULL COMMENT '标签名称',
    `rule_expression` TEXT DEFAULT NULL COMMENT '规则表达式（规则标签）',
    `wechat_tag_id` BIGINT(20) DEFAULT NULL COMMENT '微信标签ID',
    `user_count` INT(11) NOT NULL DEFAULT 0 COMMENT '用户数量',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '调用链追踪ID',
    `create_user_id` VARCHAR(64) DEFAULT NULL COMMENT '创建用户ID',
    `create_user_no` VARCHAR(64) DEFAULT NULL COMMENT '创建用户工号',
    `create_user_name` VARCHAR(64) DEFAULT NULL COMMENT '创建用户姓名',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_user_id` VARCHAR(64) DEFAULT NULL COMMENT '更新用户ID',
    `update_user_no` VARCHAR(64) DEFAULT NULL COMMENT '更新用户工号',
    `update_user_name` VARCHAR(64) DEFAULT NULL COMMENT '更新用户姓名',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `delete_flag` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    `valid_status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `data_version` INT(11) NOT NULL DEFAULT 0 COMMENT '数据版本号（乐观锁）',
    PRIMARY KEY (`id`),
    KEY `idx_account_id` (`account_id`),
    KEY `idx_wechat_tag_id` (`wechat_tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户标签表';

-- =====================================================
-- 5. 图文文章表
-- =====================================================
DROP TABLE IF EXISTS `wechat_oa_article`;
CREATE TABLE `wechat_oa_article` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `account_id` BIGINT(20) NOT NULL COMMENT '公众号ID',
    `title` VARCHAR(128) NOT NULL COMMENT '标题',
    `author` VARCHAR(64) DEFAULT NULL COMMENT '作者',
    `cover_image` VARCHAR(512) DEFAULT NULL COMMENT '封面图 URL',
    `summary` VARCHAR(256) DEFAULT NULL COMMENT '摘要',
    `content` LONGTEXT COMMENT '正文内容（HTML）',
    `read_more_url` VARCHAR(512) DEFAULT NULL COMMENT '阅读原文链接',
    `status` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-已发布，2-已删除',
    `media_id` VARCHAR(128) DEFAULT NULL COMMENT '微信素材 media_id',
    `comment_flag` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '是否打开评论：0-关闭，1-打开',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `read_count` INT(11) NOT NULL DEFAULT 0 COMMENT '阅读量',
    `share_count` INT(11) NOT NULL DEFAULT 0 COMMENT '分享量',
    `fav_count` INT(11) NOT NULL DEFAULT 0 COMMENT '收藏量',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '调用链追踪ID',
    `create_user_id` VARCHAR(64) DEFAULT NULL COMMENT '创建用户ID',
    `create_user_no` VARCHAR(64) DEFAULT NULL COMMENT '创建用户工号',
    `create_user_name` VARCHAR(64) DEFAULT NULL COMMENT '创建用户姓名',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_user_id` VARCHAR(64) DEFAULT NULL COMMENT '更新用户ID',
    `update_user_no` VARCHAR(64) DEFAULT NULL COMMENT '更新用户工号',
    `update_user_name` VARCHAR(64) DEFAULT NULL COMMENT '更新用户姓名',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `delete_flag` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    `valid_status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `data_version` INT(11) NOT NULL DEFAULT 0 COMMENT '数据版本号（乐观锁）',
    PRIMARY KEY (`id`),
    KEY `idx_account_id` (`account_id`),
    KEY `idx_status` (`status`),
    KEY `idx_publish_time` (`publish_time`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图文文章表';

-- =====================================================
-- 6. 素材表
-- =====================================================
DROP TABLE IF EXISTS `wechat_oa_material`;
CREATE TABLE `wechat_oa_material` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `account_id` BIGINT(20) NOT NULL COMMENT '公众号ID',
    `type` TINYINT(4) NOT NULL COMMENT '素材类型：1-图片，2-语音，3-视频，4-缩略图',
    `name` VARCHAR(128) NOT NULL COMMENT '素材名称',
    `file_url` VARCHAR(512) DEFAULT NULL COMMENT '文件 URL（本地存储）',
    `media_id` VARCHAR(128) DEFAULT NULL COMMENT '微信 media_id',
    `wechat_url` VARCHAR(512) DEFAULT NULL COMMENT '微信 URL',
    `file_size` BIGINT(20) DEFAULT NULL COMMENT '文件大小（字节）',
    `content_type` VARCHAR(64) DEFAULT NULL COMMENT '文件类型（MIME）',
    `is_permanent` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '是否永久素材：0-临时，1-永久',
    `category` VARCHAR(64) DEFAULT NULL COMMENT '分类/文件夹',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '调用链追踪ID',
    `create_user_id` VARCHAR(64) DEFAULT NULL COMMENT '创建用户ID',
    `create_user_no` VARCHAR(64) DEFAULT NULL COMMENT '创建用户工号',
    `create_user_name` VARCHAR(64) DEFAULT NULL COMMENT '创建用户姓名',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_user_id` VARCHAR(64) DEFAULT NULL COMMENT '更新用户ID',
    `update_user_no` VARCHAR(64) DEFAULT NULL COMMENT '更新用户工号',
    `update_user_name` VARCHAR(64) DEFAULT NULL COMMENT '更新用户姓名',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `delete_flag` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    `valid_status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `data_version` INT(11) NOT NULL DEFAULT 0 COMMENT '数据版本号（乐观锁）',
    PRIMARY KEY (`id`),
    KEY `idx_account_id` (`account_id`),
    KEY `idx_type` (`type`),
    KEY `idx_is_permanent` (`is_permanent`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='素材表';

-- =====================================================
-- 7. 自定义菜单表
-- =====================================================
DROP TABLE IF EXISTS `wechat_oa_menu`;
CREATE TABLE `wechat_oa_menu` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `account_id` BIGINT(20) NOT NULL COMMENT '公众号ID',
    `name` VARCHAR(64) NOT NULL COMMENT '菜单名称',
    `parent_id` BIGINT(20) NOT NULL DEFAULT 0 COMMENT '父菜单ID（0表示一级菜单）',
    `menu_type` TINYINT(4) NOT NULL COMMENT '菜单类型：1-一级菜单，2-二级菜单',
    `action_type` VARCHAR(32) DEFAULT NULL COMMENT '动作类型：view, click, miniprogram, scancode_push',
    `url` VARCHAR(512) DEFAULT NULL COMMENT '网页链接（view/miniprogram类型）',
    `mini_program_app_id` VARCHAR(64) DEFAULT NULL COMMENT '小程序 AppID',
    `mini_program_page_path` VARCHAR(256) DEFAULT NULL COMMENT '小程序页面路径',
    `menu_key` VARCHAR(64) DEFAULT NULL COMMENT '菜单 KEY（click类型）',
    `sort` INT(11) NOT NULL DEFAULT 0 COMMENT '排序',
    `status` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-已发布',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '调用链追踪ID',
    `create_user_id` VARCHAR(64) DEFAULT NULL COMMENT '创建用户ID',
    `create_user_no` VARCHAR(64) DEFAULT NULL COMMENT '创建用户工号',
    `create_user_name` VARCHAR(64) DEFAULT NULL COMMENT '创建用户姓名',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_user_id` VARCHAR(64) DEFAULT NULL COMMENT '更新用户ID',
    `update_user_no` VARCHAR(64) DEFAULT NULL COMMENT '更新用户工号',
    `update_user_name` VARCHAR(64) DEFAULT NULL COMMENT '更新用户姓名',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `delete_flag` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    `valid_status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '数据状态：0-无效，1-有效',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `data_version` INT(11) NOT NULL DEFAULT 0 COMMENT '数据版本号（乐观锁）',
    PRIMARY KEY (`id`),
    KEY `idx_account_id` (`account_id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='自定义菜单表';

-- =====================================================
-- 初始数据
-- =====================================================

-- 插入测试公众号（AppSecret 为示例，实际使用时需替换）
INSERT INTO `wechat_oa_account` (`app_id`, `app_secret`, `name`, `account_type`, `status`, `create_user_name`)
VALUES ('wx_test_app_id', 'encrypted_app_secret', '测试公众号', 1, 1, '系统初始化');
