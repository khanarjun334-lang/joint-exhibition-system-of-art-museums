# 数据库脚本说明

本目录包含美术馆联合展览系统的数据库脚本文件。

---

## 📁 文件说明

### 核心文件

| 文件名 | 说明 | 执行顺序 |
|--------|------|----------|
| `01_schema.sql` | **数据库建表脚本** - 包含所有表结构、索引、约束和数据修复 | 1️⃣ 首先执行 |
| `02_test_data.sql` | **测试数据脚本** - 包含完整的测试数据，用于开发和演示 | 2️⃣ 然后执行 |

### 文件内容详解

#### 01_schema.sql（建表脚本）
包含以下内容：
- **数据库创建** - 创建 art_museum 数据库
- **系统基础表**（10张）- 用户、美术馆、艺术品、展览、预约等核心业务表
- **CMS模块表**（4张）- 页面模板、艺术品内容、新闻、轮播图
- **系统管理表**（6张）- 操作日志、通知、文件、配置等
- **性能优化索引** - 为仪表盘统计查询优化的索引
- **数据迁移脚本** - 用户美术馆关联数据的自动迁移

**总计：29张表**

#### 02_test_data.sql（测试数据）
包含以下测试数据：
- 3个测试用户（admin、work001、user001）
- 3个美术馆（中央美术馆、现代艺术馆、国际艺术中心）
- 10位艺术家
- 30件艺术品
- 6个展览
- 若干预约记录
- CMS内容（新闻、轮播图等）

---

## 🚀 快速开始

### 方式一：命令行执行（推荐）

```bash
# 1. 创建数据库并导入表结构
mysql -u root -p < 01_schema.sql

# 2. 导入测试数据
mysql -u root -p art_museum < 02_test_data.sql
```

### 方式二：MySQL客户端执行

```bash
# 1. 登录MySQL
mysql -u root -p

# 2. 执行建表脚本
source /path/to/01_schema.sql;

# 3. 执行测试数据脚本
source /path/to/02_test_data.sql;
```

### 方式三：图形化工具执行

使用 Navicat、MySQL Workbench 等工具：
1. 连接到MySQL服务器
2. 打开并执行 `01_schema.sql`
3. 打开并执行 `02_test_data.sql`

---

## 📊 数据库结构

### 系统基础表（10张）

| 表名 | 说明 | 主要字段 |
|------|------|---------|
| `sys_user` | 用户表 | id, username, password, role, museum_id |
| `sys_user_museum` | 用户美术馆关联表 | user_id, museum_id |
| `biz_art_museum` | 美术馆表 | id, name, address, open_time |
| `biz_category` | 分类表 | id, parent_id, name |
| `biz_artist` | 艺术家表 | id, name, nationality, art_style |
| `biz_artwork` | 艺术品表 | id, museum_id, name, author |
| `biz_museum_hall` | 展厅表 | id, museum_id, name, capacity |
| `biz_exhibition` | 展览表 | id, museum_id, name, start_date, end_date |
| `biz_exhibition_artwork` | 展览艺术品关联表 | exhibition_id, artwork_id |
| `biz_reservation` | 预约表 | id, user_id, exhibition_id, visit_date |

### 联合展览表（5张）

| 表名 | 说明 |
|------|------|
| `biz_joint_exhibition` | 联合展览表 |
| `biz_joint_exhibition_member` | 联合展览成员表 |
| `biz_joint_exhibition_artwork` | 联合展览艺术品表 |
| `biz_joint_exhibition_settlement` | 联合展览结算表 |
| `biz_artwork_loan` | 艺术品借出记录表 |

### 预约相关表（2张）

| 表名 | 说明 |
|------|------|
| `biz_reservation_time_slot` | 预约时段表 |
| `biz_reservation_waitlist` | 候补预约表 |

### CMS模块表（4张）

| 表名 | 说明 |
|------|------|
| `cms_page_template` | 页面模板表 |
| `cms_artwork_content` | 艺术品内容表 |
| `cms_news` | 新闻公告表 |
| `cms_banner` | 轮播图表 |

### 系统管理表（6张）

| 表名 | 说明 |
|------|------|
| `sys_operation_log` | 操作日志表 |
| `sys_notification` | 通知消息表 |
| `sys_file` | 文件表 |
| `sys_config` | 系统配置表 |

---

## 🔧 数据库配置

### 环境要求

- MySQL 5.7+ 或 MySQL 8.0+
- 字符集：utf8mb4
- 排序规则：utf8mb4_unicode_ci

### 创建数据库用户（可选）

```sql
-- 创建专用数据库用户
CREATE USER 'artmuseum'@'localhost' IDENTIFIED BY 'your_password';

-- 授予权限
GRANT ALL PRIVILEGES ON art_museum.* TO 'artmuseum'@'localhost';

-- 刷新权限
FLUSH PRIVILEGES;
```

### 配置应用连接

