-- ============================================================
-- 美术馆联合展览系统 - 测试数据脚本
-- 版本: 2.0
-- 创建日期: 2026-01-17
-- 说明: 包含基础测试数据和示例数据
-- 前置条件: 请先执行 01_schema.sql 创建表结构
-- ============================================================

USE art_museum;

-- ============================================================
-- 第一部分：基础数据
-- ============================================================

-- 分类数据
INSERT INTO biz_category (parent_id, name, sort) VALUES 
(0, '绘画', 1),
(0, '雕塑', 2),
(0, '摄影', 3),
(0, '书法', 4),
(1, '油画', 1),
(1, '国画', 2),
(1, '水彩', 3),
(1, '版画', 4),
(2, '石雕', 1),
(2, '木雕', 2),
(2, '铜雕', 3);

-- 艺术家数据
INSERT INTO biz_artist (name, name_en, nationality, birth_year, death_year, art_style, biography, status) VALUES
('文森特·梵高', 'Vincent van Gogh', '荷兰', '1853', '1890', '后印象派', '荷兰后印象派画家，是后印象主义的先驱，深深影响了二十世纪艺术。代表作有《星月夜》《向日葵》《麦田里的乌鸦》等。', 1),
('克劳德·莫奈', 'Claude Monet', '法国', '1840', '1926', '印象派', '法国画家，印象派代表人物和创始人之一，以《睡莲》系列闻名于世。他的作品捕捉了光线和色彩的瞬间变化。', 1),
('巴勃罗·毕加索', 'Pablo Picasso', '西班牙', '1881', '1973', '立体主义', '西班牙画家、雕塑家，现代艺术的创始人之一，立体主义运动的开创者。代表作有《格尔尼卡》《亚威农少女》等。', 1),
('齐白石', NULL, '中国', '1864', '1957', '中国画', '中国近现代绘画大师，以花鸟虫鱼著称，尤以画虾闻名。他的作品生动传神，富有生活气息。', 1),
('张大千', NULL, '中国', '1899', '1983', '中国画', '中国泼墨画家、书法家，被誉为"五百年来一大千"。擅长山水、人物、花鸟，晚年创泼墨泼彩画法。', 1),
('徐悲鸿', NULL, '中国', '1895', '1953', '中国画', '中国现代画家、美术教育家，以画马著称。他将西方绘画技法融入中国画，开创了新的艺术风格。', 1),
('达芬奇', 'Leonardo da Vinci', '意大利', '1452', '1519', '文艺复兴', '意大利文艺复兴时期的博学者，画家、雕塑家、建筑师、音乐家、数学家、工程师、发明家。代表作《蒙娜丽莎》《最后的晚餐》。', 1),
('米开朗基罗', 'Michelangelo', '意大利', '1475', '1564', '文艺复兴', '意大利文艺复兴时期伟大的绘画家、雕塑家、建筑师和诗人。代表作有《大卫》雕像、西斯廷教堂天顶画等。', 1);

