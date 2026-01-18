-- ============================================================
-- 美术馆联合展览系统 - 完整建表脚本
-- 版本: 2.0
-- 创建日期: 2026-01-18
-- 说明: 包含所有表结构定义、索引、约束和数据修复
-- ============================================================

-- 删除已存在的数据库（谨慎使用）
-- DROP DATABASE IF EXISTS art_museum;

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
    museum_id BIGINT COMMENT '所属美术馆ID（主要美术馆，用于向后兼容）',
    status TINYINT DEFAULT 1 COMMENT '状态:0禁用1正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_museum_id (museum_id),
    INDEX idx_role (role),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户美术馆关联表（支持一个用户管理多个美术馆）
CREATE TABLE IF NOT EXISTS sys_user_museum (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    museum_id BIGINT NOT NULL COMMENT '美术馆ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_museum (user_id, museum_id),
    INDEX idx_user_id (user_id),
    INDEX idx_museum_id (museum_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户美术馆关联表';

-- 美术馆表
CREATE TABLE IF NOT EXISTS biz_art_museum (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '名称',
    description TEXT COMMENT '简介',
    cover_image VARCHAR(255) COMMENT '封面图',
    images TEXT COMMENT '图片列表（JSON格式）',
    address VARCHAR(255) COMMENT '地址',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    website VARCHAR(200) COMMENT '官网',
    open_time VARCHAR(100) COMMENT '开放时间',
    weekday_open_time VARCHAR(50) COMMENT '工作日开放时间（如：09:00-17:00）',
    weekend_open_time VARCHAR(50) COMMENT '周末开放时间（如：09:00-18:00）',
    closed_days VARCHAR(50) COMMENT '休息日（如：周一）',
    holiday_open_time VARCHAR(50) COMMENT '节假日开放时间',
    facilities TEXT COMMENT '设施列表（JSON格式）',
    transportation TEXT COMMENT '交通指南',
    parking_info VARCHAR(500) COMMENT '停车信息',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='美术馆表';

-- 分类表
CREATE TABLE IF NOT EXISTS biz_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 艺术家表
CREATE TABLE IF NOT EXISTS biz_artist (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '艺术家姓名',
    name_en VARCHAR(100) COMMENT '英文名',
    avatar VARCHAR(255) COMMENT '头像',
    nationality VARCHAR(50) COMMENT '国籍',
    birth_year VARCHAR(20) COMMENT '出生年份',
    death_year VARCHAR(20) COMMENT '逝世年份',
    art_style VARCHAR(100) COMMENT '艺术流派',
    biography VARCHAR(500) COMMENT '简介',
    description TEXT COMMENT '详细介绍',
    masterpieces TEXT COMMENT '代表作品(JSON数组)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='艺术家表';

-- 艺术品表
CREATE TABLE IF NOT EXISTS biz_artwork (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    museum_id BIGINT NOT NULL COMMENT '所属美术馆',
    category_id BIGINT COMMENT '分类ID',
    name VARCHAR(100) NOT NULL COMMENT '名称',
    author VARCHAR(50) COMMENT '作者',
    era VARCHAR(50) COMMENT '年代',
    creation_year INT COMMENT '创作年份',
    art_style VARCHAR(100) COMMENT '艺术流派',
    collection_no VARCHAR(100) COMMENT '收藏编号',
    material VARCHAR(100) COMMENT '材质',
    size VARCHAR(100) COMMENT '尺寸',
    description TEXT COMMENT '描述',
    cover_image VARCHAR(255) COMMENT '封面图',
    images TEXT COMMENT '图片列表JSON',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '状态',
    physical_status INT DEFAULT 0 COMMENT '实物状态: 0-在库, 1-展出中, 2-借出, 3-维护中',
    current_location VARCHAR(200) COMMENT '当前位置（展厅/库房）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_museum_id (museum_id),
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    INDEX idx_physical_status (physical_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='艺术品表';

-- 展厅表
CREATE TABLE IF NOT EXISTS biz_museum_hall (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    museum_id BIGINT NOT NULL COMMENT '美术馆ID',
    name VARCHAR(50) NOT NULL COMMENT '展厅名称',
    floor VARCHAR(20) COMMENT '所在楼层',
    area DECIMAL(10,2) COMMENT '面积(平方米)',
    capacity INT COMMENT '容纳人数',
    description VARCHAR(500) COMMENT '展厅描述',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_museum_id (museum_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='展厅表';

-- 展览表
CREATE TABLE IF NOT EXISTS biz_exhibition (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    museum_id BIGINT NOT NULL COMMENT '美术馆ID',
    hall_id BIGINT COMMENT '展厅ID',
    name VARCHAR(100) NOT NULL COMMENT '展览名称',
    theme VARCHAR(200) COMMENT '展览主题',
    description TEXT COMMENT '展览描述',
    curator VARCHAR(100) COMMENT '策展人',
    curator_note TEXT COMMENT '策展人寄语',
    visit_notice TEXT COMMENT '参观须知',
    highlights TEXT COMMENT '展览亮点',
    cover_image VARCHAR(255) COMMENT '封面图',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    daily_open_time VARCHAR(50) COMMENT '每日开放时间（如：09:00-17:00）',
    closed_days VARCHAR(50) COMMENT '休息日（如：周一）',
    daily_limit INT DEFAULT 100 COMMENT '每日限额',
    ticket_price DECIMAL(10,2) DEFAULT 0 COMMENT '票价',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 0 COMMENT '状态:0草稿1待审核2已发布3进行中4已结束5已拒绝',
    reject_reason VARCHAR(500) COMMENT '拒绝原因',
    is_joint TINYINT DEFAULT 0 COMMENT '是否联展',
    joint_exhibition_id BIGINT COMMENT '联展ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_museum_id (museum_id),
    INDEX idx_status (status),
    INDEX idx_date_range (start_date, end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='展览表';

-- 展览艺术品关联表
CREATE TABLE IF NOT EXISTS biz_exhibition_artwork (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exhibition_id BIGINT NOT NULL COMMENT '展览ID',
    artwork_id BIGINT NOT NULL COMMENT '艺术品ID',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_exhibition_artwork (exhibition_id, artwork_id),
    INDEX idx_exhibition_id (exhibition_id),
    INDEX idx_artwork_id (artwork_id)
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
    deleted TINYINT DEFAULT 0,
    INDEX idx_initiator_museum_id (initiator_museum_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='联合展览表';

-- 联合展览成员表
CREATE TABLE IF NOT EXISTS biz_joint_exhibition_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    joint_exhibition_id BIGINT NOT NULL COMMENT '联展ID',
    museum_id BIGINT NOT NULL COMMENT '美术馆ID',
    role TINYINT DEFAULT 2 COMMENT '角色:1发起方2参与方',
    status TINYINT DEFAULT 0 COMMENT '状态:0待确认1已确认2已拒绝',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_joint_exhibition_id (joint_exhibition_id),
    INDEX idx_museum_id (museum_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='联合展览成员表';

-- 联合展览艺术品表
CREATE TABLE IF NOT EXISTS biz_joint_exhibition_artwork (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    joint_exhibition_id BIGINT NOT NULL COMMENT '联合展览ID',
    artwork_id BIGINT NOT NULL COMMENT '艺术品ID',
    museum_id BIGINT NOT NULL COMMENT '提供美术馆ID',
    status TINYINT DEFAULT 0 COMMENT '状态(0待审核1已通过2已拒绝)',
    submit_time DATETIME COMMENT '提交时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_joint_exhibition_id (joint_exhibition_id),
    INDEX idx_artwork_id (artwork_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='联合展览艺术品表';

-- 联合展览结算表
CREATE TABLE IF NOT EXISTS biz_joint_exhibition_settlement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    joint_exhibition_id BIGINT NOT NULL COMMENT '联合展览ID',
    museum_id BIGINT NOT NULL COMMENT '美术馆ID',
    total_income DECIMAL(12,2) DEFAULT 0.00 COMMENT '总收入',
    total_expense DECIMAL(12,2) DEFAULT 0.00 COMMENT '总支出',
    settlement_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '结算金额',
    status TINYINT DEFAULT 0 COMMENT '状态(0待结算1已结算)',
    settlement_time DATETIME COMMENT '结算时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_joint_exhibition_id (joint_exhibition_id),
    INDEX idx_museum_id (museum_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='联合展览结算表';

-- 艺术品借出记录表
CREATE TABLE IF NOT EXISTS biz_artwork_loan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    artwork_id BIGINT NOT NULL COMMENT '艺术品ID',
    from_museum_id BIGINT NOT NULL COMMENT '借出美术馆ID',
    to_museum_id BIGINT NOT NULL COMMENT '借入美术馆ID',
    exhibition_id BIGINT COMMENT '关联展览ID',
    loan_date DATE NOT NULL COMMENT '借出日期',
    return_date DATE COMMENT '归还日期',
    expected_return_date DATE NOT NULL COMMENT '预计归还日期',
    status TINYINT DEFAULT 1 COMMENT '状态(1借出中2已归还)',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_artwork_id (artwork_id),
    INDEX idx_from_museum_id (from_museum_id),
    INDEX idx_to_museum_id (to_museum_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='艺术品借出记录表';

-- 预约表
CREATE TABLE IF NOT EXISTS biz_reservation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_no VARCHAR(32) NOT NULL UNIQUE COMMENT '预约编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    exhibition_id BIGINT NOT NULL COMMENT '展览ID',
    time_slot_id BIGINT COMMENT '时段ID',
    visit_date DATE NOT NULL COMMENT '参观日期',
    visit_time VARCHAR(20) COMMENT '参观时段（如：10:00-12:00）',
    visitor_name VARCHAR(50) NOT NULL COMMENT '参观人姓名',
    visitor_phone VARCHAR(20) NOT NULL COMMENT '参观人电话',
    visitor_count INT DEFAULT 1 COMMENT '参观人数',
    remarks VARCHAR(500) COMMENT '预约备注',
    status TINYINT DEFAULT 1 COMMENT '状态:0已取消1已预约2已签到',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_exhibition_date (exhibition_id, visit_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 预约时段表
CREATE TABLE IF NOT EXISTS biz_reservation_time_slot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exhibition_id BIGINT NOT NULL COMMENT '展览ID',
    slot_date DATE NOT NULL COMMENT '日期',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME NOT NULL COMMENT '结束时间',
    total_quota INT NOT NULL COMMENT '总名额',
    used_quota INT DEFAULT 0 COMMENT '已用名额',
    status TINYINT DEFAULT 1 COMMENT '状态(0关闭1开放)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_exhibition_date (exhibition_id, slot_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约时段表';

-- 候补预约表
CREATE TABLE IF NOT EXISTS biz_reservation_waitlist (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    exhibition_id BIGINT NOT NULL COMMENT '展览ID',
    time_slot_id BIGINT NOT NULL COMMENT '时段ID',
    queue_number INT NOT NULL COMMENT '排队序号',
    status TINYINT DEFAULT 1 COMMENT '状态(0已取消1排队中2已转正3已过期)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_time_slot_id (time_slot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='候补预约表';

-- ============================================================
-- 第二部分：CMS模块表
-- ============================================================

-- 页面模板表
CREATE TABLE IF NOT EXISTS cms_page_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '模板名称',
    code VARCHAR(50) NOT NULL COMMENT '模板编码',
    type VARCHAR(20) NOT NULL COMMENT '模板类型: artwork-艺术品, exhibition-展览, artist-艺术家',
    description VARCHAR(500) COMMENT '模板描述',
    preview_image VARCHAR(255) COMMENT '预览图',
    field_schema TEXT COMMENT '字段配置(JSON Schema)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_code (code),
    INDEX idx_type (type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='页面模板表';

-- 艺术品内容表(CMS内容)
CREATE TABLE IF NOT EXISTS cms_artwork_content (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    artwork_id BIGINT NOT NULL COMMENT '艺术品ID',
    template_id BIGINT NOT NULL COMMENT '使用的模板ID',
    artist_id BIGINT COMMENT '艺术家ID',
    content_data TEXT COMMENT '内容数据(JSON格式)',
    published TINYINT DEFAULT 0 COMMENT '是否发布: 0-草稿, 1-已发布',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_artwork_id (artwork_id),
    INDEX idx_template_id (template_id),
    INDEX idx_published (published)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='艺术品内容表';

-- CMS新闻/公告表
CREATE TABLE IF NOT EXISTS cms_news (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    subtitle VARCHAR(300) COMMENT '副标题',
    cover_image VARCHAR(500) COMMENT '封面图片',
    summary TEXT COMMENT '摘要',
    content LONGTEXT COMMENT '内容（富文本）',
    category VARCHAR(50) COMMENT '分类：新品上线、展览预告、活动通知、馆内动态',
    tags VARCHAR(500) COMMENT '标签（逗号分隔）',
    author VARCHAR(100) COMMENT '作者',
    museum_id BIGINT COMMENT '关联美术馆ID',
    exhibition_id BIGINT COMMENT '关联展览ID',
    artwork_id BIGINT COMMENT '关联艺术品ID',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    is_featured TINYINT DEFAULT 0 COMMENT '是否精选：0-否，1-是',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
    status TINYINT DEFAULT 0 COMMENT '状态：0-草稿，1-已发布，2-已下架',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_publish_time (publish_time),
    INDEX idx_museum_id (museum_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CMS新闻公告表';

-- 首页轮播图表
CREATE TABLE IF NOT EXISTS cms_banner (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    subtitle VARCHAR(300) COMMENT '副标题',
    image VARCHAR(500) NOT NULL COMMENT '图片URL',
    mobile_image VARCHAR(500) COMMENT '移动端图片URL',
    link_type VARCHAR(50) COMMENT '链接类型：news-新闻，exhibition-展览，artwork-艺术品，museum-美术馆，external-外部链接',
    link_id BIGINT COMMENT '关联ID（根据link_type）',
    link_url VARCHAR(500) COMMENT '外部链接URL',
    position VARCHAR(50) DEFAULT 'home' COMMENT '展示位置：home-首页，user-用户首页',
    sort_order INT DEFAULT 0 COMMENT '排序（数字越大越靠前）',
    background_color VARCHAR(50) COMMENT '背景颜色',
    text_color VARCHAR(50) DEFAULT '#FFFFFF' COMMENT '文字颜色',
    button_text VARCHAR(50) COMMENT '按钮文字',
    button_color VARCHAR(50) COMMENT '按钮颜色',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    click_count INT DEFAULT 0 COMMENT '点击次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_position (position),
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页轮播图表';

-- ============================================================
-- 第三部分：系统管理表
-- ============================================================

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
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 通知消息表
CREATE TABLE IF NOT EXISTS sys_notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    title VARCHAR(100) NOT NULL COMMENT '通知标题',
    content TEXT COMMENT '通知内容',
    type TINYINT DEFAULT 1 COMMENT '类型(1系统2预约3展览)',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读',
    read_time DATETIME COMMENT '阅读时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知消息表';

-- 文件表
CREATE TABLE IF NOT EXISTS sys_file (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    original_name VARCHAR(255) COMMENT '原始文件名',
    file_name VARCHAR(255) NOT NULL COMMENT '存储文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_url VARCHAR(500) COMMENT '访问URL',
    file_size BIGINT COMMENT '文件大小(字节)',
    file_type VARCHAR(50) COMMENT '文件类型',
    mime_type VARCHAR(100) COMMENT 'MIME类型',
    storage_type VARCHAR(20) DEFAULT 'local' COMMENT '存储类型',
    is_temp TINYINT DEFAULT 1 COMMENT '是否临时文件：0-正式，1-临时',
    create_by BIGINT COMMENT '上传人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_temp_create (is_temp, create_time),
    INDEX idx_create_by (create_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_type VARCHAR(50) COMMENT '配置类型',
    description VARCHAR(255) COMMENT '配置描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 复合索引：展览ID + 状态
-- 用于按展览查询预约状态分布
CREATE INDEX IF NOT EXISTS idx_reservation_exhibition_status ON biz_reservation(exhibition_id, status);

-- 复合索引：状态 + 更新时间
-- 用于查询今日签到数（status=2 且 update_time 为今日）
CREATE INDEX IF NOT EXISTS idx_reservation_status_update ON biz_reservation(status, update_time);

-- ============================================================
-- 第四部分：性能优化索引
-- ============================================================

-- biz_artwork 表额外索引
-- 复合索引：美术馆ID + 分类
-- 用于按美术馆查询分类分布
CREATE INDEX IF NOT EXISTS idx_artwork_museum_category ON biz_artwork(museum_id, category_id);

-- biz_exhibition 表额外索引
-- 复合索引：美术馆ID + 状态
-- 用于按美术馆查询展览状态分布
CREATE INDEX IF NOT EXISTS idx_exhibition_museum_status ON biz_exhibition(museum_id, status);

-- 复合索引：美术馆ID + 日期范围
-- 用于按美术馆查询进行中的展览
CREATE INDEX IF NOT EXISTS idx_exhibition_museum_dates ON biz_exhibition(museum_id, start_date, end_date);

-- ============================================================
-- 第五部分：数据初始化和修复
-- ============================================================

-- 从现有用户数据中迁移关联关系（如果sys_user_museum表为空）
INSERT IGNORE INTO sys_user_museum (user_id, museum_id)
SELECT id, museum_id 
FROM sys_user 
WHERE museum_id IS NOT NULL 
  AND role IN ('MUSEUM_ADMIN', 'MUSEUM_STAFF')
  AND NOT EXISTS (
    SELECT 1 FROM sys_user_museum 
    WHERE sys_user_museum.user_id = sys_user.id 
      AND sys_user_museum.museum_id = sys_user.museum_id
  );

-- ============================================================
-- 执行说明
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
--
-- 4. 测试数据请执行 02_test_data.sql
--
-- 5. 本脚本包含以下内容：
--    - 数据库创建
--    - 所有表结构定义
--    - 基础索引
--    - 性能优化索引
--    - 数据迁移和修复
--
-- 6. 索引说明：
--    - 使用 CREATE INDEX IF NOT EXISTS 语法，可安全重复执行
--    - 建议在数据量较大时，在业务低峰期执行
--    - 执行后可使用 EXPLAIN 分析查询计划验证索引效果
--
-- 7. 验证索引示例：
--    EXPLAIN SELECT COUNT(*) FROM biz_artwork WHERE museum_id = 1;
--    EXPLAIN SELECT COUNT(*) FROM biz_exhibition WHERE museum_id = 1 AND CURDATE() BETWEEN start_date AND end_date;
--    EXPLAIN SELECT COUNT(*) FROM biz_reservation r INNER JOIN biz_exhibition e ON r.exhibition_id = e.id WHERE e.museum_id = 1;
-- ============================================================
