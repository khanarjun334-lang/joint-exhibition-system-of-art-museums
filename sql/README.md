# 美术馆联合展览系统 - 数据库脚本说明

## 📁 文件说明

### 1. `01_schema.sql` - 建表脚本
完整的数据库表结构定义，包含：
- **系统基础表**：用户、美术馆、分类、艺术家、艺术品、展厅、展览等
- **CMS模块表**：页面模板、艺术品内容、新闻、轮播图等
- **系统管理表**：操作日志、通知消息、文件、系统配置等
- **扩展功能表**：预约、时段、候补、借出记录、联展等

### 2. `02_test_data.sql` - 测试数据脚本
包含基础测试数据：
- 分类数据（11条）
- 艺术家数据（8位）
- 美术馆数据（3家）
- 展厅数据（7个）
- 艺术品数据（8件）
- 展览数据（3个）
- CMS数据（模板、新闻、轮播图）
- 系统配置数据

##  使用方法

### 方法一：命令行执行

```bash
# 1. 创建数据库并执行建表脚本
mysql -u root -p < 01_schema.sql

# 2. 导入测试数据
mysql -u root -p art_museum < 02_test_data.sql
```

### 方法二：MySQL客户端执行

```sql
-- 1. 在MySQL客户端中执行
SOURCE /path/to/01_schema.sql;

-- 2. 导入测试数据
USE art_museum;
SOURCE /path/to/02_test_data.sql;
```

### 方法三：使用数据库管理工具
1. 打开 Navicat / DBeaver / phpMyAdmin 等工具
2. 创建新连接
3. 执行 `01_schema.sql` 创建表结构
4. 执行 `02_test_data.sql` 导入测试数据

##  环境要求

- **MySQL版本**：>= 5.7
- **字符集**：utf8mb4
- **排序规则**：utf8mb4_unicode_ci

## 📋 数据库结构概览

### 核心业务表（biz_*）
| 表名 | 说明 | 记录数 |
|------|------|--------|
| biz_art_museum | 美术馆 | 3 |
| biz_museum_hall | 展厅 | 7 |
| biz_artist | 艺术家 | 8 |
| biz_artwork | 艺术品 | 8 |
| biz_category | 分类 | 11 |
| biz_exhibition | 展览 | 3 |
| biz_exhibition_artwork | 展览艺术品关联 | 6 |
| biz_reservation | 预约 | 0 |
| biz_joint_exhibition | 联合展览 | 0 |

### CMS内容表（cms_*）
| 表名 | 说明 | 记录数 |
|------|------|--------|
| cms_page_template | 页面模板 | 5 |
| cms_artwork_content | 艺术品内容 | 0 |
| cms_news | 新闻公告 | 4 |
| cms_banner | 轮播图 | 4 |

### 系统管理表（sys_*）
| 表名 | 说明 | 记录数 |
|------|------|--------|
| sys_user | 用户 | 0* |
| sys_config | 系统配置 | 10 |
| sys_file | 文件 | 0 |
| sys_operation_log | 操作日志 | 0 |
| sys_notification | 通知消息 | 0 |

*注：管理员账号由程序启动时自动创建

##  默认管理员账号

管理员账号在应用程序首次启动时自动创建，配置位于 `application.yml`：

```yaml
admin:
  username: admin
  password: admin123
  nickname: 系统管理员
```

** 重要提示**：生产环境请务必修改默认密码！

##  数据说明

### 测试数据特点
1. **真实性**：使用真实艺术家和作品信息
2. **完整性**：覆盖所有核心业务场景
3. **关联性**：数据之间有完整的关联关系
4. **可扩展**：便于添加更多测试数据

### 图片路径说明
测试数据中的图片路径为示例路径（如 `/uploads/artworks/starry-night.jpg`），实际使用时需要：
1. 上传真实图片到对应目录
2. 或修改路径为实际图片URL
3. 或使用占位图服务（如 placeholder.com）

##  数据库更新

### 重新初始化数据库

```sql
-- 1. 删除现有数据库
DROP DATABASE IF EXISTS art_museum;

-- 2. 重新执行建表脚本
SOURCE 01_schema.sql;

-- 3. 重新导入测试数据
USE art_museum;
SOURCE 02_test_data.sql;
```

### 备份数据库

```bash
# 备份整个数据库
mysqldump -u root -p art_museum > backup_$(date +%Y%m%d_%H%M%S).sql

# 仅备份表结构
mysqldump -u root -p --no-data art_museum > schema_backup.sql

# 仅备份数据
mysqldump -u root -p --no-create-info art_museum > data_backup.sql
```

##  旧SQL文件说明

以下文件已整合到新的SQL文件中，可以删除：
- ~~`add_temp_file_flag.sql`~~ → 已整合到 `01_schema.sql`
- ~~`cms_news_and_banner.sql`~~ → 已整合到 `01_schema.sql` 和 `02_test_data.sql`
- ~~`cms_tables.sql`~~ → 已整合到 `01_schema.sql` 和 `02_test_data.sql`
- ~~`missing_features_tables.sql`~~ → 已整合到 `01_schema.sql`
- ~~`urgent_schema_updates.sql`~~ → 已整合到 `01_schema.sql`

##  版本历史

### v2.0 (2026-01-17)
-  整合所有SQL文件
-  分离建表脚本和测试数据
-  添加完整的索引和约束
-  优化表结构和字段定义
-  添加详细的注释说明

### v1.0 (初始版本)
- 基础表结构
- 初始测试数据

## 🆘 常见问题

### Q1: 执行SQL时报错 "Unknown database"
**A**: 请确保先执行 `01_schema.sql`，它会自动创建数据库。

### Q2: 中文显示乱码
**A**: 检查数据库字符集是否为 utf8mb4：
```sql
SHOW CREATE DATABASE art_museum;
ALTER DATABASE art_museum CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### Q3: 如何清空测试数据但保留表结构
**A**: 
```sql
-- 方法1：逐表删除数据
TRUNCATE TABLE biz_artwork;
TRUNCATE TABLE biz_exhibition;
-- ... 其他表

-- 方法2：重新执行建表脚本（会删除所有数据）
DROP DATABASE IF EXISTS art_museum;
SOURCE 01_schema.sql;
```

### Q4: 如何添加自己的测试数据
**A**: 参考 `02_test_data.sql` 的格式，编写自己的INSERT语句。

##  技术支持

如有问题，请联系开发团队或查看项目文档。

---

**最后更新**: 2026-01-17  
**维护者**: 开发团队