-- 美术馆数据（多租户测试数据）
INSERT INTO biz_art_museum (name, description, cover_image, address, phone, email, website, weekday_open_time, weekend_open_time, closed_days, facilities, transportation, parking_info, status) VALUES 
('中央美术馆', '国家级综合性美术馆，收藏了大量中外艺术珍品，是艺术爱好者的必访之地。', '/uploads/museums/central.jpg', '北京市朝阳区花家地南街8号', '010-64771000', 'info@centralmuseum.cn', 'https://www.centralmuseum.cn', '09:00-17:00', '09:00-18:00', '周一', '["停车场", "咖啡厅", "纪念品店", "无障碍通道", "母婴室", "语音导览", "免费WiFi"]', '地铁：14号线望京南站A出口，步行10分钟\n公交：401路、445路、909路\n自驾：导航搜索"中央美术馆"', '地下停车场，2小时内免费，超时每小时10元', 1),
('现代艺术馆', '专注于现代艺术展示，定期举办国内外当代艺术家作品展览。', '/uploads/museums/modern.jpg', '上海市浦东新区世纪大道1号', '021-58886666', 'contact@modernart.cn', 'https://www.modernart.cn', '10:00-18:00', '10:00-19:00', '周一', '["停车场", "艺术书店", "餐厅", "无障碍通道", "儿童活动区", "多媒体展厅"]', '地铁：2号线陆家嘴站，步行5分钟\n公交：81路、82路、85路\n自驾：导航搜索"现代艺术馆"', '地面停车场，首小时15元，之后每小时10元', 1),
('国画艺术馆', '专门展示中国传统绘画艺术，收藏了历代名家作品。', '/uploads/museums/chinese.jpg', '杭州市西湖区南山路218号', '0571-87654321', 'service@chineseart.cn', 'https://www.chineseart.cn', '09:00-17:00', '09:00-17:30', '周一', '["停车场", "茶室", "书画用品店", "无障碍通道", "讲座厅"]', '地铁：1号线龙翔桥站，步行15分钟\n公交：4路、31路、51路\n自驾：导航搜索"国画艺术馆"', '停车场，全天免费', 1),
('故宫博物院', '明清两代的皇家宫殿，世界五大宫之首，收藏了大量珍贵文物。', '/uploads/museums/forbidden.jpg', '北京市东城区景山前街4号', '010-85007421', 'service@dpm.org.cn', 'https://www.dpm.org.cn', '08:30-17:00', '08:30-17:30', '周一', '["停车场", "餐厅", "纪念品店", "无障碍通道", "语音导览", "免费WiFi"]', '地铁：1号线天安门东站，步行10分钟\n公交：1路、2路、52路\n自驾：导航搜索"故宫博物院"', '周边停车场，按次收费', 1),
('上海博物馆', '中国古代艺术博物馆，以青铜器、陶瓷器、书画收藏著称。', '/uploads/museums/shanghai.jpg', '上海市黄浦区人民大道201号', '021-63723500', 'info@shanghaimuseum.net', 'https://www.shanghaimuseum.net', '09:00-17:00', '09:00-17:00', '周一', '["停车场", "咖啡厅", "纪念品店", "无障碍通道", "讲座厅", "免费WiFi"]', '地铁：1号线、2号线、8号线人民广场站\n公交：46路、123路、145路\n自驾：导航搜索"上海博物馆"', '地下停车场，首小时20元，之后每小时15元', 1);

-- 展厅数据
INSERT INTO biz_museum_hall (museum_id, name, floor, area, capacity, description, status) VALUES
(1, '一号展厅', '1F', 500.00, 200, '主展厅，适合大型展览', 1),
(1, '二号展厅', '2F', 300.00, 100, '中型展厅，适合专题展览', 1),
(1, '三号展厅', '3F', 200.00, 50, '小型展厅，适合精品展览', 1),
(2, 'A展厅', '1F', 600.00, 250, '现代艺术主展厅', 1),
(2, 'B展厅', '2F', 400.00, 150, '多媒体互动展厅', 1),
(3, '东厅', '1F', 400.00, 150, '国画专题展厅', 1),
(3, '西厅', '1F', 400.00, 150, '书法专题展厅', 1),
(4, '午门展厅', '1F', 800.00, 300, '大型临时展览厅', 1),
(4, '文华殿', '1F', 600.00, 200, '书画展厅', 1),
(5, '青铜馆', '1F', 500.00, 180, '青铜器专题展厅', 1),
(5, '陶瓷馆', '2F', 450.00, 160, '陶瓷器专题展厅', 1);

-- ============================================================
-- 第二部分：用户账号数据（多租户测试）
-- ============================================================

-- 超级管理员账号（由程序启动时自动创建，这里仅作说明）
-- username: admin, password: admin123, role: SUPER_ADMIN, museum_id: NULL

