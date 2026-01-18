# 美术馆联合展览系统

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.x-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3.3.x-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-5.7+-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

一个功能完善的美术馆联合展览管理系统，支持多馆协作、在线预约、CMS内容管理等功能

[功能特性](#功能特性) • [技术架构](#技术架构) • [快速开始](#快速开始) • [项目结构](#项目结构) • [文档](#文档)

</div>

---

## 📖 项目简介

美术馆联合展览系统是一个面向美术馆行业的综合性管理平台，旨在帮助美术馆实现数字化管理、提升运营效率、优化观众体验。系统支持单馆独立运营和多馆联合展览两种模式，提供了完整的艺术品管理、展览管理、在线预约、CMS内容发布等功能。

### 🎯 核心价值

- **数字化管理**：实现美术馆、艺术品、展览的全流程数字化管理
- **多馆协作**：支持多家美术馆联合举办展览，共享艺术资源
- **在线预约**：提供便捷的在线预约系统，优化观众参观体验
- **内容发布**：灵活的CMS系统，支持新闻、公告、艺术品内容的发布
- **数据分析**：提供丰富的数据统计和分析功能，辅助决策

---

## ✨ 功能特性

### 🏛️ 美术馆管理
- 美术馆基本信息管理
- 展厅管理（楼层、面积、容量）
- 开放时间配置（工作日、周末、节假日）
- 设施服务管理
- 交通指南与停车信息

### 🎨 艺术品管理
- 艺术品信息录入与编辑
- 艺术品分类管理
- 艺术家信息管理
- 艺术品状态追踪（在库、展出、借出、维护）
- 艺术品借出/归还记录
- 多图片上传与管理

### 🖼️ 展览管理
- 展览创建与编辑
- 展览状态流转（草稿→待审核→已发布→进行中→已结束）
- 展览艺术品关联
- 策展人信息与寄语
- 展览亮点与参观须知
- 开放时间与休息日配置
- 每日参观限额设置

### 🤝 联合展览
- 联合展览创建与管理
- 多馆成员邀请与确认
- 艺术品提交与审核
- 收益分配与结算
- 协作流程管理

### 📅 预约系统
- 在线预约功能
- 日期与时段选择
- 参观人数设置（支持1-10人）
- 实时名额显示
- 预约状态管理（已预约、已取消、已签到）
- 候补队列机制
- 预约记录查询
- 管理员预约审核与签到

### 📰 CMS内容管理
- 新闻公告发布
- 轮播图管理
- 页面模板系统（5种预设模板）
- 艺术品内容编辑
- 富文本编辑器
- 图片上传与管理
- 内容分类与标签

### 👥 用户管理
- 用户注册与登录
- 角色权限管理（管理员、馆长、普通用户）
- 用户信息管理
- 操作日志记录
- 通知消息推送

### 📊 统计分析
- 预约数据统计
- 展览浏览统计
- 用户行为分析
- 数据可视化展示

---

## 🏗️ 技术架构

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 编程语言 |
| Spring Boot | 2.7.x | 应用框架 |
| Spring Security | - | 安全认证 |
| MyBatis Plus | 3.5.x | ORM框架 |
| MySQL | 5.7+ | 数据库 |
| JWT | - | Token认证 |
| Lombok | - | 代码简化 |
| Hutool | - | 工具类库 |

### 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.3.x | 前端框架 |
| Vite | 4.x | 构建工具 |
| Vue Router | 4.x | 路由管理 |
| Pinia | - | 状态管理 |
| Element Plus | 2.x | 组件库（管理端） |
| TailwindCSS | 3.x | CSS框架（用户端） |
| Axios | - | HTTP客户端 |

### 系统架构

```
┌─────────────────────────────────────────────────────────┐
│                      前端应用层                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │  用户端界面  │  │  管理端界面  │  │  移动端界面  │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
└─────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────┐
│                      API网关层                           │
│              (Nginx / Spring Cloud Gateway)             │
└─────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────┐
│                    后端服务层                            │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌────────┐ │
│  │ 用户服务 │  │ 展览服务 │  │ 预约服务 │  │CMS服务 │ │
│  └──────────┘  └──────────┘  └──────────┘  └────────┘ │
└─────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────┐
│                    数据持久层                            │
│              MySQL + Redis + File Storage               │
└─────────────────────────────────────────────────────────┘
```

---

## 📁 项目结构

```
joint-exhibition-system-of-art-museums/
├── art-museum-backend/          # 后端服务
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/           # Java源代码
│   │   │   └── resources/      # 配置文件
│   │   └── test/               # 测试代码
│   ├── pom.xml                 # Maven配置
│   └── README.md               # 后端文档
│
├── art-museum-ui/              # 前端应用
│   ├── src/
│   │   ├── api/               # API接口
│   │   ├── components/        # 组件
│   │   ├── views/             # 页面
│   │   ├── router/            # 路由
│   │   ├── stores/            # 状态管理
│   │   └── utils/             # 工具函数
│   ├── package.json           # 项目配置
│   └── README.md              # 前端文档
│
├── sql/                        # 数据库脚本
│   ├── 01_schema.sql          # 建表脚本
│   ├── 02_test_data.sql       # 测试数据
│   └── README.md              # SQL文档
│
├── doc/                        # 项目文档
│   ├── 开题报告.md
│   └── 设计文件/
│
├── LICENSE                     # 许可证
└── README.md                   # 项目说明（本文件）
```

---

## 🚀 快速开始

### 环境准备

确保你的开发环境满足以下要求：

- **JDK**: 17+
- **Node.js**: 16+
- **MySQL**: 5.7+
- **Maven**: 3.6+
- **Git**: 最新版本

### 1. 克隆项目

```bash
git clone <repository-url>
cd joint-exhibition-system-of-art-museums
```

### 2. 初始化数据库

```bash
# 创建数据库并导入表结构
mysql -u root -p < sql/01_schema.sql

# 导入测试数据（可选）
mysql -u root -p art_museum < sql/02_test_data.sql
```

### 3. 启动后端服务

```bash
cd art-museum-backend

# 修改配置文件
# 编辑 src/main/resources/application.yml
# 配置数据库连接信息

# 启动服务
mvn spring-boot:run

# 或使用IDE直接运行 ArtMuseumApplication.java
```

后端服务将在 http://localhost:8080 启动

### 4. 启动前端应用

```bash
cd art-museum-ui

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端应用将在 http://localhost:5173 启动

### 5. 访问系统

- **用户端**: http://localhost:5173
- **管理端**: http://localhost:5173/admin
- **API文档**: http://localhost:8080/doc.html

### 6. 默认账号

```
管理员账号:
用户名: admin
密码: admin123
```

---

## 📚 文档

### 详细文档

- [后端开发文档](art-museum-backend/README.md)
- [前端开发文档](art-museum-ui/README.md)
- [数据库设计文档](sql/README.md)
- [API接口文档](http://localhost:8080/doc.html) (需启动后端服务)

### 开发指南

- [后端开发指南](art-museum-backend/README.md#开发指南)
- [前端开发指南](art-museum-ui/README.md#开发指南)
- [数据库操作指南](sql/README.md)

---

## 🎯 功能演示

### 用户端界面

#### 首页
- 精美的轮播图展示
- 最新新闻与公告
- 热门展览推荐

#### 展览浏览
- 展览列表与筛选
- 展览详情查看
- 精选艺术品展示

#### 在线预约
- 选择参观日期和时段
- 实时名额显示
- 预约确认与管理

### 管理端界面

#### 仪表盘
- 数据统计概览
- 快捷操作入口

#### 展览管理
- 创建和编辑展览
- 关联艺术品
- 状态管理

#### 预约管理
- 预约列表查看
- 预约审核与签到
- 数据统计分析

---

## 🔧 配置说明

### 后端配置

主要配置文件：`art-museum-backend/src/main/resources/application.yml`

```yaml
# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/art_museum
    username: root
    password: your_password

# JWT配置
jwt:
  secret: your-secret-key
  expiration: 86400000

# 文件上传配置
file:
  upload-path: ./uploads
  max-size: 10MB
```

### 前端配置

环境变量文件：`art-museum-ui/.env.development`

```env
# API地址
VITE_API_BASE_URL=http://localhost:8080/api

# 文件上传地址
VITE_UPLOAD_URL=http://localhost:8080/api/files/upload

# 静态资源地址
VITE_STATIC_URL=http://localhost:8080
```

---

## 🚢 部署指南

### 后端部署

```bash
# 1. 打包
cd art-museum-backend
mvn clean package -DskipTests

# 2. 运行
java -jar target/art-museum-backend-1.0.0.jar --spring.profiles.active=prod
```

### 前端部署

```bash
# 1. 构建
cd art-museum-ui
npm run build

# 2. 部署到Nginx
# 将 dist 目录内容复制到 Nginx 的 html 目录
```

详细部署说明请参考：
- [后端部署文档](art-museum-backend/README.md#部署说明)
- [前端部署文档](art-museum-ui/README.md#构建部署)

---

## 🧪 测试

### 后端测试

```bash
cd art-museum-backend
mvn test
```

### 前端测试

```bash
cd art-museum-ui
npm run test
```

---

## 📊 数据库设计

系统包含以下主要数据表：

### 核心业务表
- `sys_user` - 用户表
- `biz_art_museum` - 美术馆表
- `biz_artist` - 艺术家表
- `biz_artwork` - 艺术品表
- `biz_exhibition` - 展览表
- `biz_reservation` - 预约表

### CMS内容表
- `cms_page_template` - 页面模板表
- `cms_artwork_content` - 艺术品内容表
- `cms_news` - 新闻表
- `cms_banner` - 轮播图表

### 系统管理表
- `sys_config` - 系统配置表
- `sys_file` - 文件表
- `sys_operation_log` - 操作日志表
- `sys_notification` - 通知消息表

详细的数据库设计请查看 [数据库文档](sql/README.md)

---

## 🤝 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

### 代码规范

- 后端代码遵循阿里巴巴Java开发手册
- 前端代码遵循Vue 3官方风格指南
- 提交信息遵循 Conventional Commits 规范

---

## 📝 更新日志

### v2.0.0 (2026-01-17)
- ✨ 完善预约系统，支持时段选择和名额控制
- ✨ 新增CMS内容管理模块
- ✨ 优化用户端界面，采用TailwindCSS
- ✨ 新增文件上传和管理功能
- 🐛 修复多个已知问题
- 📝 完善项目文档

### v1.0.0 (初始版本)
- 🎉 项目初始化
- ✨ 实现基础功能模块
- 📝 编写基础文档

---

## ❓ 常见问题

### Q1: 如何重置数据库？
**A**: 执行以下命令：
```bash
mysql -u root -p -e "DROP DATABASE IF EXISTS art_museum;"
mysql -u root -p < sql/01_schema.sql
mysql -u root -p art_museum < sql/02_test_data.sql
```

### Q2: 如何修改管理员密码？
**A**: 修改 `application.yml` 中的 `admin.password` 配置，或在数据库中直接修改。

### Q3: 前端无法连接后端？
**A**: 检查后端是否正常启动，以及前端的 API 地址配置是否正确。

### Q4: 图片上传失败？
**A**: 检查后端的文件上传配置，确保上传目录存在且有写入权限。

更多问题请查看：
- [后端常见问题](art-museum-backend/README.md#常见问题)
- [前端常见问题](art-museum-ui/README.md#常见问题)

---

## 📄 许可证

本项目采用 MIT 许可证。详见 [LICENSE](LICENSE) 文件。

---

## 👥 团队成员

- **项目负责人**: [姓名]
- **后端开发**: [姓名]
- **前端开发**: [姓名]
- **UI设计**: [姓名]

---

## 📞 联系方式

- **项目地址**: <repository-url>
- **问题反馈**: <issues-url>
- **邮箱**: <email>
- **文档**: <docs-url>

---

## 🙏 致谢

感谢以下开源项目：

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [Element Plus](https://element-plus.org/)
- [TailwindCSS](https://tailwindcss.com/)
- [MyBatis Plus](https://baomidou.com/)

---

<div align="center">

**[⬆ 回到顶部](#美术馆联合展览系统)**

Made with ❤️ by Development Team

</div>
