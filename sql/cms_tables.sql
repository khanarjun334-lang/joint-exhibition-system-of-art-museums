-- CMS模块数据库表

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