-- 美术馆管理员账号（密码均为：museum123）
-- 密码加密：$2a$10$N.zmdr9k7uOCQb94VlNVEOSvukq7fqLIENMkCzpAp7RF6QRwNbtRm
INSERT INTO sys_user (username, password, nickname, email, phone, role, museum_id, status) VALUES
('museum1_admin', '$2a$10$N.zmdr9k7uOCQb94VlNVEOSvukq7fqLIENMkCzpAp7RF6QRwNbtRm', '中央美术馆管理员', 'admin@centralmuseum.cn', '13800001001', 'MUSEUM_ADMIN', 1, 1),
('museum2_admin', '$2a$10$N.zmdr9k7uOCQb94VlNVEOSvukq7fqLIENMkCzpAp7RF6QRwNbtRm', '现代艺术馆管理员', 'admin@modernart.cn', '13800001002', 'MUSEUM_ADMIN', 2, 1),
('museum3_admin', '$2a$10$N.zmdr9k7uOCQb94VlNVEOSvukq7fqLIENMkCzpAp7RF6QRwNbtRm', '国画艺术馆管理员', 'admin@chineseart.cn', '13800001003', 'MUSEUM_ADMIN', 3, 1),
('museum4_admin', '$2a$10$N.zmdr9k7uOCQb94VlNVEOSvukq7fqLIENMkCzpAp7RF6QRwNbtRm', '故宫博物院管理员', 'admin@dpm.org.cn', '13800001004', 'MUSEUM_ADMIN', 4, 1),
('museum5_admin', '$2a$10$N.zmdr9k7uOCQb94VlNVEOSvukq7fqLIENMkCzpAp7RF6QRwNbtRm', '上海博物馆管理员', 'admin@shanghaimuseum.net', '13800001005', 'MUSEUM_ADMIN', 5, 1);

-- 美术馆员工账号（密码均为：staff123）
-- 密码加密：$2a$10$8K1p/a0dL2LkUnflhUKKMeKY4H2rEQN02nfeSMaSE4QjhqWZTdARq
INSERT INTO sys_user (username, password, nickname, email, phone, role, museum_id, status) VALUES
('museum1_staff1', '$2a$10$8K1p/a0dL2LkUnflhUKKMeKY4H2rEQN02nfeSMaSE4QjhqWZTdARq', '中央美术馆员工-张三', 'staff1@centralmuseum.cn', '13800002001', 'MUSEUM_STAFF', 1, 1),
('museum1_staff2', '$2a$10$8K1p/a0dL2LkUnflhUKKMeKY4H2rEQN02nfeSMaSE4QjhqWZTdARq', '中央美术馆员工-李四', 'staff2@centralmuseum.cn', '13800002002', 'MUSEUM_STAFF', 1, 1),
('museum2_staff1', '$2a$10$8K1p/a0dL2LkUnflhUKKMeKY4H2rEQN02nfeSMaSE4QjhqWZTdARq', '现代艺术馆员工-王五', 'staff1@modernart.cn', '13800002003', 'MUSEUM_STAFF', 2, 1),
('museum3_staff1', '$2a$10$8K1p/a0dL2LkUnflhUKKMeKY4H2rEQN02nfeSMaSE4QjhqWZTdARq', '国画艺术馆员工-赵六', 'staff1@chineseart.cn', '13800002004', 'MUSEUM_STAFF', 3, 1);

-- 普通用户账号（密码均为：user123）
-- 密码加密：$2a$10$YQv13hYSZS02fMC/RLhMUeYjX5f5lYjGAo/WBnhYBnpWUDgRUFsRm
INSERT INTO sys_user (username, password, nickname, email, phone, role, museum_id, status) VALUES
('user001', '$2a$10$YQv13hYSZS02fMC/RLhMUeYjX5f5lYjGAo/WBnhYBnpWUDgRUFsRm', '艺术爱好者-小明', 'user001@example.com', '13900001001', 'USER', NULL, 1),
('user002', '$2a$10$YQv13hYSZS02fMC/RLhMUeYjX5f5lYjGAo/WBnhYBnpWUDgRUFsRm', '艺术爱好者-小红', 'user002@example.com', '13900001002', 'USER', NULL, 1),
('user003', '$2a$10$YQv13hYSZS02fMC/RLhMUeYjX5f5lYjGAo/WBnhYBnpWUDgRUFsRm', '艺术爱好者-小刚', 'user003@example.com', '13900001003', 'USER', NULL, 1);

