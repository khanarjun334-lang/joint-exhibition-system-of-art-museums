-- 紧急数据库架构更新
-- 添加核心缺失字段以支持基本功能

-- ============================================
-- 1. 预约表 (biz_reservation) - 添加时段和备注
-- ============================================

-- 添加参观时段
ALTER TABLE biz_reservation 
ADD COLUMN visit_time VARCHAR(20) COMMENT '参观时段（如：10:00-12:00）' AFTER visit_date;

-- 添加备注
ALTER TABLE biz_reservation 
ADD COLUMN remarks VARCHAR(500) COMMENT '预约备注' AFTER visitor_count;

-- ============================================
-- 2. 展览表 (biz_exhibition) - 添加开放时间和详细信息
-- ============================================

-- 添加每日开放时间
ALTER TABLE biz_exhibition 
ADD COLUMN daily_open_time VARCHAR(50) COMMENT '每日开放时间（如：09:00-17:00）' AFTER end_date;

-- 添加休息日
ALTER TABLE biz_exhibition 
ADD COLUMN closed_days VARCHAR(50) COMMENT '休息日（如：周一）' AFTER daily_open_time;

-- 添加策展人
ALTER TABLE biz_exhibition 
ADD COLUMN curator VARCHAR(100) COMMENT '策展人' AFTER description;

-- 添加策展人寄语
ALTER TABLE biz_exhibition 
ADD COLUMN curator_note TEXT COMMENT '策展人寄语' AFTER curator;

-- 添加参观须知
ALTER TABLE biz_exhibition 
ADD COLUMN visit_notice TEXT COMMENT '参观须知' AFTER curator_note;

-- 添加展览主题
ALTER TABLE biz_exhibition 
ADD COLUMN theme VARCHAR(200) COMMENT '展览主题' AFTER name;

-- 添加展览亮点
ALTER TABLE biz_exhibition 
ADD COLUMN highlights TEXT COMMENT '展览亮点' AFTER visit_notice;

-- 添加浏览次数
ALTER TABLE biz_exhibition 
ADD COLUMN view_count INT DEFAULT 0 COMMENT '浏览次数' AFTER highlights;

-- ============================================
-- 3. 美术馆表 (biz_art_museum) - 添加详细开放时间和联系方式
-- ============================================

-- 添加工作日开放时间
ALTER TABLE biz_art_museum 
ADD COLUMN weekday_open_time VARCHAR(50) COMMENT '工作日开放时间（如：09:00-17:00）' AFTER open_time;

-- 添加周末开放时间
ALTER TABLE biz_art_museum 
ADD COLUMN weekend_open_time VARCHAR(50) COMMENT '周末开放时间（如：09:00-18:00）' AFTER weekday_open_time;

-- 添加休息日
ALTER TABLE biz_art_museum 
ADD COLUMN closed_days VARCHAR(50) COMMENT '休息日（如：周一）' AFTER weekend_open_time;

-- 添加节假日开放时间
ALTER TABLE biz_art_museum 
ADD COLUMN holiday_open_time VARCHAR(50) COMMENT '节假日开放时间' AFTER closed_days;

-- 添加设施列表
ALTER TABLE biz_art_museum 
ADD COLUMN facilities TEXT COMMENT '设施列表（JSON格式）' AFTER holiday_open_time;

-- 添加交通指南
ALTER TABLE biz_art_museum 
ADD COLUMN transportation TEXT COMMENT '交通指南' AFTER facilities;

-- 添加停车信息
ALTER TABLE biz_art_museum 
ADD COLUMN parking_info VARCHAR(500) COMMENT '停车信息' AFTER transportation;

-- 添加邮箱
ALTER TABLE biz_art_museum 
ADD COLUMN email VARCHAR(100) COMMENT '邮箱' AFTER phone;

-- 添加官网
ALTER TABLE biz_art_museum 
ADD COLUMN website VARCHAR(200) COMMENT '官网' AFTER email;

-- 添加图片列表
ALTER TABLE biz_art_museum 
ADD COLUMN images TEXT COMMENT '图片列表（JSON格式）' AFTER cover_image;