修改 `art-museum-backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/art_museum?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

---

## 📝 测试数据说明

### 默认用户账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | admin123 | SUPER_ADMIN | 超级管理员 |
| work001 | 123456 | MUSEUM_ADMIN | 美术馆管理员（中央美术馆） |
| user001 | 123456 | USER | 普通用户 |

⚠️ **重要提示**：生产环境部署前请务必修改默认密码！

### 测试数据内容

- **3个美术馆**：中央美术馆、现代艺术馆、国际艺术中心
- **10位艺术家**：包括梵高、毕加索、莫奈等著名艺术家
- **30件艺术品**：涵盖油画、雕塑、书法等多种类型
- **6个展览**：包括印象派大师展、现代艺术展等
- **预约记录**：若干测试预约数据
- **CMS内容**：新闻、公告、轮播图等

---

## 🔄 数据库维护

### 备份数据库

```bash
# 备份整个数据库
mysqldump -u root -p art_museum > art_museum_backup_$(date +%Y%m%d).sql

# 仅备份表结构
mysqldump -u root -p --no-data art_museum > art_museum_schema.sql

# 仅备份数据
mysqldump -u root -p --no-create-info art_museum > art_museum_data.sql
```

### 恢复数据库

```bash
# 恢复数据库
mysql -u root -p art_museum < art_museum_backup_20260118.sql
```

### 重置数据库

```bash
# 删除数据库
mysql -u root -p -e "DROP DATABASE IF EXISTS art_museum;"

# 重新创建并导入
mysql -u root -p < 01_schema.sql
mysql -u root -p art_museum < 02_test_data.sql
```

---

## 🔍 性能优化

### 索引说明

`01_schema.sql` 已包含以下优化索引：

1. **基础索引**：主键、外键、状态字段
2. **查询优化索引**：
   - `idx_artwork_museum_category` - 艺术品按美术馆和分类查询
   - `idx_exhibition_museum_status` - 展览按美术馆和状态查询
   - `idx_exhibition_museum_dates` - 展览按美术馆和日期范围查询
   - `idx_reservation_exhibition_date` - 预约按展览和日期查询
   - `idx_reservation_status_update` - 预约按状态和更新时间查询

### 查询性能验证

```sql
-- 验证索引是否生效
EXPLAIN SELECT COUNT(*) FROM biz_artwork WHERE museum_id = 1;
EXPLAIN SELECT COUNT(*) FROM biz_exhibition WHERE museum_id = 1 AND CURDATE() BETWEEN start_date AND end_date;
EXPLAIN SELECT COUNT(*) FROM biz_reservation r INNER JOIN biz_exhibition e ON r.exhibition_id = e.id WHERE e.museum_id = 1;
```

### 性能监控

```sql
-- 查看慢查询
SHOW VARIABLES LIKE 'slow_query%';

-- 查看表大小
SELECT 
    table_name AS '表名',
    ROUND(((data_length + index_length) / 1024 / 1024), 2) AS '大小(MB)'
FROM information_schema.TABLES 
WHERE table_schema = 'art_museum'
ORDER BY (data_length + index_length) DESC;

-- 查看索引使用情况
SELECT * FROM sys.schema_unused_indexes WHERE object_schema = 'art_museum';
```

---

## ❓ 常见问题

### Q1: 执行脚本时报错 "Unknown database"
**A**: 确保先执行 `01_schema.sql` 创建数据库，再执行 `02_test_data.sql`。

### Q2: 字符集问题导致中文乱码
**A**: 确保MySQL配置使用 utf8mb4 字符集：
```sql
SHOW VARIABLES LIKE 'character%';
```

### Q3: 如何清空测试数据但保留表结构
**A**: 
```sql
-- 方式1：逐表删除数据
TRUNCATE TABLE biz_reservation;
TRUNCATE TABLE biz_exhibition_artwork;
-- ... 其他表

-- 方式2：重新执行建表脚本
DROP DATABASE IF EXISTS art_museum;
SOURCE 01_schema.sql;
```

### Q4: 如何修改管理员密码
**A**: 
```sql
-- 密码需要使用BCrypt加密
UPDATE sys_user 
SET password = '$2a$10$新的BCrypt加密密码' 
WHERE username = 'admin';
```

### Q5: 数据库连接失败
**A**: 检查以下配置：
- MySQL服务是否启动
- 用户名密码是否正确
- 数据库名称是否正确
- 端口号是否正确（默认3306）
- 防火墙是否允许连接

### Q6: 如何查看当前数据库版本
**A**: 
```sql
SELECT VERSION();
```

---

## 📚 相关文档

- [项目主文档](../README.md)
- [后端开发文档](../art-museum-backend/README.md)
- [前端开发文档](../art-museum-ui/README.md)
- [项目设计文档](../项目设计文档.md)

---

## 📞 技术支持

如遇到数据库相关问题，请：
1. 查看本文档的常见问题部分
2. 检查MySQL错误日志
3. 提交Issue到项目仓库

---

<div align="center">

**[⬆ 回到顶部](#数据库脚本说明)**

</div>
