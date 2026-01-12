-- ============================================================
-- 美术馆联合展览系统数据库初始化脚本
-- 包含：基础表、CMS模块表、扩展功能表
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS art_museum DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE art_museum;

-- ============================================================
-- 第一部分：系统基础表
-- ============================================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色',
    museum_id BIGINT COMMENT '所属美术馆ID',
    status TINYINT DEFAULT 1 COMMENT '状态:0禁用1正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 美术馆表
CREATE TABLE IF NOT EXISTS biz_art_museum (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '名称',
    description TEXT COMMENT '简介',
    cover_image VARCHAR(255) COMMENT '封面图',
    address VARCHAR(255) COMMENT '地址',
    phone VARCHAR(20) COMMENT '电话',
    open_time VARCHAR(100) COMMENT '开放时间',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='美术馆表';

-- 分类表
CREATE TABLE IF NOT EXISTS biz_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 艺术品表
CREATE TABLE IF NOT EXISTS biz_artwork (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    museum_id BIGINT NOT NULL COMMENT '所属美术馆',
    category_id BIGINT COMMENT '分类ID',
    name VARCHAR(100) NOT NULL COMMENT '名称',
    author VARCHAR(50) COMMENT '作者',
    era VARCHAR(50) COMMENT '年代',
    material VARCHAR(100) COMMENT '材质',
    size VARCHAR(100) COMMENT '尺寸',
    description TEXT COMMENT '描述',
    cover_image VARCHAR(255) COMMENT '封面图',
    images TEXT COMMENT '图片列表JSON',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='艺术品表';


-- 展览表
CREATE TABLE IF NOT EXISTS biz_exhibition (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    museum_id BIGINT NOT NULL COMMENT '美术馆ID',
    hall_id BIGINT COMMENT '展厅ID',
    name VARCHAR(100) NOT NULL COMMENT '展览名称',
    description TEXT COMMENT '展览描述',
    cover_image VARCHAR(255) COMMENT '封面图',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    daily_limit INT DEFAULT 100 COMMENT '每日限额',
    ticket_price DECIMAL(10,2) DEFAULT 0 COMMENT '票价',
    status TINYINT DEFAULT 0 COMMENT '状态:0草稿1待审核2已发布3进行中4已结束5已拒绝',
    reject_reason VARCHAR(500) COMMENT '拒绝原因',
    is_joint TINYINT DEFAULT 0 COMMENT '是否联展',
    joint_exhibition_id BIGINT COMMENT '联展ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='展览表';

-- 展览艺术品关联表
CREATE TABLE IF NOT EXISTS biz_exhibition_artwork (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exhibition_id BIGINT NOT NULL COMMENT '展览ID',
    artwork_id BIGINT NOT NULL COMMENT '艺术品ID',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_exhibition_artwork (exhibition_id, artwork_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='展览艺术品关联表';

-- 联合展览表
CREATE TABLE IF NOT EXISTS biz_joint_exhibition (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '联展名称',
    theme VARCHAR(200) COMMENT '主题',
    description TEXT COMMENT '描述',
    initiator_museum_id BIGINT NOT NULL COMMENT '发起美术馆ID',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    status TINYINT DEFAULT 0 COMMENT '状态:0筹备中1进行中2已结束',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='联合展览表';

-- 联合展览成员表
CREATE TABLE IF NOT EXISTS biz_joint_exhibition_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    joint_exhibition_id BIGINT NOT NULL COMMENT '联展ID',
    museum_id BIGINT NOT NULL COMMENT '美术馆ID',
    role TINYINT DEFAULT 2 COMMENT '角色:1发起方2参与方',
    status TINYINT DEFAULT 0 COMMENT '状态:0待确认1已确认2已拒绝',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='联合展览成员表';

-- 预约表
CREATE TABLE IF NOT EXISTS biz_reservation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_no VARCHAR(32) NOT NULL UNIQUE COMMENT '预约编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    exhibition_id BIGINT NOT NULL COMMENT '展览ID',
    time_slot_id BIGINT COMMENT '时段ID',
    visit_date DATE NOT NULL COMMENT '参观日期',
    visitor_name VARCHAR(50) NOT NULL COMMENT '参观人姓名',
    visitor_phone VARCHAR(20) NOT NULL COMMENT '参观人电话',
    visitor_count INT DEFAULT 1 COMMENT '参观人数',
    status TINYINT DEFAULT 1 COMMENT '状态:0已取消1已预约2已签到',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '用户名',
    module VARCHAR(50) COMMENT '操作模块',
    operation VARCHAR(100) COMMENT '操作类型',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';


-- ============================================================
-- 第二部分：CMS模块表
-- ============================================================

-- 页面模板表
CREATE TABLE IF NOT EXISTS `cms_page_template` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '模板名称',
  `code` varchar(50) NOT NULL COMMENT '模板编码',
  `type` varchar(20) NOT NULL COMMENT '模板类型: artwork-艺术品, exhibition-展览, artist-艺术家',
  `description` varchar(500) DEFAULT NULL COMMENT '模板描述',
  `preview_image` varchar(255) DEFAULT NULL COMMENT '预览图',
  `field_schema` text COMMENT '字段配置(JSON Schema)',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态: 0-禁用, 1-启用',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='页面模板表';

-- 艺术家表
CREATE TABLE IF NOT EXISTS `biz_artist` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '艺术家姓名',
  `name_en` varchar(100) DEFAULT NULL COMMENT '英文名',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `nationality` varchar(50) DEFAULT NULL COMMENT '国籍',
  `birth_year` varchar(20) DEFAULT NULL COMMENT '出生年份',
  `death_year` varchar(20) DEFAULT NULL COMMENT '逝世年份',
  `art_style` varchar(100) DEFAULT NULL COMMENT '艺术流派',
  `biography` varchar(500) DEFAULT NULL COMMENT '简介',
  `description` text COMMENT '详细介绍',
  `masterpieces` text COMMENT '代表作品(JSON数组)',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态: 0-禁用, 1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='艺术家表';

-- 艺术品内容表(CMS内容)
CREATE TABLE IF NOT EXISTS `cms_artwork_content` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `artwork_id` bigint(20) NOT NULL COMMENT '艺术品ID',
  `template_id` bigint(20) NOT NULL COMMENT '使用的模板ID',
  `artist_id` bigint(20) DEFAULT NULL COMMENT '艺术家ID',
  `content_data` text COMMENT '内容数据(JSON格式)',
  `published` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否发布: 0-草稿, 1-已发布',
  `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_artwork_id` (`artwork_id`),
  KEY `idx_template_id` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='艺术品内容表';


-- ============================================================
-- 第三部分：扩展功能表
-- ============================================================

-- 艺术品借出记录表
CREATE TABLE IF NOT EXISTS `biz_artwork_loan` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `artwork_id` bigint(20) NOT NULL COMMENT '艺术品ID',
  `from_museum_id` bigint(20) NOT NULL COMMENT '借出美术馆ID',
  `to_museum_id` bigint(20) NOT NULL COMMENT '借入美术馆ID',
  `exhibition_id` bigint(20) DEFAULT NULL COMMENT '关联展览ID',
  `loan_date` date NOT NULL COMMENT '借出日期',
  `return_date` date DEFAULT NULL COMMENT '归还日期',
  `expected_return_date` date NOT NULL COMMENT '预计归还日期',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态(1借出中2已归还)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_artwork_id` (`artwork_id`),
  KEY `idx_from_museum` (`from_museum_id`),
  KEY `idx_to_museum` (`to_museum_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='艺术品借出记录表';

-- 预约时段表
CREATE TABLE IF NOT EXISTS `biz_reservation_time_slot` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `exhibition_id` bigint(20) NOT NULL COMMENT '展览ID',
  `slot_date` date NOT NULL COMMENT '日期',
  `start_time` time NOT NULL COMMENT '开始时间',
  `end_time` time NOT NULL COMMENT '结束时间',
  `total_quota` int(11) NOT NULL COMMENT '总名额',
  `used_quota` int(11) NOT NULL DEFAULT '0' COMMENT '已用名额',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态(0关闭1开放)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_exhibition_date` (`exhibition_id`, `slot_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约时段表';

-- 候补预约表
CREATE TABLE IF NOT EXISTS `biz_reservation_waitlist` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `exhibition_id` bigint(20) NOT NULL COMMENT '展览ID',
  `time_slot_id` bigint(20) NOT NULL COMMENT '时段ID',
  `queue_number` int(11) NOT NULL COMMENT '排队序号',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态(0已取消1排队中2已转正3已过期)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_time_slot` (`time_slot_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='候补预约表';

-- 通知消息表
CREATE TABLE IF NOT EXISTS `sys_notification` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '接收用户ID',
  `title` varchar(100) NOT NULL COMMENT '通知标题',
  `content` text COMMENT '通知内容',
  `type` tinyint(1) DEFAULT '1' COMMENT '类型(1系统2预约3展览)',
  `is_read` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知消息表';

-- 联合展览艺术品表
CREATE TABLE IF NOT EXISTS `biz_joint_exhibition_artwork` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `joint_exhibition_id` bigint(20) NOT NULL COMMENT '联合展览ID',
  `artwork_id` bigint(20) NOT NULL COMMENT '艺术品ID',
  `museum_id` bigint(20) NOT NULL COMMENT '提供美术馆ID',
  `status` tinyint(1) NOT NULL DEFAULT '0' COMMENT '状态(0待审核1已通过2已拒绝)',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_joint_exhibition` (`joint_exhibition_id`),
  KEY `idx_artwork` (`artwork_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='联合展览艺术品表';

-- 联合展览结算表
CREATE TABLE IF NOT EXISTS `biz_joint_exhibition_settlement` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `joint_exhibition_id` bigint(20) NOT NULL COMMENT '联合展览ID',
  `museum_id` bigint(20) NOT NULL COMMENT '美术馆ID',
  `total_income` decimal(12,2) DEFAULT '0.00' COMMENT '总收入',
  `total_expense` decimal(12,2) DEFAULT '0.00' COMMENT '总支出',
  `settlement_amount` decimal(12,2) DEFAULT '0.00' COMMENT '结算金额',
  `status` tinyint(1) NOT NULL DEFAULT '0' COMMENT '状态(0待结算1已结算)',
  `settlement_time` datetime DEFAULT NULL COMMENT '结算时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_joint_exhibition` (`joint_exhibition_id`),
  KEY `idx_museum` (`museum_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='联合展览结算表';

-- 展厅表
CREATE TABLE IF NOT EXISTS `biz_museum_hall` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `museum_id` bigint(20) NOT NULL COMMENT '美术馆ID',
  `name` varchar(50) NOT NULL COMMENT '展厅名称',
  `floor` varchar(20) DEFAULT NULL COMMENT '所在楼层',
  `area` decimal(10,2) DEFAULT NULL COMMENT '面积(平方米)',
  `capacity` int(11) DEFAULT NULL COMMENT '容纳人数',
  `description` varchar(500) DEFAULT NULL COMMENT '展厅描述',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_museum_id` (`museum_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='展厅表';

-- 文件表
CREATE TABLE IF NOT EXISTS `sys_file` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `original_name` varchar(255) DEFAULT NULL COMMENT '原始文件名',
  `file_name` varchar(255) NOT NULL COMMENT '存储文件名',
  `file_path` varchar(500) NOT NULL COMMENT '文件路径',
  `file_url` varchar(500) DEFAULT NULL COMMENT '访问URL',
  `file_size` bigint(20) DEFAULT NULL COMMENT '文件大小(字节)',
  `file_type` varchar(50) DEFAULT NULL COMMENT '文件类型',
  `mime_type` varchar(100) DEFAULT NULL COMMENT 'MIME类型',
  `storage_type` varchar(20) DEFAULT 'local' COMMENT '存储类型',
  `create_by` bigint(20) DEFAULT NULL COMMENT '上传人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS `sys_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` text COMMENT '配置值',
  `config_type` varchar(50) DEFAULT NULL COMMENT '配置类型',
  `description` varchar(255) DEFAULT NULL COMMENT '配置描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';


-- ============================================================
-- 第四部分：初始化数据
-- ============================================================

-- 预置模板数据
INSERT INTO `cms_page_template` (`name`, `code`, `type`, `description`, `field_schema`, `status`, `sort`) VALUES
('经典图文模板', 'classic', 'artwork', '适合传统艺术品展示，包含大图、作品信息、艺术家介绍', 
'{"fields":[{"key":"heroImage","label":"主图","type":"image","required":true},{"key":"subtitle","label":"副标题","type":"text"},{"key":"story","label":"作品故事","type":"richtext"},{"key":"details","label":"作品细节","type":"imageList"},{"key":"artistIntro","label":"艺术家介绍","type":"richtext"}]}', 
1, 1),

('沉浸式大图模板', 'immersive', 'artwork', '全屏大图展示，适合视觉冲击力强的作品',
'{"fields":[{"key":"fullImage","label":"全屏大图","type":"image","required":true},{"key":"quote","label":"作品寄语","type":"text"},{"key":"gallery","label":"图片画廊","type":"imageList"},{"key":"video","label":"视频介绍","type":"video"}]}',
1, 2),

('时间线模板', 'timeline', 'artwork', '按时间线展示作品创作历程',
'{"fields":[{"key":"coverImage","label":"封面图","type":"image","required":true},{"key":"timeline","label":"时间线","type":"timeline"},{"key":"background","label":"创作背景","type":"richtext"}]}',
1, 3),

('图文叙事模板', 'narrative', 'artwork', '图文交替展示，讲述作品背后的故事',
'{"fields":[{"key":"sections","label":"内容段落","type":"sections"},{"key":"conclusion","label":"结语","type":"richtext"}]}',
1, 4),

('简约展示模板', 'minimal', 'artwork', '简洁风格，突出作品本身',
'{"fields":[{"key":"mainImage","label":"作品图片","type":"image","required":true},{"key":"description","label":"作品描述","type":"textarea"}]}',
1, 5);

-- 预置艺术家数据
INSERT INTO `biz_artist` (`name`, `name_en`, `nationality`, `birth_year`, `death_year`, `art_style`, `biography`, `status`) VALUES
('文森特·梵高', 'Vincent van Gogh', '荷兰', '1853', '1890', '后印象派', '荷兰后印象派画家，是后印象主义的先驱，深深影响了二十世纪艺术。', 1),
('克劳德·莫奈', 'Claude Monet', '法国', '1840', '1926', '印象派', '法国画家，印象派代表人物和创始人之一，以《睡莲》系列闻名于世。', 1),
('巴勃罗·毕加索', 'Pablo Picasso', '西班牙', '1881', '1973', '立体主义', '西班牙画家、雕塑家，现代艺术的创始人之一，立体主义运动的开创者。', 1),
('齐白石', NULL, '中国', '1864', '1957', '中国画', '中国近现代绘画大师，以花鸟虫鱼著称，尤以画虾闻名。', 1),
('张大千', NULL, '中国', '1899', '1983', '中国画', '中国泼墨画家、书法家，被誉为"五百年来一大千"。', 1);

-- 示例分类
INSERT INTO biz_category (parent_id, name, sort) VALUES 
(0, '绘画', 1),
(0, '雕塑', 2),
(0, '摄影', 3),
(1, '油画', 1),
(1, '国画', 2),
(1, '水彩', 3);

-- 示例美术馆
INSERT INTO biz_art_museum (name, description, address, phone, open_time, status) VALUES 
('中央美术馆', '国家级综合性美术馆', '北京市朝阳区', '010-12345678', '9:00-17:00', 1),
('现代艺术馆', '专注于现代艺术展示', '上海市浦东新区', '021-87654321', '10:00-18:00', 1);

-- 默认系统配置
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `description`) VALUES
('site_name', '美术馆联合展览系统', 'string', '网站名称'),
('site_logo', '/uploads/logo.png', 'string', '网站Logo'),
('reservation_advance_days', '7', 'number', '预约提前天数'),
('reservation_cancel_hours', '24', 'number', '取消预约提前小时数'),
('file_max_size', '10485760', 'number', '文件上传最大大小(字节)');

-- ============================================================
-- 注意事项
-- ============================================================
-- 1. 管理员账号由程序启动时自动初始化
--    可在 application.yml 中配置：
--    admin:
--      username: admin
--      password: admin123
--      nickname: 系统管理员
--
-- 2. 执行此脚本前请确保MySQL版本 >= 5.7
--
-- 3. 如需重新初始化，请先删除数据库：
--    DROP DATABASE IF EXISTS art_museum;
-- ============================================================