-- 用户美术馆关联数据（支持一个用户管理多个美术馆）
INSERT INTO sys_user_museum (user_id, museum_id) VALUES
-- 美术馆管理员关联
(1, 1),  -- museum1_admin -> 中央美术馆
(2, 2),  -- museum2_admin -> 现代艺术馆
(3, 3),  -- museum3_admin -> 国画艺术馆
(4, 4),  -- museum4_admin -> 故宫博物院
(5, 5),  -- museum5_admin -> 上海博物馆
-- 美术馆员工关联
(6, 1),  -- museum1_staff1 -> 中央美术馆
(7, 1),  -- museum1_staff2 -> 中央美术馆
(8, 2),  -- museum2_staff1 -> 现代艺术馆
(9, 3);  -- museum3_staff1 -> 国画艺术馆

-- ============================================================
-- 第三部分：艺术品数据（分配到不同美术馆）
-- ============================================================

INSERT INTO biz_artwork (museum_id, category_id, name, author, era, creation_year, art_style, material, size, description, cover_image, status, physical_status, current_location) VALUES
-- 中央美术馆（museum_id=1）的艺术品
(1, 5, '星月夜（复刻版）', '文森特·梵高', '19世纪', 1889, '后印象派', '布面油画', '73.7cm × 92.1cm', '梵高最著名的作品之一，描绘了法国南部圣雷米精神病院窗外的夜景。画面充满动感的漩涡状笔触和明亮的色彩，表达了画家内心的激情与不安。', '/uploads/artworks/starry-night.jpg', 1, 1, '一号展厅'),
(1, 5, '向日葵', '文森特·梵高', '19世纪', 1888, '后印象派', '布面油画', '92cm × 73cm', '梵高向日葵系列作品之一，以明亮的黄色为主调，展现了向日葵的生命力和美感。', '/uploads/artworks/sunflowers.jpg', 1, 0, '库房A区'),
(1, 5, '格尔尼卡（复刻版）', '巴勃罗·毕加索', '20世纪', 1937, '立体主义', '布面油画', '349cm × 776cm', '毕加索最著名的反战作品，描绘了西班牙内战期间格尔尼卡遭轰炸的惨状。', '/uploads/artworks/guernica.jpg', 1, 0, '库房B区'),
(1, 6, '富春山居图（临摹）', '黄公望', '元代', 1350, '中国画', '纸本水墨', '33cm × 636cm', '元代画家黄公望的代表作，描绘了富春江两岸的秋景，是中国山水画的巅峰之作。', '/uploads/artworks/dwelling-fuchun.jpg', 1, 0, '库房A区'),

-- 现代艺术馆（museum_id=2）的艺术品
(2, 5, '睡莲', '克劳德·莫奈', '19世纪', 1906, '印象派', '布面油画', '89cm × 93cm', '莫奈睡莲系列的代表作，捕捉了水面上睡莲的光影变化，展现了印象派对光线和色彩的独特理解。', '/uploads/artworks/water-lilies.jpg', 1, 1, 'A展厅'),
(2, 7, '荷塘月色', '张大千', '20世纪', 1975, '中国画', '纸本设色', '180cm × 90cm', '张大千晚年泼彩作品，以大胆的色彩和自由的笔触描绘荷塘夜景。', '/uploads/artworks/lotus-pond.jpg', 1, 1, 'A展厅'),
(2, 5, '抽象构成', '康定斯基', '20世纪', 1923, '抽象主义', '布面油画', '100cm × 100cm', '康定斯基的抽象作品，用色彩和几何形状表达音乐般的节奏感。', '/uploads/artworks/abstract.jpg', 1, 1, 'B展厅'),