-- ============================================
-- 4. 艺术品表 (biz_artwork) - 添加详细信息
-- ============================================

-- 添加创作年份
ALTER TABLE biz_artwork 
ADD COLUMN creation_year INT COMMENT '创作年份' AFTER era;

-- 添加艺术流派
ALTER TABLE biz_artwork 
ADD COLUMN art_style VARCHAR(100) COMMENT '艺术流派' AFTER creation_year;

-- 添加收藏编号
ALTER TABLE biz_artwork 
ADD COLUMN collection_no VARCHAR(100) COMMENT '收藏编号' AFTER art_style;

-- 添加实物状态
ALTER TABLE biz_artwork 
ADD COLUMN physical_status INT DEFAULT 0 COMMENT '实物状态: 0-在库, 1-展出中, 2-借出, 3-维护中' AFTER status;

-- 添加当前位置
ALTER TABLE biz_artwork 
ADD COLUMN current_location VARCHAR(200) COMMENT '当前位置（展厅/库房）' AFTER physical_status;

-- ============================================
-- 5. 创建时段配置表（可选，用于更精细的时段管理）
-- ============================================

CREATE TABLE IF NOT EXISTS biz_time_slot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    exhibition_id BIGINT NOT NULL COMMENT '展览ID',
    time_slot VARCHAR(20) NOT NULL COMMENT '时段（如：10:00-12:00）',
    max_capacity INT NOT NULL COMMENT '最大容量',
    current_count INT DEFAULT 0 COMMENT '当前预约数',
    status INT DEFAULT 1 COMMENT '状态: 0-关闭, 1-开放',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_exhibition_id (exhibition_id),
    INDEX idx_time_slot (time_slot)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='展览时段配置表';

-- ============================================
-- 6. 更新示例数据（可选）
-- ============================================

-- 更新展览表示例数据
UPDATE biz_exhibition 
SET 
    daily_open_time = '09:00-17:00',
    closed_days = '周一',
    visit_notice = '1. 请提前预约\n2. 参观时请保持安静\n3. 禁止拍照\n4. 请勿触摸展品'
WHERE id > 0;

-- 更新美术馆表示例数据
UPDATE biz_art_museum 
SET 
    weekday_open_time = '09:00-17:00',
    weekend_open_time = '09:00-18:00',
    closed_days = '周一',
    facilities = '["停车场", "咖啡厅", "纪念品店", "无障碍通道", "母婴室"]',
    transportation = '地铁：1号线XX站A出口\n公交：XX路、XX路\n自驾：导航搜索"XX美术馆"'
WHERE id > 0;

-- ============================================
-- 7. 创建索引优化查询性能
-- ============================================

-- 预约表索引
CREATE INDEX idx_reservation_exhibition_date ON biz_reservation(exhibition_id, visit_date);
CREATE INDEX idx_reservation_user ON biz_reservation(user_id);
CREATE INDEX idx_reservation_status ON biz_reservation(status);

-- 展览表索引
CREATE INDEX idx_exhibition_museum ON biz_exhibition(museum_id);
CREATE INDEX idx_exhibition_status ON biz_exhibition(status);
CREATE INDEX idx_exhibition_date ON biz_exhibition(start_date, end_date);

-- 艺术品表索引
CREATE INDEX idx_artwork_museum ON biz_artwork(museum_id);
CREATE INDEX idx_artwork_category ON biz_artwork(category_id);
CREATE INDEX idx_artwork_status ON biz_artwork(status);

-- ============================================
-- 执行说明
-- ============================================

-- 1. 备份数据库
-- mysqldump -u root -p art_museum > backup_before_update.sql

-- 2. 执行此脚本
-- mysql -u root -p art_museum < urgent_schema_updates.sql

-- 3. 验证更新
-- SHOW COLUMNS FROM biz_reservation;
-- SHOW COLUMNS FROM biz_exhibition;
-- SHOW COLUMNS FROM biz_art_museum;
-- SHOW COLUMNS FROM biz_artwork;

-- 4. 如果有问题，恢复备份
-- mysql -u root -p art_museum < backup_before_update.sql
