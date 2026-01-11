-- 缺失功能模块数据库表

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