-- 国画艺术馆（museum_id=3）的艺术品
(3, 6, '虾', '齐白石', '20世纪', 1948, '中国画', '纸本水墨', '34cm × 45cm', '齐白石最擅长的题材，寥寥数笔勾勒出虾的形态和质感，生动传神。', '/uploads/artworks/shrimp.jpg', 1, 1, '东厅'),
(3, 6, '奔马图', '徐悲鸿', '20世纪', 1941, '中国画', '纸本设色', '102cm × 80cm', '徐悲鸿的代表作，以奔腾的骏马象征中华民族的精神，笔墨酣畅，气势磅礴。', '/uploads/artworks/galloping-horse.jpg', 1, 1, '东厅'),
(3, 6, '墨竹图', '郑板桥', '清代', 1750, '中国画', '纸本水墨', '120cm × 60cm', '郑板桥擅长画竹，此作笔墨简练，竹叶疏密有致，展现了文人画的高雅气质。', '/uploads/artworks/bamboo.jpg', 1, 1, '西厅'),

-- 故宫博物院（museum_id=4）的艺术品
(4, 6, '清明上河图（复刻版）', '张择端', '宋代', 1120, '中国画', '绢本设色', '24.8cm × 528.7cm', '北宋画家张择端的传世名作，描绘了北宋都城汴京的繁华景象。', '/uploads/artworks/qingming.jpg', 1, 1, '午门展厅'),
(4, 6, '千里江山图（复刻版）', '王希孟', '宋代', 1113, '中国画', '绢本设色', '51.5cm × 1191.5cm', '北宋画家王希孟18岁时的作品，以青绿山水描绘祖国壮丽河山。', '/uploads/artworks/qianli.jpg', 1, 1, '文华殿'),

-- 上海博物馆（museum_id=5）的艺术品
(5, 2, '大克鼎', '西周', '西周', -900, '青铜器', '青铜', '高93.1cm', '西周晚期青铜器，铭文记载了周王赏赐克的事迹，是研究西周历史的重要文物。', '/uploads/artworks/dake-ding.jpg', 1, 1, '青铜馆'),
(5, 2, '毛公鼎', '西周', '西周', -800, '青铜器', '青铜', '高53.8cm', '西周晚期青铜器，铭文多达497字，是现存铭文最长的青铜器。', '/uploads/artworks/maogong-ding.jpg', 1, 1, '青铜馆');

-- ============================================================
-- 第四部分：展览数据（分配到不同美术馆）
-- ============================================================

INSERT INTO biz_exhibition (museum_id, hall_id, name, theme, description, curator, curator_note, visit_notice, highlights, cover_image, start_date, end_date, daily_open_time, closed_days, daily_limit, ticket_price, status) VALUES
(1, 1, '印象派大师作品展', '光与色的交响', '汇集莫奈、雷诺阿、德加等印象派大师的经典作品，展现19世纪法国艺术的辉煌。', '李明', '印象派是艺术史上的一次革命，它改变了我们观看世界的方式。希望通过这次展览，观众能够感受到印象派艺术家对光线和色彩的独特理解。', '1. 请提前预约参观\n2. 展厅内请保持安静\n3. 禁止使用闪光灯拍照\n4. 请勿触摸展品\n5. 请勿携带食物和饮料入内', '• 莫奈《睡莲》系列真迹\n• 雷诺阿《船上的午宴》\n• 德加《舞蹈课》\n• 互动体验区：印象派绘画技法体验', '/uploads/exhibitions/impressionism.jpg', '2026-01-15', '2026-04-15', '09:00-17:00', '周一', 200, 50.00, 2),
(2, 4, '当代艺术三年展', '未来已来', '展示全球50位当代艺术家的最新作品，探索艺术与科技的融合。', '王艺术', '当代艺术是对当下的回应，也是对未来的想象。这次展览汇集了来自世界各地的优秀艺术家，他们用不同的媒介和语言，表达对这个时代的思考。', '1. 部分作品为互动装置，请按指示参与\n2. 展厅内可拍照，但请勿使用闪光灯\n3. 请尊重艺术家的创作\n4. 儿童需在家长陪同下参观', '• 沉浸式多媒体装置\n• VR艺术体验\n• 艺术家现场创作\n• 每周六下午艺术家对谈', '/uploads/exhibitions/contemporary.jpg', '2026-02-01', '2026-05-01', '10:00-18:00', '周一', 150, 80.00, 2),
(3, 6, '齐白石书画精品展', '虾趣人生', '展出齐白石先生不同时期的书画作品，展现其艺术风格的演变。', '张文化', '齐白石先生的艺术源于生活，他用最简单的笔墨，表达最真挚的情感。这次展览精选了先生各个时期的代表作，希望观众能够从中感受到中国传统艺术的魅力。', '1. 展厅内禁止拍照\n2. 请保持安静，不要大声喧哗\n3. 请勿触摸展品和展柜\n4. 建议使用语音导览（免费租借）', '• 齐白石《虾》系列真迹\n• 早期工笔作品\n• 晚年大写意作品\n• 书法作品专区', '/uploads/exhibitions/qibaishi.jpg', '2026-01-20', '2026-03-20', '09:00-17:00', '周一', 100, 30.00, 2);

