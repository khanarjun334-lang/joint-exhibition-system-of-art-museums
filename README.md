# 美术馆联合展览系统

一个功能完善的美术馆联合展览管理系统，支持多馆协作、在线预约、CMS内容管理等功能。

## 项目简介

美术馆联合展览系统是一个面向美术馆行业的综合性管理平台，旨在帮助美术馆实现数字化管理、提升运营效率、优化观众体验。系统支持单馆独立运营和多馆联合展览两种模式，提供了完整的艺术品管理、展览管理、在线预约、CMS内容发布等功能。

## 核心功能

- 数字化管理：实现美术馆、艺术品、展览的全流程数字化管理
- 多馆协作：支持多家美术馆联合举办展览，共享艺术资源
- 在线预约：提供便捷的在线预约系统，优化观众参观体验
- 内容发布：灵活的CMS系统，支持新闻、公告、艺术品内容的发布
- 数据分析：提供丰富的数据统计和分析功能，辅助决策

## 技术栈

### 后端

- Java 1.8
- Spring Boot 2.7.x
- MyBatis Plus 3.5.x
- MySQL 5.7+
- JWT

### 前端

- Vue 3.3.x
- Vite 4.x
- Element Plus 2.x (管理端)
- TailwindCSS 3.x (用户端)
- Axios

## 项目结构

```
joint-exhibition-system-of-art-museums/
├── art-museum-backend/          # 后端服务
│   ├── src/                     # 源代码
│   ├── pom.xml                  # Maven配置
│   └── README.md                # 后端文档
├── art-museum-ui/               # 前端应用
│   ├── src/                     # 源代码
│   ├── package.json             # 项目配置
│   └── README.md                # 前端文档
├── sql/                         # 数据库脚本
│   ├── 01_schema.sql            # 建表脚本
│   ├── 02_test_data.sql         # 测试数据
│   └── README.md                # SQL文档
├── doc/                         # 项目文档
├── LICENSE                      # 许可证
└── README.md                    # 项目说明
```


## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+
- Node.js 16+
- MySQL 5.7+

### 后端启动

```bash
# 1. 创建数据库并导入数据
mysql -u root -p < sql/01_schema.sql
mysql -u root -p art_museum < sql/02_test_data.sql

# 2. 修改配置文件
# 编辑 art-museum-backend/src/main/resources/application.yml
# 修改数据库连接信息

# 3. 启动后端服务
cd art-museum-backend
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 前端启动

```bash
# 1. 安装依赖
cd art-museum-ui
npm install

# 2. 启动开发服务器
npm run dev
```

前端应用将在 http://localhost:5173 启动

### 默认账号

```
管理员账号:
用户名: admin
密码: admin123
```

## 功能模块

### 美术馆管理
- 美术馆基本信息管理
- 展厅管理
- 开放时间配置
- 设施服务管理

### 艺术品管理
- 艺术品信息录入与编辑
- 艺术品分类管理
- 艺术家信息管理
- 艺术品状态追踪

### 展览管理
- 展览创建与编辑
- 展览状态流转
- 展览艺术品关联
- 策展人信息管理

### 联合展览
- 联合展览创建与管理
- 多馆成员邀请与确认
- 艺术品提交与审核
- 收益分配与结算

### 预约系统
- 在线预约功能
- 日期与时段选择
- 参观人数设置
- 预约状态管理
- 候补队列机制

### CMS内容管理
- 新闻公告发布
- 轮播图管理
- 页面模板系统
- 艺术品内容编辑

### 用户管理
- 用户注册与登录
- 角色权限管理
- 用户信息管理
- 操作日志记录

## 部署说明

### 后端部署

```bash
# 打包
cd art-museum-backend
mvn clean package

# 运行
java -jar target/art-museum-backend-1.0.0.jar
```

### 前端部署

```bash
# 构建
cd art-museum-ui
npm run build

# 部署dist目录到Web服务器
```

## 许可证

本项目采用 MIT 许可证。

## 文档

- [后端文档](art-museum-backend/README.md)
- [前端文档](art-museum-ui/README.md)
- [数据库文档](sql/README.md)