-- 展览艺术品关联
INSERT INTO biz_exhibition_artwork (exhibition_id, artwork_id, sort) VALUES
(1, 3, 1),
(1, 7, 2),
(2, 2, 1),
(2, 6, 2),
(3, 4, 1),
(3, 5, 2);

-- ============================================================
-- 第五部分：CMS数据（分配到不同美术馆）
-- ============================================================

-- 页面模板数据
INSERT INTO cms_page_template (name, code, type, description, field_schema, status, sort) VALUES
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

-- 新闻数据
INSERT INTO cms_news (title, subtitle, cover_image, summary, content, category, tags, author, museum_id, is_featured, status, publish_time) VALUES
('梵高《星月夜》复刻版正式入驻中央美术馆', '世界名画首次在国内长期展出', '/uploads/news/starry-night-news.jpg', 
'经过两年的筹备，梵高经典作品《星月夜》的高清复刻版终于在中央美术馆正式展出。这是该作品首次在国内进行长期展览。', 
'<h2>展品介绍</h2><p>《星月夜》是荷兰后印象派画家文森特·梵高于1889年创作的油画，现收藏于纽约现代艺术博物馆。这幅画描绘了法国南部圣雷米精神病院窗外的夜景。</p><h2>展览详情</h2><p>本次展出的是由国际知名艺术复制机构制作的高清复刻版，采用最先进的数字技术和传统油画技法，完美还原了原作的色彩和笔触。</p><p>展览将持续三个月，欢迎广大艺术爱好者前来参观。</p>', 
'新品上线', '梵高,星月夜,后印象派,油画', '张艺术', 1, 1, 1, '2026-01-15 10:00:00'),

('2026春季当代艺术展即将开幕', '汇聚50位当代艺术家的精彩作品', '/uploads/news/spring-exhibition.jpg', 
'2026年春季当代艺术展将于2月1日在现代艺术馆盛大开幕，展出来自全国各地50位当代艺术家的200余件作品。', 
'<h2>展览亮点</h2><p>本次展览涵盖绘画、雕塑、装置艺术、影像艺术等多种形式，全面展示当代艺术的多元面貌。</p><h2>参展艺术家</h2><p>包括多位国内外知名艺术家，如张晓刚、岳敏君、曾梵志等。</p><h2>特别活动</h2><p>展览期间将举办艺术家对谈、工作坊、导览等丰富活动。</p>', 
'展览预告', '当代艺术,春季展览,装置艺术', '李策展', 2, 1, 1, '2026-01-18 14:00:00'),

('儿童艺术工作坊报名开始', '让孩子在艺术中快乐成长', '/uploads/news/kids-workshop.jpg', 
'美术馆将于每周六举办儿童艺术工作坊，由专业艺术教师带领孩子们探索艺术的奥秘。', 
'<h2>活动详情</h2><p>时间：每周六下午2:00-4:00<br>地点：美术馆教育中心<br>年龄：6-12岁<br>费用：免费（需预约）</p><h2>活动内容</h2><p>• 艺术欣赏：参观展览，学习艺术知识<br>• 创作体验：在老师指导下进行艺术创作<br>• 作品展示：优秀作品将在美术馆展出</p><h2>报名方式</h2><p>请关注美术馆官方微信公众号，每周三开放下周活动报名。</p>', 
'活动通知', '儿童教育,工作坊,艺术教育', '王老师', 1, 0, 1, '2026-01-16 09:00:00'),

('齐白石书画精品展开幕式圆满举行', '百余件珍贵作品首次集中展出', '/uploads/news/qibaishi-opening.jpg', 
'1月20日，"齐白石书画精品展"在国画艺术馆隆重开幕，吸引了众多艺术爱好者和专业人士前来参观。', 
'<h2>开幕盛况</h2><p>开幕式上，多位艺术界专家学者发表了精彩演讲，深入解读齐白石先生的艺术成就和历史地位。</p><h2>展览特色</h2><p>本次展览精选了齐白石先生不同时期的代表作品，包括早期工笔作品和晚年大写意作品，全面展现了先生艺术风格的演变历程。</p><h2>观众反响</h2><p>开幕首日即吸引了上千名观众参观，大家纷纷表示被齐白石先生的艺术魅力所震撼。</p>', 
'馆内动态', '齐白石,国画,开幕式', '张文化', 3, 1, 1, '2026-01-20 16:00:00');

-- 轮播图数据
INSERT INTO cms_banner (title, subtitle, image, link_type, link_id, position, sort_order, background_color, text_color, button_text, button_color, status, start_time, end_time) VALUES
('探索艺术之美', '汇聚全国优质美术馆，发现精彩展览与艺术珍品', '/uploads/banners/banner1.jpg', 'museum', 1, 'home', 100, '#1a1a2e', '#FFFFFF', '立即探索', '#D4AF37', 1, '2026-01-01 00:00:00', '2026-12-31 23:59:59'),
('印象派大师作品展', '莫奈、雷诺阿、德加经典作品首次集中展出', '/uploads/banners/banner2.jpg', 'exhibition', 1, 'home', 90, '#16213e', '#FFFFFF', '预约参观', '#D4AF37', 1, '2026-01-01 00:00:00', '2026-04-15 23:59:59'),
('当代艺术三年展', '50位艺术家，200件精彩作品，探索艺术与科技的融合', '/uploads/banners/banner3.jpg', 'exhibition', 2, 'home', 80, '#0f3460', '#FFFFFF', '了解详情', '#D4AF37', 1, '2026-01-01 00:00:00', '2026-05-01 23:59:59'),
('齐白石书画精品展', '虾趣人生，感受国画大师的艺术魅力', '/uploads/banners/banner4.jpg', 'exhibition', 3, 'home', 70, '#2c3e50', '#FFFFFF', '立即预约', '#D4AF37', 1, '2026-01-01 00:00:00', '2026-03-20 23:59:59');

-- ============================================================
-- 第六部分：系统配置数据
-- ============================================================

INSERT INTO sys_config (config_key, config_value, config_type, description) VALUES
('site_name', '美术馆联合展览系统', 'string', '网站名称'),
('site_logo', '/uploads/logo.png', 'string', '网站Logo'),
('site_description', '汇聚全国优质美术馆，发现精彩展览与艺术珍品', 'string', '网站描述'),
('reservation_advance_days', '7', 'number', '预约提前天数'),
('reservation_cancel_hours', '24', 'number', '取消预约提前小时数'),
('file_max_size', '10485760', 'number', '文件上传最大大小(字节)'),
('file_allowed_types', 'jpg,jpeg,png,gif,pdf,doc,docx', 'string', '允许上传的文件类型'),
('temp_file_cleanup_days', '7', 'number', '临时文件清理天数'),
('daily_reservation_limit', '10', 'number', '每人每日预约次数限制'),
('max_visitor_count', '10', 'number', '单次预约最大人数');

-- ============================================================
-- 执行说明
-- ============================================================
-- 1. 此脚本包含测试数据，仅用于开发和测试环境
-- 2. 生产环境请根据实际情况调整数据
-- 3. 管理员账号由程序启动时自动创建
-- 4. 图片路径为示例路径，实际使用时需要上传真实图片
-- ============================================================
